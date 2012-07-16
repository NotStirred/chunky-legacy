/* Copyright (c) 2012 Jesper Öqvist <jesper@llbit.se>
 *
 * This file is part of Chunky.
 *
 * Chunky is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Chunky is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with Chunky.  If not, see <http://www.gnu.org/licenses/>.
 */
package se.llbit.chunky.renderer.ui;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Point;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.Collection;

import javax.swing.JDialog;
import javax.swing.JPanel;

import se.llbit.chunky.main.Chunky;
import se.llbit.chunky.renderer.RenderContext;
import se.llbit.chunky.renderer.RenderManager;
import se.llbit.chunky.world.ChunkPosition;

/**
 * The 3D view dialog.
 * @author Jesper Öqvist <jesper@llbit.se>
 */
@SuppressWarnings("serial")
public class Chunk3DView extends JDialog {
	
    private RenderCanvas canvas;
    
    private int x0, y0;

	private RenderControls renderControls;

	private RenderStatusListener renderStatusListener;

	private boolean isClosed = false;

	private RenderManager manager;

    /**
     * @param chunky
     * @param context
     * @param collection
     * @param nRenderThreads
     * @param waterHeight
     */
    public Chunk3DView(final Chunky chunky,
    	RenderContext context,
	    Collection<ChunkPosition> collection,
	    int nRenderThreads, int waterHeight) {
    	
        super(chunky.getFrame());
        
        JPanel panel = new JPanel(new BorderLayout());
        getContentPane().add(panel);
        
        canvas = new RenderCanvas();
        
        panel.add(canvas, BorderLayout.CENTER);
        
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        setModalityType(Dialog.ModalityType.MODELESS);
        
        setTitle("3D Chunk View");
        pack();
        setLocationRelativeTo(chunky.getFrame());
        setVisible(true);
        requestFocus();
        
        manager = new RenderManager(
                chunky.getWorld(), this,
                canvas, context, collection,
                nRenderThreads, waterHeight);
        
        canvas.setRenderer(manager);
        
        manager.start();
        
        try {
			manager.waitReady();
			renderControls = new RenderControls(chunky,
					manager, context, this);
			Point loc = getLocation();
			renderControls.setLocation(loc.x + getWidth(), loc.y);
	        renderControls.setVisible(true);
	        renderStatusListener = new RenderStatusListener(manager, renderControls);
	        renderStatusListener.start();
		} catch (InterruptedException e1) {
			e1.printStackTrace();
		}
        
        addComponentListener(new ComponentListener() {
			@Override
			public void componentShown(ComponentEvent e) {
			}
			@Override
			public void componentResized(ComponentEvent e) {
				manager.updateCanvas();
			}
			@Override
			public void componentMoved(ComponentEvent e) {
			}
			@Override
			public void componentHidden(ComponentEvent e) {
			}
		});
        
        addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
                onKeyDown(e);
            }
            @Override
            public void keyReleased(KeyEvent e) {
            }
            @Override
            public void keyPressed(KeyEvent e) {
                onKeyDown(e);
            }
            private void onKeyDown(KeyEvent e) {
                switch (e.getKeyCode()) {
                case KeyEvent.VK_A:
                case KeyEvent.VK_LEFT:
                    manager.scene().camera().strafeLeft(
                    		chunky.getShiftModifier() ? .1 : 1);
                    break;
                case KeyEvent.VK_D:
                case KeyEvent.VK_RIGHT:
                    manager.scene().camera().strafeRight(
                    		chunky.getShiftModifier() ? .1 : 1);
                    break;
                case KeyEvent.VK_W:
                case KeyEvent.VK_UP:
                    manager.scene().camera().moveForward(
                    		chunky.getShiftModifier() ? .1 : 1);
                    break;
                case KeyEvent.VK_S:
                case KeyEvent.VK_DOWN:
                    manager.scene().camera().moveBackward(
                    		chunky.getShiftModifier() ? .1 : 1);
                    break;
                case KeyEvent.VK_K:
                    manager.scene().camera().moveForward(100);
                    break;
                case KeyEvent.VK_J:
                    manager.scene().camera().moveBackward(100);
                    break;
                case KeyEvent.VK_R:
                    manager.scene().camera().moveUp(
                    		chunky.getShiftModifier() ? .1 : 1);
                    break;
                case KeyEvent.VK_F:
                    manager.scene().camera().moveDown(
                    		chunky.getShiftModifier() ? .1 : 1);
                    break;
                }
            }
        });
        
        canvas.addMouseMotionListener(new MouseMotionListener() {
            @Override
            public void mouseMoved(MouseEvent e) {
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - x0;
                int dy = e.getY() - y0;
                manager.scene().camera().rotateView(
                        - (Math.PI / 250) * dx,
                        (Math.PI / 250) * dy);
                x0 = e.getX();
                y0 = e.getY();
            }
        });
        canvas.addMouseListener(new MouseListener() {
            @Override
            public void mouseReleased(MouseEvent e) {
            }
            @Override
            public void mousePressed(MouseEvent e) {
                x0 = e.getX();
                y0 = e.getY();
            }
            @Override
            public void mouseExited(MouseEvent e) {
            }
            @Override
            public void mouseEntered(MouseEvent e) {
            }
            @Override
            public void mouseClicked(MouseEvent e) {
            }
        });
        
        addWindowListener(new WindowListener() {
			@Override
			public void windowOpened(WindowEvent e) {
			}
			@Override
			public void windowIconified(WindowEvent e) {
			}
			@Override
			public void windowDeiconified(WindowEvent e) {
			}
			@Override
			public void windowDeactivated(WindowEvent e) {
			}
			@Override
			public void windowClosing(WindowEvent e) {
				closeWindow();
			}
			@Override
			public void windowClosed(WindowEvent e) {
			}
			@Override
			public void windowActivated(WindowEvent e) {
			}
		});
    }

	/**
     * Close the 3D view.
     */
    public synchronized void closeWindow() {
    	isClosed = true;
    	
    	if (!manager.isInterrupted())
			manager.interrupt();
		if (!renderStatusListener.isInterrupted())
			renderStatusListener.interrupt();
		Chunk3DView.this.dispose();
		renderControls.dispose();
    }
    
	/**
	 * @return <code>true</code> if the 3D view has been closed
	 */
	public synchronized boolean isClosed() {
		return isClosed;
	}

	/**
	 * @return The render manager
	 */
	public RenderManager getRenderController() {
		return manager;
	}
}

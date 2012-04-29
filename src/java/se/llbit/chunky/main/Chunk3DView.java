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
package se.llbit.chunky.main;

import java.awt.BorderLayout;
import java.awt.Dialog;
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
import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import se.llbit.chunky.world.ChunkPosition;

@SuppressWarnings("serial")
public class Chunk3DView extends JDialog {
    
    private Canvas3D canvas;
    
    int x0, y0;

    protected boolean viewLock = false;

    public Chunk3DView(Chunky chunky, Collection<ChunkPosition> collection) {
        super(chunky.frame);
        
        JPanel panel = new JPanel(new BorderLayout());
        getContentPane().add(panel);
        
        canvas = new Canvas3D();
        panel.add(canvas, BorderLayout.CENTER);
        
        JPanel controls = new JPanel(new BorderLayout());
        
        JPanel sliders = new JPanel(new BorderLayout());
        JSlider yawSlider = new JSlider(0, 100);
        yawSlider.setValue(0);
        sliders.add(yawSlider, BorderLayout.NORTH);
        
        JSlider pitchSlider = new JSlider(0, 100);
        pitchSlider.setValue(0);
        sliders.add(pitchSlider, BorderLayout.CENTER);
        
        controls.add(sliders, BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);
        
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setModalityType(Dialog.ModalityType.MODELESS);
        
        setTitle("3D Chunk View");
        pack();
        setLocationRelativeTo(chunky);
        setVisible(true);
        requestFocus();
        
        canvas.init();
        
        final RenderController renderController = new RenderController(
                chunky.getWorld(), this, canvas, collection);
        renderController.start();
        
        try {
			renderController.waitReady();
		} catch (InterruptedException e1) {
			e1.printStackTrace();
		}
        
        yawSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				renderController.setSunYaw(source.getValue() * 2 * Math.PI / 100);
			}
		});
        
        pitchSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                JSlider source = (JSlider) e.getSource();
                renderController.setSunPitch(source.getValue() * Math.PI / 200);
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
                renderController.interrupt();
            }
            @Override
            public void windowClosed(WindowEvent e) {
            }
            @Override
            public void windowActivated(WindowEvent e) {
            }
        });
        
        addComponentListener(new ComponentListener() {
            @Override
            public void componentShown(ComponentEvent e) {
            }
            @Override
            public void componentResized(ComponentEvent e) {
                renderController.updateCanvas();
            }
            @Override
            public void componentMoved(ComponentEvent e) {
            }
            @Override
            public void componentHidden(ComponentEvent e) {
            }
        });
        
        canvas.addKeyListener(new KeyListener() {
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
                case KeyEvent.VK_G:
                    if (!viewLock)
                        renderController.toggleMonteCarlo();
                    break;
                case KeyEvent.VK_A:
                case KeyEvent.VK_LEFT:
                    if (!viewLock)
                        renderController.strafeLeft(1);
                    break;
                case KeyEvent.VK_D:
                case KeyEvent.VK_RIGHT:
                    if (!viewLock)
                        renderController.strafeRight(1);
                    break;
                case KeyEvent.VK_W:
                case KeyEvent.VK_UP:
                    if (!viewLock)
                        renderController.moveForward(1);
                    break;
                case KeyEvent.VK_S:
                case KeyEvent.VK_DOWN:
                    if (!viewLock)
                        renderController.moveBackward(1);
                    break;
                case KeyEvent.VK_K:
                    if (!viewLock)
                        renderController.moveForward(100);
                    break;
                case KeyEvent.VK_J:
                    if (!viewLock)
                        renderController.moveBackward(100);
                    break;
                case KeyEvent.VK_R:
                    renderController.moveUp(0.1f);
                    break;
                case KeyEvent.VK_F:
                    renderController.moveDown(0.1f);
                    break;
                case KeyEvent.VK_SPACE:
                    viewLock = !viewLock ;
                    if (viewLock)
                        System.out.println("View locked!");
                    else
                        System.out.println("View unlocked!");
                    break;
                case KeyEvent.VK_ENTER:
                    renderController.savePNG();
                    break;
                case KeyEvent.VK_1:
                    renderController.saveView();
                    break;
                case KeyEvent.VK_2:
                    renderController.loadView();
                    break;
                }
            }
        });
        
        canvas.addMouseMotionListener(new MouseMotionListener() {
            @Override
            public void mouseMoved(MouseEvent e) {
                // TODO Auto-generated method stub
                
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                if (!viewLock) {
                    int dx = e.getX() - x0;
                    int dy = e.getY() - y0;
                    renderController.rotateView(
                            - (float) (Math.PI / 200) * dx,
                            (float) (Math.PI / 200) * dy);
                }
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
        
        canvas.requestFocusInWindow();
    }
}

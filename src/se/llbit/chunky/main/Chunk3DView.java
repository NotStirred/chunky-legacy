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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

@SuppressWarnings("serial")
public class Chunk3DView extends JDialog {
    
    private Canvas3D canvas;
    private JSlider yawSlider;
    private JSlider zoomSlider;
    
    public Chunk3DView(Chunky chunky, List<byte[]> blockData) {
        super(chunky.frame);
        
        JPanel panel = new JPanel(new BorderLayout());
        getContentPane().add(panel);
        
        canvas = new Canvas3D();
        panel.add(canvas, BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout());
        
        JPanel sliders = new JPanel(new BorderLayout());
        yawSlider = new JSlider(0, 100);
        sliders.add(yawSlider, BorderLayout.NORTH);
        
        JSlider pitchSlider = new JSlider(0, 100);
        pitchSlider.setValue(10);
        sliders.add(pitchSlider, BorderLayout.CENTER);
        
        zoomSlider = new JSlider(100, 300);
        zoomSlider.setValue(300);
        sliders.add(zoomSlider, BorderLayout.SOUTH);
        
        JButton goBtn = new JButton("Go");
        
        controls.add(sliders, BorderLayout.CENTER);
        controls.add(goBtn, BorderLayout.EAST);
        panel.add(controls, BorderLayout.SOUTH);
        
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setModalityType(Dialog.ModalityType.MODELESS);
        
        setTitle("3D Chunk View");
        pack();
        setLocationRelativeTo(chunky);
        setVisible(true);
        requestFocus();
        
        canvas.init();
        
        final RenderController renderBoss = new RenderController(canvas, blockData);
        renderBoss.start();
        
        yawSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				renderBoss.setYaw(source.getValue());
			}
		});
        
        pitchSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                JSlider source = (JSlider) e.getSource();
                renderBoss.setPitch(source.getValue());
            }
        });
        
        zoomSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                JSlider source = (JSlider) e.getSource();
                renderBoss.setZoom(source.getValue());
            }
        });
        
        goBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				renderBoss.renderSlow();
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
                renderBoss.interrupt();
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
                renderBoss.refresh();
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
                // TODO Auto-generated method stub
                
            }
            
            @Override
            public void keyReleased(KeyEvent e) {
                // TODO Auto-generated method stub
                
            }
            
            @Override
            public void keyPressed(KeyEvent e) {
                // TODO Auto-generated method stub
                
            }
        });
    }
}

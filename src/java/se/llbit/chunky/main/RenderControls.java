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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileFilter;

import se.llbit.chunky.octree.Octree;

@SuppressWarnings("serial")
public class RenderControls extends JDialog {

	private RenderController renderController;
	private JSlider yawSlider;
	private JSlider pitchSlider;
	private JSlider focalOffsetSlider;
	private JSlider focalLengthSlider;
	private JButton loadSkymapBtn;
	private JButton setCanvasSizeBtn;
	private JTextField widthField;
	private JTextField heightField;
	private JSlider apertureSlider;

	public RenderControls(Chunk3DView parent, final RenderController renderController) {
		this.renderController = renderController;
		
		JPanel panel = new JPanel(new BorderLayout());
		getContentPane().add(panel);
		
		JLabel widthLbl = new JLabel("width: ");
		JLabel heightLbl = new JLabel("height: ");
		widthField = new JTextField(20);
		heightField = new JTextField(20);
		setCanvasSizeBtn = new JButton("Set Canvas Size");
		loadSkymapBtn = new JButton("Load Skymap");
		apertureSlider = new JSlider(0, 10);
		apertureSlider.setValue(3);
		focalLengthSlider = new JSlider(1, 100);
		focalLengthSlider.setValue(1);
		focalOffsetSlider = new JSlider(1, 100);
		focalOffsetSlider.setValue(2);
		
		JCheckBox bakeBtn = new JCheckBox("bake");
		
		yawSlider = new JSlider(0, 100);
		yawSlider.setValue((int) (renderController.getSunYaw() * 50 / Math.PI));
		
		pitchSlider = new JSlider(0, 100);
		pitchSlider.setValue((int) (renderController.getSunPitch() * 200 / Math.PI));
		
		GroupLayout layout = new GroupLayout(panel);
		panel.setLayout(layout);
		layout.setHorizontalGroup(
				layout.createSequentialGroup()
					.addContainerGap()
					.addGroup(layout.createParallelGroup()
						.addComponent(loadSkymapBtn)
						.addGroup(layout.createSequentialGroup()
							.addComponent(widthLbl)
							.addComponent(widthField))
						.addGroup(layout.createSequentialGroup()
							.addComponent(heightLbl)
							.addComponent(heightField))
						.addComponent(setCanvasSizeBtn)
						.addComponent(yawSlider)
						.addComponent(pitchSlider)
						.addComponent(focalLengthSlider)
						.addComponent(focalOffsetSlider)
						.addComponent(apertureSlider)
						.addComponent(bakeBtn))
					.addContainerGap()
		);
		layout.setVerticalGroup(
			layout.createSequentialGroup()
				.addContainerGap()
				.addComponent(loadSkymapBtn)
				.addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
				.addGroup(layout.createParallelGroup()
					.addComponent(widthLbl)
					.addComponent(widthField))
				.addGroup(layout.createParallelGroup()
					.addComponent(heightLbl)
					.addComponent(heightField))
				.addComponent(setCanvasSizeBtn)
				.addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
				.addComponent(yawSlider)
				.addComponent(pitchSlider)
				.addComponent(focalLengthSlider)
				.addComponent(focalOffsetSlider)
				.addComponent(apertureSlider)
				.addComponent(bakeBtn)
				.addContainerGap()
		);
		
		setTitle("Render controls");
		pack();
		setLocationRelativeTo(parent);
	}
	
	public void addListeners() {
		loadSkymapBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				JFileChooser fileChooser = new JFileChooser();
				fileChooser.setFileFilter(new FileFilter() {
					@Override
					public String getDescription() {
						return "Skymap images (*.png, *.jpg)";
					}
					@Override
					public boolean accept(File file) {
						return file.isDirectory()
								|| file.getName().endsWith(".png")
								|| file.getName().endsWith(".jpg");
					}
				});
				fileChooser.setDialogTitle("Open Skymap");
				fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
				fileChooser.setCurrentDirectory(new File(System.getProperty("user.dir")));
				int result = fileChooser.showOpenDialog(null);
				if (result == JFileChooser.APPROVE_OPTION) {
					try {
						Octree.sky = ImageIO.read(fileChooser.getSelectedFile());
						renderController.refresh();
					} catch (IOException e1) {
						e1.printStackTrace();
					}
				}
			}
		});
		
		setCanvasSizeBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					renderController.setCanvasSize(
							Integer.parseInt(widthField.getText()),
							Integer.parseInt(heightField.getText()));
				} catch (NumberFormatException e1) {
					System.err.println("Failed to set canvas size: invalid dimensions!");
				} catch (InterruptedException e1) {
				}
			}
		});
		
		yawSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				renderController.setSunYaw(source.getValue() * Math.PI / 50);
			}
		});
		
		pitchSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				renderController.setSunPitch(source.getValue() * Math.PI / 200);
			}
		});
		
		apertureSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				renderController.setAperture(1 << source.getValue());
			}
		});
		
		focalLengthSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				renderController.setFocalLength(source.getValue() * 0.01);
			}
		});
		
		focalOffsetSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				renderController.setFocalOffset(source.getValue());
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
	}
}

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
import java.awt.Color;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.io.File;
import java.io.IOException;

import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileFilter;

import se.llbit.chunky.math.Ray;

@SuppressWarnings("serial")
public class RenderControls extends JDialog {

	private RenderController renderController;
	private JSlider yawSlider;
	private JSlider pitchSlider;
	private JSlider focalOffsetSlider;
	private JSlider fovSlider;
	private JButton loadSkymapBtn;
	private JButton setCanvasSizeBtn;
	private JTextField widthField;
	private JTextField heightField;
	private JSlider dofSlider;
	private JTextField fovField;
	private JTextField dofField;
	private JTextField focalOffsetField;
	private JCheckBox bakeCheckBox;
	private JCheckBox enableEmitters;
	private JCheckBox directLight;
	private JButton saveViewBtn;
	private JButton loadViewBtn;
	private JTextArea statusText;

	public RenderControls(Chunky parent, final RenderController renderController) {
		super(parent.frame);
		setTitle("Render Controls");
		
		this.renderController = renderController;
		
		setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
		setModalityType(Dialog.ModalityType.MODELESS);
		
		JPanel panel = new JPanel(new BorderLayout());
		getContentPane().add(panel);
		
		JLabel widthLbl = new JLabel("width: ");
		JLabel heightLbl = new JLabel("height: ");
		JLabel fovLbl = new JLabel("fov: ");
		JLabel dofLbl = new JLabel("dof: ");
		JLabel focalOffsetLbl = new JLabel("focal offset: ");
		JLabel sunYawLbl = new JLabel("sun yaw: ");
		JLabel sunPitchLbl = new JLabel("sun pitch: ");
		
		widthField = new JTextField(10);
		heightField = new JTextField(10);
		
		fovField = new JTextField(5);
		dofField = new JTextField(5);
		focalOffsetField = new JTextField(5);

		updateDofField();
		updateFovField();
		updateFocalOffsetField();
		
		saveViewBtn = new JButton("Save View");
		loadViewBtn = new JButton("Load View");
		setCanvasSizeBtn = new JButton("Set Canvas Size");
		loadSkymapBtn = new JButton("Load Skymap");
		dofSlider = new JSlider(1, 1000);
		fovSlider = new JSlider(1, 1000);
		focalOffsetSlider = new JSlider(1, 1000);
		
		updateDofSlider();
		updateFovSlider();
		updateFocalOffsetSlider();
		
		bakeCheckBox = new JCheckBox("BAKE");
		bakeCheckBox.setForeground(Color.red);
		enableEmitters = new JCheckBox("emitters");
		enableEmitters.setSelected(renderController.getEmittersEnabled());
		directLight = new JCheckBox("direct light");
		directLight.setSelected(renderController.getDirectLight());
		
		statusText = new JTextArea(4, 30);
		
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
							.addComponent(saveViewBtn)
							.addComponent(loadViewBtn))
						.addGroup(layout.createSequentialGroup()
							.addGroup(layout.createParallelGroup()
								.addComponent(widthLbl)
								.addComponent(heightLbl))
							.addGroup(layout.createParallelGroup()
								.addComponent(widthField)
								.addComponent(heightField)))
						.addComponent(setCanvasSizeBtn)
						.addGroup(layout.createSequentialGroup()
							.addGroup(layout.createParallelGroup()
								.addComponent(sunYawLbl)
								.addComponent(sunPitchLbl)
								.addComponent(fovLbl)
								.addComponent(dofLbl)
								.addComponent(focalOffsetLbl))
							.addGroup(layout.createParallelGroup()
								.addComponent(yawSlider)
								.addComponent(pitchSlider)
								.addComponent(fovSlider)
								.addComponent(dofSlider)
								.addComponent(focalOffsetSlider))
							.addGroup(layout.createParallelGroup()
								.addComponent(fovField)
								.addComponent(dofField)
								.addComponent(focalOffsetField)))
						.addComponent(bakeCheckBox)
						.addComponent(enableEmitters)
						.addComponent(directLight)
						.addComponent(statusText))
					.addContainerGap()
		);
		layout.setVerticalGroup(
			layout.createSequentialGroup()
				.addContainerGap()
				.addComponent(loadSkymapBtn)
				.addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
				.addGroup(layout.createParallelGroup()
					.addComponent(saveViewBtn)
					.addComponent(loadViewBtn))
				.addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
				.addGroup(layout.createParallelGroup()
					.addComponent(widthLbl)
					.addComponent(widthField))
				.addGroup(layout.createParallelGroup()
					.addComponent(heightLbl)
					.addComponent(heightField))
				.addComponent(setCanvasSizeBtn)
				.addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
				.addGroup(layout.createParallelGroup()
					.addComponent(sunYawLbl)
					.addComponent(yawSlider))
				.addGroup(layout.createParallelGroup()
					.addComponent(sunPitchLbl)
					.addComponent(pitchSlider))
				.addGroup(layout.createParallelGroup()
					.addComponent(fovLbl)
					.addComponent(fovSlider)
					.addComponent(fovField))
				.addGroup(layout.createParallelGroup()
					.addComponent(dofLbl)
					.addComponent(dofSlider)
					.addComponent(dofField))
				.addGroup(layout.createParallelGroup()
					.addComponent(focalOffsetLbl)
					.addComponent(focalOffsetSlider)
					.addComponent(focalOffsetField))
				.addComponent(enableEmitters)
				.addComponent(directLight)
				.addComponent(bakeCheckBox)
				.addComponent(statusText)
				.addContainerGap()
		);
		
		pack();
		setLocationRelativeTo(parent);
	}

	public void addListeners() {
		saveViewBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				renderController.saveChunkView();
			}
		});
		
		loadViewBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				renderController.loadChunkView();
				updateDofField();
				updateFovField();
				updateFocalOffsetField();
				updateDofSlider();
				updateFovSlider();
				updateFocalOffsetSlider();
				enableEmitters.setSelected(renderController.getEmittersEnabled());
				directLight.setSelected(renderController.getDirectLight());
			}
		});
		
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
						renderController.setSkyMap(fileChooser.getSelectedFile());
					} catch (IOException e1) {
						// TODO Auto-generated catch block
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
		
		dofSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				if (source.getValue() == source.getMaximum()) {
					renderController.setSimDof(false);
				} else {
					renderController.setSimDof(true);
					double value = (double) (source.getValue() - source.getMinimum())
							/ (source.getMaximum() - source.getMinimum());
					double scale = RenderController.MAX_DOF - RenderController.MIN_DOF;
					renderController.setDof(value * scale + RenderController.MIN_DOF);
				}
				updateDofField();
			}
		});
		
		fovSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				double value = (double) (source.getValue() - source.getMinimum())
						/ (source.getMaximum() - source.getMinimum());
				double scale = RenderController.MAX_FOV - RenderController.MIN_FOV;
				renderController.setFov(value * scale + RenderController.MIN_FOV);
				updateFovField();
			}
		});
		
		focalOffsetSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				double value = (double) (source.getValue() - source.getMinimum())
						/ (source.getMaximum() - source.getMinimum());
				double scale = RenderController.MAX_FOCAL_OFFSET - RenderController.MIN_FOCAL_OFFSET;
				renderController.setFocalOffset(value * scale + RenderController.MIN_FOCAL_OFFSET);
				updateFocalOffsetField();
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
		
		bakeCheckBox.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				renderController.setMonteCarlo(bakeCheckBox.isSelected());
			}
		});
		
		enableEmitters.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				renderController.setEmitters(enableEmitters.isSelected());
			}
		});
		
		directLight.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				renderController.setDirectLight(directLight.isSelected());
			}
		});
		
		fovField.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				JTextField source = (JTextField) e.getSource();
				try {
					double value = Double.parseDouble(source.getText());
					value = Math.max(value, RenderController.MIN_FOV);
					value = Math.min(value, RenderController.MAX_FOV);
					renderController.setFov(value);
					updateFovSlider();
				} catch (NumberFormatException ex) {
				}
			}
		});
		
		dofField.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				JTextField source = (JTextField) e.getSource();
				try {
					double value = Double.parseDouble(source.getText());
					value = Math.max(value, RenderController.MIN_DOF);
					value = Math.min(value, RenderController.MAX_DOF);
					renderController.setSimDof(value < (RenderController.MAX_DOF - Ray.OFFSET));
					renderController.setDof(value);
					updateDofSlider();
				} catch (NumberFormatException ex) {
				}
			}
		});
		
		focalOffsetField.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				JTextField source = (JTextField) e.getSource();
				try {
					double value = Double.parseDouble(source.getText());
					value = Math.max(value, RenderController.MIN_FOCAL_OFFSET);
					value = Math.min(value, RenderController.MAX_FOCAL_OFFSET);
					renderController.setFocalOffset(value);
					updateFocalOffsetSlider();
				} catch (NumberFormatException ex) {
				}
			}
		});
	}
	
	protected void updateDofField() {
		if (!renderController.getSimDof())
			dofField.setText("inf");
		else
			dofField.setText(String.format("%.2f", renderController.getDof()));
	}
	
	protected void updateFocalOffsetField() {
		focalOffsetField.setText(String.format("%.2f", renderController.getFocalOffset()));
	}

	protected void updateFovField() {
		fovField.setText(String.format("%.2f", renderController.getFov()));
	}
	
	protected void updateDofSlider() {
		if (!renderController.getSimDof()) {
			dofSlider.setValue(dofSlider.getMaximum());
		} else {
			double value = (renderController.getDof() - RenderController.MIN_DOF)
					/ (RenderController.MAX_DOF - RenderController.MIN_DOF);
			double scale = dofSlider.getMaximum() - dofSlider.getMinimum();
			dofSlider.setValue((int) (value * scale + dofSlider.getMinimum()));
		}
	}
	
	protected void updateFocalOffsetSlider() {
		double value = (renderController.getFocalOffset() - RenderController.MIN_FOCAL_OFFSET)
				/ (RenderController.MAX_FOCAL_OFFSET - RenderController.MIN_FOCAL_OFFSET);
		double scale = focalOffsetSlider.getMaximum() - focalOffsetSlider.getMinimum();
		focalOffsetSlider.setValue((int) (value * scale + focalOffsetSlider.getMinimum()));
	}

	protected void updateFovSlider() {
		double value = (renderController.getFov() - RenderController.MIN_FOV)
				/ (RenderController.MAX_FOV - RenderController.MIN_FOV);
		double scale = fovSlider.getMaximum() - fovSlider.getMinimum();
		fovSlider.setValue((int) (value * scale + fovSlider.getMinimum()));
	}

	public void setStatusText(final String text) {
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				statusText.setText(text);
			}
		});
	}
}

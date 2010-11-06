package se.llbit.chunky.main;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.NumberFormat;
import java.util.Hashtable;

import javax.swing.ButtonGroup;
import javax.swing.GroupLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSeparator;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

@SuppressWarnings("serial")
public class Controls extends JPanel {
	
	private Chunky parent;
	private JTextField scaleField;
	private JSlider scaleSlider;
	private JTextField layerField;
	private JSlider layerSlider;
	private JButton deleteChunksBtn;
	private ImageIcon faceIcon;
	private JButton clearSelectionBtn;
	private JCheckBox topoOverlay;
	
	public Controls(Chunky chunky, Minimap minimap) {
		parent = chunky;
		
		setMinimumSize(new Dimension(257, 500));
		
		faceIcon = new ImageIcon(getClass().getResource("/face.png"));
		
		ButtonGroup buttonGroup1 = new ButtonGroup();
        JButton loaderingBtn = new JButton();
        deleteChunksBtn = new JButton();
        clearSelectionBtn = new JButton();
        JLabel viewLabel = new JLabel();
        JRadioButton layerModeBtn = new JRadioButton();
        JRadioButton surfaceModeBtn = new JRadioButton();
        JRadioButton caveModeBtn = new JRadioButton();
        JSeparator jSeparator1 = new JSeparator();
        JSeparator jSeparator2 = new JSeparator();
        JLabel scaleLabel = new JLabel();
        scaleField = new JFormattedTextField(NumberFormat.getInstance());
        scaleSlider = new JSlider(1, 16);
        JLabel layerLabel = new JLabel();
        layerField = new JFormattedTextField(NumberFormat.getInstance());
        layerSlider = new JSlider(0, 128);
        JLabel aboutLabel = new JLabel();
        JLabel dimLabel = new JLabel();
        topoOverlay = new JCheckBox();
        
        ButtonGroup buttonGroup2 = new ButtonGroup();
        JRadioButton earthBtn = new JRadioButton();
        JRadioButton netherBtn = new JRadioButton();
        
        dimLabel.setText("Dimension:");
        
        buttonGroup2.add(earthBtn);
        earthBtn.setText("earth");
        earthBtn.setSelected(true);
        earthBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setDimension(0);
			}
		});
        
        buttonGroup2.add(netherBtn);
        netherBtn.setText("nether");
        netherBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setDimension(-1);
			}
		});

        loaderingBtn.setText(Messages.getString("Controls.0")); //$NON-NLS-1$
        loaderingBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				JFileChooser fileChooser = new JFileChooser(getSavesDirectory());
				fileChooser.setDialogTitle(Messages.getString("Controls.1")); //$NON-NLS-1$
				fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
				int result = fileChooser.showOpenDialog(parent.frame);
				if (result == JFileChooser.APPROVE_OPTION) {
					parent.loadWorld(fileChooser.getSelectedFile().getAbsolutePath());
				}
			}
		});

        viewLabel.setText(Messages.getString("Controls.2")); //$NON-NLS-1$

        buttonGroup1.add(layerModeBtn);
        layerModeBtn.setText(Messages.getString("Controls.3")); //$NON-NLS-1$
        layerModeBtn.setSelected(true);
        layerModeBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setMode(Chunky.RENDER_LAYER);
			}
		});

        buttonGroup1.add(surfaceModeBtn);
        surfaceModeBtn.setText(Messages.getString("Controls.4")); //$NON-NLS-1$
        surfaceModeBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setMode(Chunky.RENDER_SURFACE);
			}
		});

        buttonGroup1.add(caveModeBtn);
        caveModeBtn.setText(Messages.getString("Controls.5")); //$NON-NLS-1$
        caveModeBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setMode(Chunky.RENDER_CAVES);
			}
		});
        

        scaleLabel.setText(Messages.getString("Controls.6")); //$NON-NLS-1$

        scaleField.setText(Messages.getString("Controls.7")+chunky.getScale()); //$NON-NLS-1$
        scaleField.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String text = scaleField.getText();
				parent.setScale(Integer.parseInt(text));
				setScale(parent.getScale());
			}
		});
        
        scaleSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				parent.setScale(source.getValue());
				setScale(parent.getScale());
			}
		});

        layerLabel.setText(Messages.getString("Controls.8")); //$NON-NLS-1$

        layerField.setText(Messages.getString("Controls.9")+chunky.getLayer()); //$NON-NLS-1$
        layerField.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String text = layerField.getText();
				parent.setLayer(Integer.parseInt(text));
				setLayer(parent.getLayer());
			}
		});
        
        layerSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				parent.setLayer(source.getValue());
				setLayer(parent.getLayer());
			}
		});
        
        topoOverlay.setText("topographic overlay");
        topoOverlay.setSelected(false);
        topoOverlay.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				parent.setTopographicalOverlay(topoOverlay.isSelected());
			}
		});
        
        deleteChunksBtn.setText(Messages.getString("Controls.10")); //$NON-NLS-1$
        deleteChunksBtn.setEnabled(false);
        deleteChunksBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				Object[] options = {Messages.getString("Controls.11"), //$NON-NLS-1$
						Messages.getString("Controls.12")}; //$NON-NLS-1$
				int n = JOptionPane.showOptionDialog(null,
						Messages.getString("Controls.13"), //$NON-NLS-1$
						Messages.getString("Controls.14"), //$NON-NLS-1$
						JOptionPane.YES_NO_OPTION,
						JOptionPane.WARNING_MESSAGE,
						null,
						options,
						options[0]);
				if (n == 1) {
					int n2 = JOptionPane.showOptionDialog(null,
							Messages.getString("Controls.15"), //$NON-NLS-1$
							Messages.getString("Controls.16"), //$NON-NLS-1$
							JOptionPane.YES_NO_OPTION,
							JOptionPane.WARNING_MESSAGE,
							null,
							options,
							options[0]);
					if (n2 == 1)
						parent.deleteSelectedChunks();
				}
			}
		});
        
        clearSelectionBtn.setText("Clear selection");
        clearSelectionBtn.setEnabled(false);
        clearSelectionBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.clearSelectedChunks();
				clearSelectionBtn.setEnabled(false);
				deleteChunksBtn.setEnabled(false);
			}
		});
        
        aboutLabel.setText(Messages.getString("Controls.AboutText")); //$NON-NLS-1$
        aboutLabel.setEnabled(false);
        
        GroupLayout layout = new GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(minimap, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jSeparator1, GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                    .addComponent(jSeparator2, GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                    .addComponent(aboutLabel, GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                    		.addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    				.addComponent(viewLabel)
                                    .addComponent(layerModeBtn)
                                    .addComponent(surfaceModeBtn)
                                    .addComponent(caveModeBtn)
                                    .addComponent(topoOverlay))
                            .addGap(18)
                    		.addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    				.addComponent(dimLabel)
                    				.addComponent(earthBtn)
                    				.addComponent(netherBtn)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING, false)
                            .addComponent(scaleField, GroupLayout.Alignment.LEADING, 0, 0, Short.MAX_VALUE)
                            .addComponent(scaleLabel, GroupLayout.Alignment.LEADING, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scaleSlider, GroupLayout.DEFAULT_SIZE, 202, Short.MAX_VALUE))
                    .addComponent(loaderingBtn, GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                    .addComponent(deleteChunksBtn, GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                    .addComponent(clearSelectionBtn, GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING, false)
                            .addComponent(layerField, GroupLayout.Alignment.LEADING, 0, 0, Short.MAX_VALUE)
                            .addComponent(layerLabel, GroupLayout.Alignment.LEADING, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(layerSlider, GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(minimap, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(loaderingBtn, GroupLayout.PREFERRED_SIZE, 33, GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                		.addComponent(viewLabel)
                		.addComponent(dimLabel))
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                		.addComponent(layerModeBtn)
                		.addComponent(earthBtn))
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                		.addComponent(surfaceModeBtn)
                		.addComponent(netherBtn))
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(caveModeBtn)
                .addComponent(topoOverlay)
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator1, GroupLayout.PREFERRED_SIZE, 10, GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(scaleLabel)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scaleField, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                    .addComponent(scaleSlider, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(layerLabel)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(layerField, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                    .addComponent(layerSlider, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addGap(25, 25, 25)
                .addComponent(jSeparator2, GroupLayout.PREFERRED_SIZE, 10, GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(deleteChunksBtn, GroupLayout.PREFERRED_SIZE, 33, GroupLayout.PREFERRED_SIZE)
                .addComponent(clearSelectionBtn, GroupLayout.PREFERRED_SIZE, 33, GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addComponent(aboutLabel)
                .addContainerGap(10, 10))
        );
	}
	
	public static File getSavesDirectory()
	{
		String home = System.getProperty(Messages.getString("Controls.18"), Messages.getString("Controls.19")); //$NON-NLS-1$ //$NON-NLS-2$
		String os = System.getProperty(Messages.getString("Controls.20")).toLowerCase(); //$NON-NLS-1$
		
		if (os.contains(Messages.getString("Controls.21"))) { //$NON-NLS-1$
			String appdata = System.getenv(Messages.getString("Controls.22")); //$NON-NLS-1$
			if (appdata != null)
				return new File(appdata, Messages.getString("Controls.23")); //$NON-NLS-1$
			else
				return new File(home, Messages.getString("Controls.24")); //$NON-NLS-1$
		} else if (os.contains(Messages.getString("Controls.25"))) { //$NON-NLS-1$
			return new File(home, Messages.getString("Controls.26")); //$NON-NLS-1$
		} else {
			return new File(home, Messages.getString("Controls.27")); //$NON-NLS-1$
		}
    }

	public void setLayer(int layer) {
		layerField.setText(Messages.getString("Controls.28")+layer); //$NON-NLS-1$
		layerSlider.setValue(layer);
	}
	
	public void setScale(int scale) {
		scaleField.setText(Messages.getString("Controls.29")+scale); //$NON-NLS-1$
		scaleSlider.setValue(scale);
	}
	
	public void setChunksSelected(boolean value) {
		deleteChunksBtn.setEnabled(value);
		clearSelectionBtn.setEnabled(value);
	}
	
	public void setPlayerY(int layer) {
		if (layer >= 0) {
			Hashtable<Integer, JLabel> labelTable = new Hashtable<Integer, JLabel>();
			labelTable.put(layer, new JLabel(faceIcon));
			layerSlider.setLabelTable(labelTable);
			layerSlider.setPaintLabels(true);
		} else {
			layerSlider.setLabelTable(null);
			layerSlider.setPaintLabels(false);
		}
	}
}

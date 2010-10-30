package se.llbit.chunky.main;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.NumberFormat;

import javax.swing.ButtonGroup;
import javax.swing.GroupLayout;
import javax.swing.JButton;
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
	
	public Controls(Chunky chunky, Minimap minimap) {
		parent = chunky;
		
		setMinimumSize(new Dimension(257, 500));
		
		ButtonGroup buttonGroup1 = new ButtonGroup();
        JButton loaderingBtn = new JButton();
        JButton deleteChunksBtn = new JButton();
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

        loaderingBtn.setText("Load World");
        loaderingBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				JFileChooser fileChooser = new JFileChooser(getSavesDirectory());
				fileChooser.setDialogTitle("Select World");
				fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
				int result = fileChooser.showOpenDialog(parent.frame);
				if (result == JFileChooser.APPROVE_OPTION) {
					parent.loadWorld(fileChooser.getSelectedFile().getAbsolutePath());
				}
			}
		});

        viewLabel.setText("View:");

        buttonGroup1.add(layerModeBtn);
        layerModeBtn.setText("layer");
        layerModeBtn.setSelected(true);
        layerModeBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setMode(Chunky.RENDER_LAYER);
			}
		});

        buttonGroup1.add(surfaceModeBtn);
        surfaceModeBtn.setText("surface");
        surfaceModeBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setMode(Chunky.RENDER_SURFACE);
			}
		});

        buttonGroup1.add(caveModeBtn);
        caveModeBtn.setText("caves");
        caveModeBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setMode(Chunky.RENDER_CAVES);
			}
		});
        

        scaleLabel.setText("Scale:");

        scaleField.setText(""+chunky.getScale());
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

        layerLabel.setText("Layer:");

        layerField.setText(""+chunky.getLayer());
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
        
        deleteChunksBtn.setText("Delete Selected Chunks");
        deleteChunksBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				Object[] options = {"Nevermind",
						"Delete the Chunks!"};
				int n = JOptionPane.showOptionDialog(null,
						"Delete the selected chunks? This can not be undone!",
						"Are you sure?",
						JOptionPane.YES_NO_OPTION,
						JOptionPane.WARNING_MESSAGE,
						null,
						options,
						options[0]);
				if (n == 1) {
					int n2 = JOptionPane.showOptionDialog(null,
							"Are you REALLY sure?",
							"For real this time.",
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
        
        GroupLayout layout = new GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(caveModeBtn)
                    .addComponent(surfaceModeBtn)
                    .addComponent(layerModeBtn)
                    .addComponent(minimap, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(viewLabel)
                    .addComponent(jSeparator1, GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                    .addComponent(jSeparator2, GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING, false)
                            .addComponent(scaleField, GroupLayout.Alignment.LEADING, 0, 0, Short.MAX_VALUE)
                            .addComponent(scaleLabel, GroupLayout.Alignment.LEADING, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scaleSlider, GroupLayout.DEFAULT_SIZE, 202, Short.MAX_VALUE))
                    .addComponent(loaderingBtn, GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                    .addComponent(deleteChunksBtn, GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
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
                .addComponent(viewLabel)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(layerModeBtn)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(surfaceModeBtn)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(caveModeBtn)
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
                .addContainerGap(75, Short.MAX_VALUE))
        );
	}
	
	public static File getSavesDirectory()
	{
		String home = System.getProperty("user.home", ".");
		String os = System.getProperty("os.name").toLowerCase();
		
		if (os.contains("win")) {
			String appdata = System.getenv("APPDATA");
			if (appdata != null)
				return new File(appdata, ".minecraft/saves/");
			else
				return new File(home, ".minecraft/saves/");
		} else if (os.contains("mac")) {
			return new File(home, "Library/Application Support/minecraft/saves/");
		} else {
			return new File(home, ".minecraft/saves/");
		}
    }

	public void setLayer(int layer) {
		layerField.setText(""+layer);
		layerSlider.setValue(layer);
	}
	
	public void setScale(int scale) {
		scaleField.setText(""+scale);
		scaleSlider.setValue(scale);
	}
}

package se.llbit.chunky.main;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

@SuppressWarnings("serial")
public class Controls extends JPanel {
	
	Chunky parent;
	
	public Controls(Chunky chunky) {
		parent = chunky;
		setPreferredSize(new Dimension(200, 600));
		JButton loadBtn = new JButton("Load World");
		loadBtn.addActionListener(new ActionListener() {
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
		
		JRadioButton pixelMode = new JRadioButton("pixels");
		pixelMode.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setMode(Chunky.RENDER_PIXELS);
			}
		});
		
		JRadioButton colorMode = new JRadioButton("colors");
		colorMode.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setMode(Chunky.RENDER_COLORS);
			}
		});
		
		JRadioButton tileMode = new JRadioButton("tiles");
		tileMode.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setMode(Chunky.RENDER_TILES);
			}
		});
		
		JRadioButton mapMode = new JRadioButton("map");
		mapMode.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				parent.setMode(Chunky.RENDER_MAP);
			}
		});
		
		tileMode.setSelected(true);
		
		JSlider scaleSlider = new JSlider(1, 16, Chunky.DEFAULT_SCALE);
		scaleSlider.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				JSlider source = (JSlider) e.getSource();
				parent.setScale(source.getValue());
			}
		});
		
		ButtonGroup group = new ButtonGroup();
		group.add(pixelMode);
		group.add(colorMode);
		group.add(tileMode);
		group.add(mapMode);
		
		add(loadBtn);
		add(tileMode);
		add(colorMode);
		add(pixelMode);
		add(mapMode);
		add(scaleSlider);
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
}

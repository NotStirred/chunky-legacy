package se.llbit.chunky.main;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;

@SuppressWarnings("serial")
public class Controls extends JPanel {
	
	Chunky parent;
	
	public Controls(Chunky chunky) {
		parent = chunky;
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
		
		add(loadBtn);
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

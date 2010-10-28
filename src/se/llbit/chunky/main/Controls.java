package se.llbit.chunky.main;

import java.awt.FileDialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
				JFileChooser fileChooser = new JFileChooser();
				fileChooser.setDialogTitle("Select World");
				fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
				int result = fileChooser.showOpenDialog(parent.frame);
				if (result == JFileChooser.APPROVE_OPTION) {
					parent.loadWorld();
				}
			}
		});
		
		JButton loadBtn2 = new JButton("Load World2");
		loadBtn2.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				FileDialog fd = new FileDialog(parent.frame, "Select World", FileDialog.LOAD);
				fd.show();
			}
		});
		
		add(loadBtn);
		add(loadBtn2);
	}
	
	

}

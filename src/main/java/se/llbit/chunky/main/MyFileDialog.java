package se.llbit.chunky.main;

import java.awt.FileDialog;
import java.awt.Frame;

public class MyFileDialog extends FileDialog {

	public MyFileDialog(Frame parent, String title, int mode) {
		super(parent, title, mode);
		
		setLocationRelativeTo(parent);
	}

}

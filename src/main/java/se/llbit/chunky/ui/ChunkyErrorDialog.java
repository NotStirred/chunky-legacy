package se.llbit.chunky.ui;

import java.util.logging.LogRecord;

import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class ChunkyErrorDialog extends JDialog {
	
	private JTabbedPane tabbedPane;

	public ChunkyErrorDialog() {
		super();
		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		
		setTitle("Unexpected Error Occurred");
		setLocationRelativeTo(null);
		tabbedPane = new JTabbedPane();
		getContentPane().add(tabbedPane);
		pack();
	}
	
	public synchronized void addRecord(LogRecord record) {
		tabbedPane.addTab("Error", new JPanel());
		pack();
		setVisible(true);
		requestFocus();
	}

}

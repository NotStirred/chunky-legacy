package se.llbit.chunky.ui;

import java.util.logging.Handler;
import java.util.logging.LogRecord;

import javax.swing.JOptionPane;

public class ChunkyErrorHandler extends Handler {
	
	ChunkyErrorDialog errorDialog = new ChunkyErrorDialog();

	@Override
	public void close() throws SecurityException {
		// do nothing
	}

	@Override
	public void flush() {
		// do nothing
	}

	@Override
	public void publish(LogRecord record) {
		if (!isLoggable(record))
			return;
		
		Throwable thrown = record.getThrown();
		
		errorDialog.addRecord(record);
	}

}

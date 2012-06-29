package se.llbit.chunky.ui;

import java.util.logging.Handler;
import java.util.logging.LogRecord;

import javax.swing.JOptionPane;

public class ChunkyErrorHandler extends Handler {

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
		
		JOptionPane.showMessageDialog(null,
				record.getMessage(), "An error occurred!", JOptionPane.ERROR_MESSAGE);
	}

}

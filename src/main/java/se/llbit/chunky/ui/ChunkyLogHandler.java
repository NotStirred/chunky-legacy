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
package se.llbit.chunky.ui;

import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * A log handler for the global Chunky logger.
 * @author Jesper Öqvist <jesper@llbit.se>
 */
public class ChunkyLogHandler extends Handler {
	
	private ChunkyErrorDialog errorDialog = new ChunkyErrorDialog();
	
	@Override
	public void close() throws SecurityException {
		// do nothing
	}

	@Override
	public void flush() {
		// do nothing
	}

	@Override
	public void publish(final LogRecord record) {
		if (record.getLevel() == Level.SEVERE) {
			SwingUtilities.invokeLater(new Runnable() {
				@Override
				public void run() {
					errorDialog.addRecord(record);
				}
			});
		} else if (record.getLevel() == Level.WARNING) {
			SwingUtilities.invokeLater(new Runnable() {
				@Override
				public void run() {
					JOptionPane.showMessageDialog(null,
							record.getMessage());
				}
			});
		}
	}

}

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

import java.awt.BorderLayout;
import java.util.logging.LogRecord;

import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.LayoutStyle.ComponentPlacement;

@SuppressWarnings("serial")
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
		JPanel panel = new JPanel();
		panel.setLayout(new BorderLayout());
		JTextArea textArea = new JTextArea(10, 50);
		textArea.setEditable(false);
		
		Throwable thrown = record.getThrown();
		if (thrown != null) {
			textArea.setText(record.getMessage() + "\n\n" + thrown.toString());
		} else {
			textArea.setText(record.getMessage());
		}
		
		JLabel lbl = new JLabel("<html>Please report this error to jesper@llbit.se.<br>" +
				"Include the text below, and a description of what caused the bug.");
		JScrollPane textScrollPane = new JScrollPane(textArea);
		JButton dismissBtn = new JButton("Dismiss");
		
		GroupLayout layout = new GroupLayout(panel);
		panel.setLayout(layout);
		layout.setHorizontalGroup(
				layout.createSequentialGroup()
					.addContainerGap()
					.addGroup(layout.createParallelGroup()
							.addComponent(lbl)
							.addComponent(textScrollPane)
							.addComponent(dismissBtn))
					.addContainerGap());
		layout.setVerticalGroup(
			layout.createSequentialGroup()
				.addContainerGap()
				.addComponent(lbl)
				.addPreferredGap(ComponentPlacement.RELATED)
				.addComponent(textScrollPane)
				.addPreferredGap(ComponentPlacement.RELATED)
				.addComponent(dismissBtn)
				.addContainerGap());
		
		tabbedPane.addTab("Error", panel);
		pack();
		setVisible(true);
		requestFocus();
	}

}

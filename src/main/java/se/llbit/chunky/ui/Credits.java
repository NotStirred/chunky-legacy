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

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Credits dialog
 */
@SuppressWarnings("serial")
public class Credits extends JDialog {
	
	/**
	 * Constructor
	 * @param parent
	 */
	public Credits(JFrame parent) {
		super(parent, "Chunky Credits");
		
		JTextArea credits = new JTextArea(
			"Programming:\n" +
			"Jesper Öqvist\n" +
			"\n" +
			"Special thanks to:\n" +
			"oldshoesbro\n" +
			"SmilyOrg\n"
		);
		JPanel panel = new JPanel(new BorderLayout());
		panel.add(new JScrollPane(credits));
		setContentPane(panel);
		pack();
		setLocationRelativeTo(parent);
	}
}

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
package se.llbit.chunky.main;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

import se.llbit.chunky.renderer.cl.RenderManager;
import se.llbit.chunky.renderer.ui.Canvas3D;

@SuppressWarnings("serial")
public class TestCL extends JFrame {
	
	private Canvas3D canvas;

	public TestCL() {
		super("OpenCL Test");
		
		JPanel panel = new JPanel(new BorderLayout());
		getContentPane().add(panel);
		
		canvas = new Canvas3D();
		panel.add(canvas, BorderLayout.CENTER);
		
		pack();
		canvas.init();
		
		setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
		
		try {
			RenderManager manager = new RenderManager(canvas);
			manager.start();
		} catch (Throwable t) {
			t.printStackTrace();
			System.exit(ERROR);
		}
	}
	
	public static void main(String[] args) {
		new TestCL().setVisible(true);
	}

}

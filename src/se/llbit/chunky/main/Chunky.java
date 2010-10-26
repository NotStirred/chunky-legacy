package se.llbit.chunky.main;

import java.awt.Canvas;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;

@SuppressWarnings("serial")
public class Chunky extends Canvas {
	
	private BufferStrategy strategy;

	public Chunky() {
		JFrame frame = new JFrame("Chunky");
		Container panel = frame.getContentPane();
		panel.setLayout(new BoxLayout(frame.getContentPane(),BoxLayout.Y_AXIS));
		setPreferredSize(new Dimension(800, 600));
		setIgnoreRepaint(true);
		panel.add(this);
		frame.pack();
		frame.setIconImage(new ImageIcon("chunky.png").getImage());
		frame.setResizable(true);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLocationByPlatform(true);
		frame.setVisible(true);
		
		createBufferStrategy(2);
		strategy = getBufferStrategy();
		requestFocus();
	}
	
	public static void main(String[] args) {
		try {
			new Chunky().loop();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	private void loop() throws InterruptedException {
		while (true) {
			Graphics g = strategy.getDrawGraphics();
			repaint(g);
			g.dispose();
			strategy.show();
			
			Thread.sleep(1000);
		}
	}

	private void repaint(Graphics g) {
		g.fillOval(100, 100, 10, 30);
	}

}

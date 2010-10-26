package se.llbit.chunky.main;

import java.awt.Canvas;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.Transparency;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;

import javax.imageio.ImageIO;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;

import se.llbit.chunky.world.World;

@SuppressWarnings("serial")
public class Chunky extends Canvas {
	
	public static int[] terrainmap = new int[] {
	/*		   0     1     2     3     4     5     6     7     8     9     A     B     C     D     E     F   */
	/*0*/	  -1, 0x01, 0x00, 0x02, 0x10, 0x04,   -1, 0x11, 0xCD, 0xCD, 0xED, 0xED, 0x12, 0x13, 0x20, 0x21,
	/*1*/	0x22, 0x15, 0x35, 0x30, 0x31, 0x40,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*2*/	0x24, 0x25,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1, 0x05, 0x06, 0x07, 0x08, 0x23,
	/*3*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*4*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*5*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*6*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*7*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*8*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*9*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*A*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*B*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*C*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*D*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*F*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
			  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1
	};
	private BufferStrategy strategy;
	private Image[] terrain;
	private World world = new World();
	private int layer = 0;

	public Chunky() {
		JFrame frame = new JFrame("Chunky");
		Container panel = frame.getContentPane();
		panel.setLayout(new BoxLayout(frame.getContentPane(),BoxLayout.Y_AXIS));
		setPreferredSize(new Dimension(800, 600));
		setIgnoreRepaint(true);
		panel.add(this);
		frame.pack();
		frame.setIconImage(Toolkit.getDefaultToolkit().getImage(
			       getClass().getClassLoader().getResource("chunky.png")));
		frame.setIconImage(new ImageIcon("chunky.png").getImage());
		frame.setResizable(true);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLocationByPlatform(true);
		frame.setVisible(true);
		
		createBufferStrategy(2);
		strategy = getBufferStrategy();
		requestFocus();
		
		loadBitmaps();
		loadWorld();
	}
	
	private void loadWorld() {
		world.load(System.getProperty("user.home")+"\\AppData\\Roaming\\.minecraft\\saves\\World1");
	}

	private void loadBitmaps() {
		
		BufferedImage source = null;
		try {
			URL url = new File("terrain.png").toURI().toURL();
			source = ImageIO.read(url);
		} catch (IOException e) {
			try {
				URL url = getClass().getClassLoader().getResource("terrain.png");
				source = ImageIO.read(url);
			} catch (IOException e1) {
				e1.printStackTrace();
			}
		}
		
		GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
		terrain = new Image[16*16];
		int k = 0;
		for (int i = 0; i < 16; ++i) {
			for (int j = 0; j < 16; ++j) {
				terrain[k] = gc.createCompatibleImage(16, 16, Transparency.BITMASK);
				terrain[k++].getGraphics().drawImage(source, 0, 0, 16, 16, j*16, i*16, j*16+16, i*16+16, null);
			}
		}
		
	}

	public static void main(String[] args) {
		Chunky thisObj = new Chunky();
		thisObj.loop();
	}

	private void loop() {
		try {
			while (true) {
				doFrame();
				Thread.sleep(1000);
			}
		} catch (InterruptedException e) {
		}
	}

	private void doFrame() {
		Graphics g = strategy.getDrawGraphics();
		world.renderLayer(g, terrain, layer, 0, 0, (getWidth()+254)/256, (getHeight()+254)/256);
		g.dispose();
		strategy.show();
		
		layer = (layer+1)%128;
	}

}

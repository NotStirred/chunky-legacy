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
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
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
	/*	   0     1     2     3     4     5     6     7     8     9     A     B     C     D     E     F   */
	/*0*/	  -1, 0x01, 0x00, 0x02, 0x10, 0x04, 0x0F, 0x11, 0xCD, 0xCD, 0xED, 0xED, 0x12, 0x13, 0x20, 0x21,
	/*1*/	0x22, 0x15, 0x34, 0x30, 0x31,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*2*/	  -1,   -1,   -1, 0x40,   -1, 0x0D, 0x0C, 0x1D, 0x1C, 0x17, 0x16, 0x05, 0x06, 0x07, 0x09, 0x23,
	/*3*/	0x24, 0x25, 0x50, 0x1F, 0x41, 0x04, 0x19, 0x64, 0x32, 0x18, 0x2B, 0x5F, 0x57, 0x01, 0x01,   -1,
	/*4*/	0x51, 0x53, 0x80, 0x10,   -1, 0x60,   -1, 0x52,   -1, 0x33, 0x33, 0x73, 0x63,   -1, 0x42, 0x43,
	/*5*/	0x42, 0x45, 0x48, 0x49, 0x4B,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*6*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*7*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*8*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*9*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*A*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*B*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*C*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*D*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
	/*F*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1
	};
	private BufferStrategy strategy;
	private Image[] terrain;
	private World world = new World();
	private int layer = 11;
	private int x0 = 0;
	private int z0 = 0;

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
		
		MyListener listener = new MyListener();
		frame.addComponentListener(listener);
		this.addMouseListener(listener);
		this.addMouseMotionListener(listener);
		this.addMouseWheelListener(listener);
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
				System.exit(1);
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
		thisObj.refresh();
		thisObj.loop();
	}

	private void loop() {
		try {
			while (true) {
				//refresh();
				//layer = (layer+1)%128;
				Thread.sleep(1000);
			}
		} catch (InterruptedException e) {
		}
	}

	private synchronized void refresh() {
		int width = getWidth();
		int height = getHeight();
		Graphics g = strategy.getDrawGraphics();
		world.renderLayer(g, terrain, layer, x0, z0, x0+width, z0+height, width, height);
		g.dispose();
		strategy.show();
	}
	
	public class MyListener implements MouseListener, MouseMotionListener, ComponentListener, MouseWheelListener {
		private int ox = 0;
		private int oy = 0;
		public MyListener() {
		}
		private void setOrigin(MouseEvent e) {
			ox = e.getX();
			oy = e.getY();			
		}
		@Override
		public void mouseClicked(MouseEvent e) {
		}
		@Override
		public void mouseEntered(MouseEvent e) {
		}
		@Override
		public void mouseExited(MouseEvent e) {
		}
		@Override
		public void mousePressed(MouseEvent e) {
			setOrigin(e);
		}
		@Override
		public void mouseReleased(MouseEvent e) {
			x0 -= e.getX()-ox;
			z0 -= e.getY()-oy;
			setOrigin(e);
			refresh();
		}
		@Override
		public void mouseDragged(MouseEvent e) {
			x0 -= e.getX()-ox;
			z0 -= e.getY()-oy;
			setOrigin(e);
			refresh();
		}
		@Override
		public void mouseMoved(MouseEvent e) {
		}
		@Override
		public void componentHidden(ComponentEvent arg0) {
		}
		@Override
		public void componentMoved(ComponentEvent arg0) {
			refresh();
		}
		@Override
		public void componentResized(ComponentEvent arg0) {
			refresh();
		}
		@Override
		public void componentShown(ComponentEvent arg0) {
			refresh();
		}
		@Override
		public void mouseWheelMoved(MouseWheelEvent e) {
			layer = layer + e.getWheelRotation();
			layer = Math.min(127, layer);
			layer = Math.max(0, layer);
			refresh();
		}
	}

}

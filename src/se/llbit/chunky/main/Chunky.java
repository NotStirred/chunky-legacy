package se.llbit.chunky.main;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Toolkit;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferStrategy;
import java.net.URL;

import javax.swing.GroupLayout;
import javax.swing.JFrame;
import javax.swing.LayoutStyle;

import se.llbit.chunky.world.World;

@SuppressWarnings("serial")
public class Chunky extends Canvas {
	
	public static final int[] terrainmap = new int[] {
	/*	   0     1     2     3     4     5     6     7     8     9     A     B     C     D     E     F   */
	/*0*/	  -1, 0x01, 0x00, 0x02, 0x10, 0x04, 0x0F, 0x11, 0xCD, 0xCD, 0xED, 0xED, 0x12, 0x13, 0x20, 0x21,
	/*1*/	0x22, 0x15, 0x35, 0x30, 0x31,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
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
	
	public static final int RENDER_LAYER = 0;
	public static final int RENDER_SURFACE = 1;
	public static final int RENDER_CAVES = 2;
	
	public static final int DEFAULT_SCALE = 8;
	
	private int rendermode = RENDER_LAYER;
	
	private BufferStrategy strategy;
	private World world = new World();
	public JFrame frame;
	
	private static final double origin_x = 0.5;
	private static final double origin_z = 0.5;
	private double x0 = origin_x;
	private double z0 = origin_z;

	private Minimap minimap;

	private int scale = DEFAULT_SCALE;

	private Controls controls;

	public Chunky() {
		minimap = new Minimap(world);
		controls = new Controls(this, minimap);
		setMinimumSize(new Dimension(10, 10));
		setPreferredSize(new Dimension(800, 600));
		setBackground(Color.white);
		setupFrame();
		
		URL url = getClass().getResource(Messages.getString("Chunky.icon")); //$NON-NLS-1$
		if (url != null)
			frame.setIconImage(Toolkit.getDefaultToolkit().getImage(url));
		
		createBufferStrategy(2);
		strategy = getBufferStrategy();
		
		minimap.init();
		
		MyListener listener = new MyListener();
		frame.addComponentListener(listener);
		this.addMouseListener(listener);
		this.addMouseMotionListener(listener);
		this.addMouseWheelListener(listener);
		this.addKeyListener(listener);
		
		requestFocus();
	}
	
	private void setupFrame() {
		frame = new JFrame(Messages.getString("Chunky.appname")+" "+Messages.getString("Chunky.versionstring")); //$NON-NLS-1$ //$NON-NLS-2$
		
        GroupLayout layout = new GroupLayout(frame.getContentPane());
        frame.getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(this, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(controls, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addComponent(controls, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(this, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        frame.pack();
        
        frame.setResizable(true);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLocationByPlatform(true);
		frame.setVisible(true);
	}

	public synchronized void loadWorld(String path) {
		x0 = origin_x;
		z0 = origin_z;
		world.loadWorld(path);
		updateView();
		refresh();
	}
	
	public synchronized int getScale() {
		return scale;
	}
	
	public synchronized void updateView() {
		int width = getWidth();
		int height = getHeight();
		double mw = width/(double)(16*scale*2);
		double mh = height/(double)(16*scale*2);
		world.setView(x0 - mh, z0 - mw, x0 + mh, z0 + mw, getScale());
	}

	public static void main(String[] args) {
		Chunky thisObj = new Chunky();
		thisObj.refresh();
		thisObj.loop();
	}

	private void loop() {
		try {
			while (true) {
				if (world.updated())
					refresh();
				Thread.sleep(200);
			}
		} catch (InterruptedException e) {
		}
	}

	public synchronized void refresh() {
		int width = getWidth();
		int height = getHeight();
		Graphics g = strategy.getDrawGraphics();
		
		double mw = width/(double)(16*scale*2);
		double mh = height/(double)(16*scale*2);
		double wx0 = x0-mh;
		double wx1 = x0+mh;
		double wz0 = z0-mw;
		double wz1 = z0+mw;
		if (rendermode == RENDER_LAYER) {
			world.renderLayer(g, wx0, wz0, wx1, wz1, scale, width, height);
		} else if (rendermode == RENDER_SURFACE) {
			world.renderSurface(g, wx0, wz0, wx1, wz1, scale, width, height);
		} else if (rendermode == RENDER_CAVES) {
			world.renderCaves(g, wx0, wz0, wx1, wz1, scale, width, height);
		}
		minimap.drawViewRect(g, x0, z0, wx0, wz0, wx1, wz1, scale);
		g.dispose();
		strategy.show();
		minimap.refresh(x0, z0, rendermode,
				wx0, wz0, wx1, wz1);
	}

	public class MyListener implements MouseListener, MouseMotionListener, ComponentListener,
		MouseWheelListener, KeyListener {
		private int ox = 0;
		private int oy = 0;
		private boolean ctrlModifier = false;
		public MyListener() {
		}
		private void setOrigin(MouseEvent e) {
			ox = e.getX();
			oy = e.getY();			
		}
		private void onDrag(MouseEvent e) {
			int dx = ox - e.getX();
			int dy = oy - e.getY();
			if (dx != 0 || dy != 0) {
				x0 += dy / (double)(scale*16);
				z0 -= dx / (double)(scale*16);
				setOrigin(e);
				updateView();
				refresh();
			}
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
			onDrag(e);
			
		}
		@Override
		public void mouseDragged(MouseEvent e) {
			onDrag(e);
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
			updateView();
			refresh();
		}
		@Override
		public void componentShown(ComponentEvent arg0) {
			refresh();
		}
		@Override
		public void mouseWheelMoved(MouseWheelEvent e) {
			int diff = e.getWheelRotation();
			
			if (!ctrlModifier) {
				setLayer(getLayer() + diff);
				controls.setLayer(getLayer());
			} else {
				setScale(getScale() - diff);
				controls.setScale(getScale());
			}
		}
		@Override
		public void keyPressed(KeyEvent e) {
			if (e.getKeyCode() == KeyEvent.VK_CONTROL)
				ctrlModifier  = true;
		}
		@Override
		public void keyReleased(KeyEvent e) {
			if (e.getKeyCode() == KeyEvent.VK_CONTROL)
				ctrlModifier  = false;
		}
		@Override
		public void keyTyped(KeyEvent e) {
		}
	}

	public synchronized void setMode(int mode) {
		rendermode = mode;
		updateView();
		refresh();
	}

	public synchronized void setScale(int value) {
		int scaleNew = Math.max(1, Math.min(16, value));
		if (scaleNew != scale) {
			scale = scaleNew;
			updateView();
			refresh();
		}
	}
	
	public synchronized void setLayer(int value) {
		int layerNew = Math.max(0, Math.min(127, value));
		if (layerNew != world.getCurrentLayer()) {
			world.setCurrentLayer(layerNew);
			updateView();
			refresh();
		}
	}
	
	public synchronized int getLayer() {
		return world.getCurrentLayer();
	}

}

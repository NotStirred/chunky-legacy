package se.llbit.chunky.main;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;

import se.llbit.chunky.world.World;

@SuppressWarnings("serial")
public class Minimap extends Canvas {
	
	private BufferStrategy strategy;
	private Font dirFont = new Font("Sans serif", Font.BOLD, 11);

	public Minimap() {
		setBackground(Color.white);
		setPreferredSize(new Dimension(150, 150));
		setMinimumSize(new Dimension(100, 100));
		setIgnoreRepaint(true);
	}
	
	public void init() {
		createBufferStrategy(2);
		strategy = getBufferStrategy();
	}
	
	public void drawViewRect(Graphics g, double x0, double z0,
			double vx0, double vz0, double vx1, double vz1, int scale) {
		int width = getWidth();
		int height = getHeight();
		double mw = width/(double)(16*2);
		double mh = height/(double)(16*2);
		double wx0 = x0-mh;
		double wx1 = x0+mh;
		double wz0 = z0-mw;
		double wz1 = z0+mw;
		g.setColor(Color.orange);
		g.drawRect((int)Math.round((wz0 - vz0)*scale*16), (int)Math.round((wx0 - vx0)*scale*16),
				(int)Math.round((wz1-wz0)*scale*16), (int)Math.round((wx1-wx0)*scale*16));
	}
	
	public void refresh(World w, double x0, double z0, int rendermode,
			double vx0, double vz0, double vx1, double vz1) {
		int width = getWidth();
		int height = getHeight();
		Graphics g = strategy.getDrawGraphics();
		
		double mw = width/(double)(16*2);
		double mh = height/(double)(16*2);
		double wx0 = x0-mh;
		double wx1 = x0+mh;
		double wz0 = z0-mw;
		double wz1 = z0+mw;
		if (rendermode == Chunky.RENDER_SURFACE)
			w.renderLayer(g, wx0, wz0, wx1, wz1, 1, width, height);
		else
			w.renderSurface(g, wx0, wz0, wx1, wz1, 1, width, height);
		
		g.setColor(Color.orange);
		g.drawRect((int)Math.round((vz0 - wz0)*16), (int)Math.round((vx0 - wx0)*16),
				(int)Math.round((vz1-vz0)*16), (int)Math.round((vx1-vx0)*16));
		
		g.setFont(dirFont);
		g.setColor(Color.red);
		g.drawString("N", width/2, 10);
		
		g.dispose();
		strategy.show();
	}

}

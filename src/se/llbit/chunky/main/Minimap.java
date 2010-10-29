package se.llbit.chunky.main;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;

import se.llbit.chunky.world.World;

@SuppressWarnings("serial")
public class Minimap extends Canvas {
	
	private World world;
	private BufferStrategy strategy;

	public Minimap(World w) {
		world = w;
		setBackground(Color.white);
		setPreferredSize(new Dimension(100, 100));
	}
	
	public void init() {
		createBufferStrategy(2);
		strategy = getBufferStrategy();
	}
	
	public void refresh(double x0, double z0, int rendermode) {
		int width = getWidth();
		int height = getHeight();
		Graphics g = strategy.getDrawGraphics();
		
		double mw = width/(double)(16*2);
		double mh = height/(double)(16*2);
		double wx0 = x0-mh;
		double wx1 = x0+mh;
		double wz0 = z0-mw;
		double wz1 = z0+mw;
		if (rendermode == Chunky.RENDER_SLICE)
			world.renderMap(g, wx0, wz0, wx1, wz1, 1, width, height);
		else if (rendermode == Chunky.RENDER_MAP)
			world.renderSlice(g, wx0, wz0, wx1, wz1, 1, width, height);
		
		g.dispose();
		strategy.show();
	}

}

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
		double mw = width/(double)(16*2);
		double mh = height/(double)(16*2);
		Graphics g = strategy.getDrawGraphics();
		if (rendermode == Chunky.RENDER_SLICE)
			world.renderMap(g, x0-mw, z0-mh, x0+mw, z0+mh, 1, width, height);
		else if (rendermode == Chunky.RENDER_MAP)
			world.renderSlice(g, x0-mw, z0-mh, x0+mw, z0+mh, 1, width, height);
		g.dispose();
		strategy.show();
	}

}

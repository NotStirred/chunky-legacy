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
	
	public void refresh(int x0, int z0) {
		int width = getWidth()/2;
		int height = getHeight()/2;
		Graphics g = strategy.getDrawGraphics();
		world.renderMap(g, x0-width, z0-height, x0+width, z0+height, width, height);
		g.dispose();
		strategy.show();
	}

}

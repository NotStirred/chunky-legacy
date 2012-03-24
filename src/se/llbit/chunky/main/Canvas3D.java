package se.llbit.chunky.main;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.util.List;

import javax.vecmath.Matrix3f;
import javax.vecmath.Vector3f;

import se.llbit.chunky.octree.Octree;

@SuppressWarnings("serial")
public class Canvas3D extends Canvas {
	
    private BufferStrategy strategy;

    public Canvas3D() {
        setBackground(Color.white);
        setPreferredSize(new Dimension(600, 600));
        setMinimumSize(new Dimension(100, 100));
        setIgnoreRepaint(true);
    }
    
    public void init() {
        createBufferStrategy(2);
        strategy = getBufferStrategy();
    }

	@Override
    public Graphics getGraphics() {
		return strategy.getDrawGraphics();
	}
	
	public synchronized void update() {
		if (isDisplayable()) {
            strategy.show();
        }
	}
	
}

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
	
	public static final int CHUNKS_X = 6;
	public static final int CHUNKS_Z = 6;
    
    private BufferStrategy strategy;
    private Octree octree;

    public Canvas3D(List<byte[]> blockData) {
        octree = new Octree(10);
        for (int x = 0; x < CHUNKS_X; ++x) {
            for (int z = 0; z < CHUNKS_Z; ++z) {
                byte[] data = blockData.get(x + z*CHUNKS_X);
                for (int cy = 0; cy < 256; ++cy) {
                    for (int cz = 0; cz < 16; ++cz) {
                        for (int cx = 0; cx < 16; ++cx) {
                            octree.set(0xFF & data[cx + 16 * (cz + 16 * cy)],
                            		cx + x*16 - CHUNKS_X * 8, cy, cz + z*16 - CHUNKS_Z * 8);
                        }
                    }
                }
            }
        }
        
        setBackground(Color.white);
        setPreferredSize(new Dimension(600, 600));
        setMinimumSize(new Dimension(100, 100));
        setIgnoreRepaint(true);
    }
    
    public void init() {
        createBufferStrategy(2);
        strategy = getBufferStrategy();
    }

    private static int frame = 0;
    public void refresh(BufferedImage img, int value, int width, int height, int xoffs) {
    	
    	int canvasWidth = getWidth();
    	int canvasHeight= getHeight();
        
        Matrix3f worldTransform = new Matrix3f();
        worldTransform.rotY((float) (- (Math.PI / 50) * value) + 0.5f * frame);
        Matrix3f tmp = new Matrix3f();
        tmp.rotZ(-.5f);
        worldTransform.mul(tmp);
        Matrix3f cameraTransform = new Matrix3f(worldTransform);
        tmp.rotZ(-0.2f);
        cameraTransform.mul(tmp);
        
        Vector3f light = new Vector3f(new float[] { .4f, -1, .4f });
        light.normalize();
        
        Vector3f o = new Vector3f(new float[] { 0, 150, 0 });
        worldTransform.transform(o);
        for (int x = 0; x < width; ++x) {
            for (int y = 0; y < height; ++y) {
                Vector3f d = new Vector3f(new float[] {
                        -1 + (2.f * y) / canvasHeight,
                        -2.f,
                        1 - (2.f * (x+xoffs)) / canvasWidth
                });
                d.normalize();
                cameraTransform.transform(d);
                
                float[] c = octree.trace(d, new Vector3f(o), new Vector3f(),
                		worldTransform, light, new float[] { 1, 1, 1, 0 },
                		0, 0);
                img.setRGB(x, y, new Color(c[0], c[1], c[2]).getRGB());
            }
        }
    }

    public Graphics getGraphics() {
    	return strategy.getDrawGraphics();
    }
    
    private boolean doneFirst;
	private boolean doneSecond;
	private Graphics graphics;
    
    public synchronized void setFirst(BufferedImage first) {
    	if (!doneSecond)
    		graphics = strategy.getDrawGraphics();
    	
		graphics.drawImage(first, 0, 0, null);
		doneFirst = true;
		if (doneSecond)
			update();
	}
	
	public synchronized void setSecond(BufferedImage second, int x) {
		if (!doneFirst)
    		graphics = strategy.getDrawGraphics();
		
		graphics.drawImage(second, x, 0, null);
		doneSecond = true;
		if (doneFirst)
			update();
	}

	public synchronized void update() {
		if (isDisplayable()) {
            graphics.dispose();
            strategy.show();
        }
		doneFirst = doneSecond = false;
		frame += 1;
	}
	
	boolean second = false;
	public synchronized void waitSecond() throws InterruptedException {
		while (!second)
			wait();
		second = false;
	}
	
	public synchronized void notifyFirst() throws InterruptedException {
		second = true;
		notifyAll();
	}
	
	boolean first = false;
	public synchronized void waitFirst() throws InterruptedException {
		while (!first)
			wait();
		first = false;
	}
	
	public synchronized void notifySecond() throws InterruptedException {
		first = true;
		notifyAll();
	}

}

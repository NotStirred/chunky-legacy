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
import se.llbit.chunky.world.Block;

@SuppressWarnings("serial")
public class Canvas3D extends Canvas {
	
	public static final int CHUNKS_X = 6;
	public static final int CHUNKS_Z = 6;
    
    private BufferStrategy strategy;
    private BufferedImage image;
    private int width;
    private int height;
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

    private static int frame = 0;
    public void refresh(int value) {
        if (getWidth() != width || getHeight() != height)
            initBufferImage();
        
        Matrix3f worldTransform = new Matrix3f();
        worldTransform.rotY((float) (- (Math.PI / 50) * value) + 0.5f * frame);
        Matrix3f tmp = new Matrix3f();
        tmp.rotZ(-.5f);
        worldTransform.mul(tmp);
        Matrix3f cameraTransform = new Matrix3f(worldTransform);
        tmp.rotZ(-0.2f);
        cameraTransform.mul(tmp);
        
        long millis = System.currentTimeMillis();
        
        Vector3f light = new Vector3f(new float[] { .4f, -1, .4f });
        light.normalize();
        
        Vector3f o = new Vector3f(new float[] { 0, 150, 0 });
        worldTransform.transform(o);
        for (int x = 0; x < width; ++x) {
            for (int y = 0; y < height; ++y) {
            	image.setRGB(x, y, 0xFFFFFFFF);
                Vector3f d = new Vector3f(new float[] {
                        -1 + (2.f * y) / height,
                        -2.f,
                        1 - (2.f * x) / width
                });
                d.normalize();
                cameraTransform.transform(d);
                
                Vector3f n = new Vector3f();
                
                int blockId = octree.trace(d, new Vector3f(o), n);
                
                worldTransform.transform(n);
                
                Block block = Block.values()[blockId];
                if (block != Block.AIR) {
                	float[] color = new float[4];
                	block.getAvgColor().getColorComponents(color);
                	Vector3f cv = new Vector3f(color);
                	cv.scale(n.dot(light));
                	cv.clamp(0, 1);
                    image.setRGB(x, y, new Color(cv.x, cv.y, cv.z).getRGB());
                }
            }
        }
        millis = System.currentTimeMillis() - millis;
        System.out.println("rendered frame " + (frame++) + " (" + (millis / 1000.f) + "s)");
        
        if (isDisplayable()) {
            Graphics g = strategy.getDrawGraphics();
            g.clearRect(0, 0, width, height);
            g.drawImage(image, 0, 0, null);
            g.dispose();
            strategy.show();
        }
    }

    public void init() {
        createBufferStrategy(2);
        strategy = getBufferStrategy();
        initBufferImage();
    }

    private void initBufferImage() {
        width = getWidth();
        height = getHeight();
        image = new BufferedImage(width, height, BufferedImage.TYPE_4BYTE_ABGR);
    }

}

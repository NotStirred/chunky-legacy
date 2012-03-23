package se.llbit.chunky.main;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;

import javax.vecmath.Matrix3f;
import javax.vecmath.Vector3f;

import se.llbit.chunky.world.Block;

@SuppressWarnings("serial")
public class Canvas3D extends Canvas {
    
    private BufferStrategy strategy;
    private BufferedImage image;
    private int width;
    private int height;
    private byte[] blockData;

    public Canvas3D(byte[] blockData) {
        
        this.blockData = blockData;
        
        setBackground(Color.white);
        setPreferredSize(new Dimension(150, 150));
        setMinimumSize(new Dimension(100, 100));
        setIgnoreRepaint(true);
    }

    static int frame = 0;
    
    public void refresh() {
        if (getWidth() != width || getHeight() != height)
            initBufferImage();
        
        Matrix3f rot = new Matrix3f();
        rot.rotZ(-0.2f);
        
        long millis = System.currentTimeMillis();
        
        Vector3f o = new Vector3f(new float[] { 8, 100, 8 });
        rot.transform(o);
        float r = .2f;
        for (int x = 0; x < width; ++x) {
            for (int y = 0; y < height; ++y) {
                image.setRGB(x, y, 0xFFFFFFFF);
                
                Vector3f d = new Vector3f(new float[] {
                        -1 + (2.f * y) / height,
                        -2.f,
                        1 - (2.f * x) / width
                });
                d.normalize();
                rot.transform(d);
                
                ray_hit:
                for (int cy = 65; cy >= 43; --cy)
                {
                    for (int cz = 15; cz >= 0; --cz) {
                        for (int cx = 15; cx >= 0; --cx) {
                            
                            Block block = Block.values()[0xFF & blockData[cx + 16 * (cz + 16 * cy)]];
                            if (block == Block.AIR)
                                continue;
                            
                            Vector3f d2 = new Vector3f(new float[] {
                                    o.x - cx, o.y - cy, o.z - cz
                            });
                            
                            float B = 2 * d.dot(d2);
                            float C = d2.lengthSquared() - r*r;
                            
                            double disc = B*B - 4*C;
                            
                            if (disc >= 0) {
                                double q;
                                if (B < 0)
                                    q = (-B + Math.sqrt(disc)) / 2;
                                else
                                    q = (-B - Math.sqrt(disc)) / 2;
                                
                                double t0 = q;
                                double t1 = C / q;
                                if (t0 > t1) {
                                    double tmp = t0;
                                    t0 = t1;
                                    t1 = tmp;
                                }
                                
                                if (t1 >= 0) {
                                    image.setRGB(x, y, block.getAvgRGB());
                                    break ray_hit;
                                }
                            }
                        }
                    }
                }
            }
        }
        millis = System.currentTimeMillis() - millis;
        System.out.println("rendered frame " + (frame++) + " (" + (millis / 1000.f) + "s)");
        
        Graphics g = strategy.getDrawGraphics();
        g.drawImage(image, 0, 0, null);
        g.dispose();
        strategy.show();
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

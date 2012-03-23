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
                int blockId = octree.trace(d, new Vector3f(new float[] {
                        o.x + d.x * 0.01f,
                        o.y + d.y * 0.01f,
                        o.z + d.z * 0.01f
                }), n);
                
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
                
                /*
                // AABB check
                float tNear = Float.NEGATIVE_INFINITY;
                float tFar = Float.POSITIVE_INFINITY;

                if (d.x == 0) {
                    if (o.x < 0 || o.x > 16)
                        break next_ray;
                } else {
                    float t1 = - o.x / d.x;
                    float t2 = (16 - o.x) / d.x;
                    if (t1 > t2) {
                        float tmp = t1;
                        t1 = t2;
                        t2 = tmp;
                    }
                    if (t1 > tNear) tNear = t1;
                    if (t2 < tFar) tFar = t2;
                    if (tNear > tFar) continue next_ray;
                    if (tFar < 0) continue next_ray;
                }
                
                if (d.y == 0) {
                    if (o.y < 0 || o.y > 256)
                        continue next_ray;
                } else {
                    float t1 = - o.y / d.y;
                    float t2 = (256 - o.y) / d.y;
                    if (t1 > t2) {
                        float tmp = t1;
                        t1 = t2;
                        t2 = tmp;
                    }
                    if (t1 > tNear) tNear = t1;
                    if (t2 < tFar) tFar = t2;
                    if (tNear > tFar) continue next_ray;
                    if (tFar < 0) continue next_ray;
                }
                
                if (d.z == 0) {
                    if (o.z < 0 || o.z > 16)
                        continue next_ray;
                } else {
                    float t1 = - o.z / d.z;
                    float t2 = (16 - o.z) / d.z;
                    if (t1 > t2) {
                        float tmp = t1;
                        t1 = t2;
                        t2 = tmp;
                    }
                    if (t1 > tNear) tNear = t1;
                    if (t2 < tFar) tFar = t2;
                    if (tNear > tFar) continue next_ray;
                    if (tFar < 0) continue next_ray;
                }
                
                ray_hit:
                for (int cy = 70; cy >= 0; --cy) {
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
                }*/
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

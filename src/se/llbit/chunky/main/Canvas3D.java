package se.llbit.chunky.main;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;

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

    static int i = 0;
    public void refresh() {
        if (getWidth() != width || getHeight() != height)
            initBufferImage();
        
        double ox = 0;
        double oy = 0;
        double oz = -10;
        double r = 4;
        for (int x = 0; x < width; ++x) {
            for (int y = 0; y < height; ++y) {
                double vx = 1 - (2.0 * x) / width;
                double vy = -1 + (2.0 * y) / height;
                double vz = 2;
                
                double len = Math.sqrt(vx*vx + vy*vy + vz*vz);
                vx /= len;
                vy /= len;
                vz /= len;
                
                double A = vx*vx + vy*vy + vz*vz;
                double B = 2 * (vx*ox + vy*oy + vz*oz);
                double C = ox*ox + oy*oy + oz*oz - r*r;
                
                double disc = B*B - 4*A*C;
                
                if (disc < 0) {
                    image.setRGB(x, y, 0xFFFFFFFF);
                } else {
                    double q;
                    if (B < 0)
                        q = (-B + Math.sqrt(disc)) / 2;
                    else
                        q = (-B - Math.sqrt(disc)) / 2;
                    
                    double t0 = q / A;
                    double t1 = C / q;
                    if (t0 > t1) {
                        double tmp = t0;
                        t0 = t1;
                        t1 = tmp;
                    }
                    
                    if (t1 < 0)
                        image.setRGB(x, y, 0xFFFFFFFF);
                    else
                        image.setRGB(x, y, 0xFF0000FF);
                }
            }
        }
        
        Graphics g = strategy.getDrawGraphics();
        
        g.setColor(Color.blue);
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

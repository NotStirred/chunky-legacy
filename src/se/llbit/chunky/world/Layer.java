package se.llbit.chunky.world;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class Layer {
	
	byte[] blocks;
	Color[] tonemap;
	private static Color selectionColor = new Color(0xFF, 0x00, 0x00, 0x75);
	
	public Layer(byte[] data) {
		blocks = data;
	}
	
	public Layer(Color[] data) {
		tonemap = data;
	}
	
	public void renderTiles(Graphics g, World w, int x0,
			int z0, int width, int height, int scale) {
		
		for (int x = 0; x < 16; ++x) {
			int yp0 = x0+x*scale;
			if (yp0 >= height)
				break;
			int yp1 = yp0+scale;
			if (yp1 < 0)
				continue;
			
			for (int z = 0; z < 16; ++z) {
				int xp0 = width-z0-z*scale-scale;
				if (xp0 >= width)
					continue;
				int xp1 = xp0+scale;
				if (xp1 < 0)
					break;
				
				int block = (int)blocks[x*16+z] & 0xFF;
				int terrainIndex = Blocks.terrainmap[block];
				if (terrainIndex < 0)
					continue;
				
				g.drawImage(w.tiles[terrainIndex], xp0, yp0, xp1, yp1, 0, 0, 16, 16, null);
			}
		}
	}
	
	public void renderColors(Graphics g, World w, int x0,
			int z0, int width, int height, int scale) {

		for (int x = 0; x < 16; ++x) {
			int yp0 = x0+x*scale;
			if (yp0 >= height)
				break;
			int yp1 = yp0+scale;
			if (yp1 < 0)
				continue;
			
			for (int z = 0; z < 16; ++z) {
				int xp0 = width-z0-z*scale-scale;
				if (xp0 >= width)
					continue;
				int xp1 = xp0+scale;
				if (xp1 < 0)
					break;
				
				int block = (int)blocks[x*16+z] & 0xFF;
				int terrainIndex = Blocks.terrainmap[block];
				if (terrainIndex < 0)
					continue;
				
				if (xp0 < 0)
					xp0 = 0;
				if (yp0 < 0)
					yp0 = 0;
				if (xp1 > width)
					xp1 = width;
				if (yp1 > height)
					yp1 = height;
				g.setColor(w.colors[terrainIndex]);
				g.fillRect(xp0, yp0, xp1-xp0, yp1-yp0);
			}
		}
	}
	
	public void renderPixels(BufferedImage buf, World w, int x0, int z0, int width, int height) {
		for (int x = 0; x < 16; ++x) {
			int yp = x0+x;
			if (yp < 0)
				continue;
			if (yp >= height)
				break;
			
			for (int z = 0; z < 16; ++z) {
				int xp = width-z0-z;
				if (xp < 0)
					break;
				if (xp >= width)
					continue;
				
				int block = (int)blocks[x*16+z] & 0xFF;
				int terrainIndex = Blocks.terrainmap[block];
				if (terrainIndex < 0)
					continue;
				
				buf.setRGB(xp, yp, w.colors[terrainIndex].getRGB());
			}
		}
	}

	public static Layer loadLayer(byte[] blockData, int layer) {
		byte[] data = new byte[16*16];
		for (int x = 0; x < 16; ++x) {
			for (int z = 0; z < 16; ++z) {
				data[x*16+z] = blockData[layer + ( z * 128 + ( x * 128 * 16 ) ) ];
			}
		}
		return new Layer(data);
	}

	public static void renderSelection(Graphics g, int x0,	int z0, int width, int height, int scale) {
		g.setColor(selectionColor);
		g.fillRect(width-z0-scale*16, x0, scale*16, scale*16);
	}

}

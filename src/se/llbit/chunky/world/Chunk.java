package se.llbit.chunky.world;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import se.llbit.chunky.main.Chunky;
import se.llbit.chunky.nbt.AnyTag;
import se.llbit.chunky.nbt.NamedTag;

public class Chunk {
	boolean loaded = false;
	byte[] blocks;

	public Chunk(String path) {
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(path)));
			AnyTag tag = NamedTag.read(in);
			Object blocks = tag.unpack().get("Level").get("Blocks").payload();
			if (blocks instanceof byte[]) {
				this.blocks = (byte[]) blocks;
				loaded = true;
			}
		} catch (FileNotFoundException e) {
			//System.err.println("could not find chunk " + path);
		} catch (IOException e) {
		}
	}

	public void renderTileLayer(Graphics g, World w, int layer, int x0,
			int z0, int width, int height) {
		g.clearRect(Math.max(0, x0), Math.max(0, z0),
				Math.min(width, x0 + 256), Math.min(height, z0 + 256));

		if (!loaded)
			return;

		int y = layer;
		for (int x = 0; x < 16; ++x) {
			int xp0 = x0+x*16;
			if (xp0 >= width)
				break;
			int xp1 = xp0+16;
			if (xp1 < 0)
				continue;
			
			for (int z = 0; z < 16; ++z) {
				int yp0 = z0+z*16;
				if (yp0 >= height)
					break;
				int yp1 = yp0+16;
				if (yp1 < 0)
					continue;
				
				byte block = blocks[y + (z * 128 + (x * 128 * 16))];
				int terrainIndex = Chunky.terrainmap[(int) block & 0xFF];
				if (terrainIndex < 0)
					continue;
				
				g.drawImage(w.tiles[terrainIndex], xp0, yp0, null);
			}
		}
		renderBorderLayer(g, w, layer, x0, z0, width, height);
	}
	
	public void renderBorderLayer(Graphics g, World w, int layer, int x0,
			int z0, int width, int height) {
		if (!loaded)
			return;

		int y = layer;
		for (int x = 0; x < 16; ++x) {
			int xp0 = x0+x*16;
			if (xp0 >= width)
				break;
			int xp1 = xp0+16;
			if (xp1 < 0)
				continue;
			
			for (int z = 0; z < 16; ++z) {
				int yp0 = z0+z*16;
				if (yp0 >= height)
					break;
				int yp1 = yp0+16;
				if (yp1 < 0)
					continue;
				
				byte block = blocks[y + (z * 128 + (x * 128 * 16))];
				int terrainIndex = Chunky.terrainmap[(int) block & 0xFF];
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
				g.setColor(Color.black);
				g.drawRect(xp0, yp0, xp1-xp0, yp1-yp0);
			}
		}
	}
	
	public void renderColorLayer(Graphics g, World w, int layer, int x0,
			int z0, int width, int height) {
		g.clearRect(Math.max(0, x0), Math.max(0, z0),
				Math.min(width, x0 + 256), Math.min(height, z0 + 256));

		if (!loaded)
			return;

		int y = layer;
		for (int x = 0; x < 16; ++x) {
			int xp0 = x0+x*16;
			if (xp0 >= width)
				break;
			int xp1 = xp0+16;
			if (xp1 < 0)
				continue;
			
			for (int z = 0; z < 16; ++z) {
				int yp0 = z0+z*16;
				if (yp0 >= height)
					break;
				int yp1 = yp0+16;
				if (yp1 < 0)
					continue;
				
				byte block = blocks[y + (z * 128 + (x * 128 * 16))];
				int terrainIndex = Chunky.terrainmap[(int) block & 0xFF];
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

	public void renderPixelLayer(BufferedImage buf, World w, int layer, int x0,
			int z0, int width, int height) {

		if (!loaded)
			return;

		int y = layer;
		for (int x = 0; x < 16; ++x) {
			int xp = x0+x;
			if (xp < 0)
				continue;
			if (xp >= width)
				break;
			
			for (int z = 0; z < 16; ++z) {
				int yp = z0+z;
				if (yp < 0)
					continue;
				if (yp >= height)
					break;
				
				byte block = blocks[y + (z * 128 + (x * 128 * 16))];
				int terrainIndex = Chunky.terrainmap[(int) block & 0xFF];
				if (terrainIndex < 0)
					continue;
				
				buf.setRGB(xp, yp, w.colors[terrainIndex].getRGB());
			}
		}
	}

}

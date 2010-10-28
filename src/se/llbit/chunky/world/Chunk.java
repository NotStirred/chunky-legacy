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
import se.llbit.chunky.octree.Octree;
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;

public class Chunk {
	
	Octree octs[] = new Octree[8];
	
	public Chunk(String path) {
		for (int i = 0; i < 8; ++i) {
			octs[i] = new Octree(15);
		}
		loadChunk(path);
	}

	public void renderTileLayer(Graphics g, World w, byte[] blocks, int layer, int x0,
			int z0, int width, int height) {
		g.clearRect(Math.max(0, x0), Math.max(0, z0),
				Math.min(width, x0 + 256), Math.min(height, z0 + 256));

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
		renderBorderLayer(g, w, blocks, layer, x0, z0, width, height);
	}
	
	public void renderBorderLayer(Graphics g, World w, byte[] blocks, int layer, int x0,
			int z0, int width, int height) {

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
	
	public void renderColorLayer(Graphics g, World w, byte[] blocks, int layer, int x0,
			int z0, int width, int height) {
		g.clearRect(Math.max(0, x0), Math.max(0, z0),
				Math.min(width, x0 + 256), Math.min(height, z0 + 256));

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

	public void renderPixelLayer(BufferedImage buf, World w, byte[] blocks, int layer, int x0,
			int z0, int width, int height) {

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

	private void loadChunk(String path) {
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(path)));
			AnyTag tag = NamedTag.read(in);
			Object blockData = tag.unpack().get("Level").get("Blocks").payload();
			if (blockData instanceof byte[]) {
				byte[] blocks = (byte[]) blockData;
				
				appendToOctree(blocks);
			}
		} catch (FileNotFoundException e) {
			// chunk not generated
		} catch (IOException e) {
			// oops, oh well
		}		
	}

	private void appendToOctree(byte[] blocks) {
		int k = 0;
		for (int x = 0; x < 16; ++x) {
			for (int z = 0; z < 16; ++z) {
				for (int y = 0; y < 128; ++y) {
					byte block = blocks[k++];
					int type = (int) block & 0xFF;
					octs[y >>> 5].set(type, x, y%16, z);
				}
			}
		}
	}

}

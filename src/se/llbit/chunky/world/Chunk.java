package se.llbit.chunky.world;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Random;
import java.util.zip.GZIPInputStream;

import se.llbit.chunky.main.Chunky;
import se.llbit.chunky.octree.Octree;
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;

public class Chunk {
	
	private Position pos;
	private Octree octs[] = new Octree[8];
	private boolean loaded = false;
	
	public Chunk(Position pos) {
		for (int i = 0; i < 8; ++i) {
			octs[i] = new Octree(4);
		}
		this.pos = pos;
	}

	public synchronized void renderTileLayer(Graphics g, World w, int layer, int x0,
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
				
				int block = octs[y >>> 4].get(x, y%16, z);
				int terrainIndex = Chunky.terrainmap[block];
				if (terrainIndex < 0)
					continue;
				
				g.drawImage(w.tiles[terrainIndex], xp0, yp0, null);
			}
		}
		renderBorderLayer(g, w, layer, x0, z0, width, height);
	}
	
	public synchronized void renderBorderLayer(Graphics g, World w, int layer, int x0,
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
				
				int block = octs[y >>> 4].get(x, y%16, z);
				int terrainIndex = Chunky.terrainmap[block];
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
	
	public synchronized void renderColorLayer(Graphics g, World w, int layer, int x0,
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
				
				int block = octs[y >>> 4].get(x, y%16, z);
				int terrainIndex = Chunky.terrainmap[block];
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

	public synchronized void renderPixelLayer(BufferedImage buf, World w, int layer, int x0,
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
				
				int block = octs[y >>> 4].get(x, y%16, z);
				int terrainIndex = Chunky.terrainmap[block];
				if (terrainIndex < 0)
					continue;
				
				buf.setRGB(xp, yp, w.colors[terrainIndex].getRGB());
			}
		}
	}

	public synchronized void loadChunk(String worldPath) {
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(worldPath+pos.getPosPathPart())));
			AnyTag tag = NamedTag.read(in);
			Object blockData = tag.unpack().get("Level").get("Blocks").payload();
			if (blockData instanceof byte[]) {
				byte[] blocks = (byte[]) blockData;
				
				appendToOctree(blocks);
			}
			
			loaded = true;
		} catch (FileNotFoundException e) {
			// chunk not generated
		} catch (IOException e) {
			// oops, oh well
		}
	}

	@SuppressWarnings("unused")
	private synchronized void genChunk() {
		byte[] blocks = new byte[16*16*128];
		for (int i = 0; i < 16*16*128; ++i) {
			blocks[i] = 0;
		}
		Random rand = new Random(System.currentTimeMillis());
		for (int i = 0; i < 2000; ++i) {
			blocks[Math.abs(rand.nextInt())%(16*16*128)] = 1;
		}
		for (int i = 0; i < 2000; ++i) {
			blocks[Math.abs(rand.nextInt())%(16*16*128)] = 2;
		}
		
		appendToOctree(blocks);
		
		loaded = true;
	}
		
	private synchronized void appendToOctree(byte[] blocks) {
		int k = 0;
		for (int x = 0; x < 16; ++x) {
			for (int z = 0; z < 16; ++z) {
				for (int y = 0; y < 128; ++y) {
					byte block = blocks[k++];
					int type = (int) block & 0xFF;
					octs[y >>> 4].set(type, x, y%16, z);
				}
			}
		}
	}

}

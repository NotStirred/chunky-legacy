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
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;

public class Chunk {
	
	private Position pos;
	private int loadedLayer = -1;
	private byte[] layerData;
	private byte[] map;
	boolean nullChunk = false;
	
	public Chunk(Position pos) {
		this.pos = pos;
	}
	
	public synchronized void renderMap(BufferedImage buf, World w, int x0, int z0, int width, int height) {
		if (map != null)
			renderPixels(buf, w, map, x0, z0, width, height);
	}

	public synchronized void renderTileLayer(Graphics g, World w, int layer, int x0,
			int z0, int width, int height, int scale) {
		g.clearRect(Math.max(0, x0), Math.max(0, z0),
				Math.min(width, x0 + 256), Math.min(height, z0 + 256));
		
		if (loadedLayer != layer) {
			if (nullChunk)
				drawLoading(g, x0, z0, width, height);
			return;
		}

		for (int x = 0; x < 16; ++x) {
			int xp0 = x0+x*scale;
			if (xp0 >= width)
				break;
			int xp1 = xp0+scale;
			if (xp1 < 0)
				continue;
			
			for (int z = 0; z < 16; ++z) {
				int yp0 = z0+z*scale;
				if (yp0 >= height)
					break;
				int yp1 = yp0+scale;
				if (yp1 < 0)
					continue;
				
				int block = (int)layerData[x*16+z] & 0xFF;
				int terrainIndex = Chunky.terrainmap[block];
				if (terrainIndex < 0)
					continue;
				
				g.drawImage(w.tiles[terrainIndex], xp0, yp0, xp1, yp1, 0, 0, 16, 16, null);
			}
		}
		
		//renderBorderLayer(g, w, layer, x0, z0, width, height);
	}
	
	private void drawLoading(Graphics g, int x0, int z0, int width, int height) {
		g.setColor(Color.orange);
		g.fillRect(x0, z0, 256, 256);
	}

	public synchronized void renderBorderLayer(Graphics g, World w, int layer, int x0,
			int z0, int width, int height) {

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
				
				int block = (int)layerData[x*16+z] & 0xFF;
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
			int z0, int width, int height, int scale) {
		g.clearRect(Math.max(0, x0), Math.max(0, z0),
				Math.min(width, x0 + 256), Math.min(height, z0 + 256));

		if (loadedLayer != layer) {
			if (nullChunk)
				drawLoading(g, x0, z0, width, height);
			return;
		}
		
		for (int x = 0; x < 16; ++x) {
			int xp0 = x0+x*scale;
			if (xp0 >= width)
				break;
			int xp1 = xp0+scale;
			if (xp1 < 0)
				continue;
			
			for (int z = 0; z < 16; ++z) {
				int yp0 = z0+z*scale;
				if (yp0 >= height)
					break;
				int yp1 = yp0+scale;
				if (yp1 < 0)
					continue;
				
				int block = (int)layerData[x*16 + z];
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

		if (loadedLayer == layer) {
			renderPixels(buf, w, layerData, x0, z0, width, height);
		}
	}
	
	private static void renderPixels(BufferedImage buf, World w, byte[] layer, int x0, int z0, int width, int height) {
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
				
				int block = (int)layer[x*16+z] & 0xFF;
				int terrainIndex = Chunky.terrainmap[block];
				if (terrainIndex < 0)
					continue;
				
				buf.setRGB(xp, yp, w.colors[terrainIndex].getRGB());
			}
		}
	}

	public synchronized void loadLayer(int layer, String worldPath) {
		if (nullChunk)
			return;
		
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(worldPath+pos.getPosPathPart())));
			AnyTag tag = NamedTag.read(in);
			Object blockData = tag.unpack().get("Level").get("Blocks").payload();
			if (blockData instanceof byte[]) {
				byte[] blocks = (byte[]) blockData;
				layerData = new byte[16*16];
				for (int x = 0; x < 16; ++x) {
					for (int z = 0; z < 16; ++z) {
						layerData[x*16+z] = blocks[layer + ( z * 128 + ( x * 128 * 16 ) ) ];
					}
				}
				
				if (map == null) {
					Object heightmapData = tag.unpack().get("Level").get("HeightMap").payload();
					if (heightmapData instanceof byte[]) {
						byte[] heightmap = (byte[]) heightmapData;
						map = new byte[16*16];
						for (int x = 0; x < 16; ++x) {
							for (int z = 0; z < 16; ++z) {
								int y = (int)heightmap[z*16+x] & 0xFF;
								y = Math.max(0, y-1);
								map[x*16+z] = blocks[y + ( z * 128 + ( x * 128 * 16 ) ) ];
							}
						}
					}
				}
				loadedLayer = layer;
			} else {
				nullChunk = true;
			}
		} catch (FileNotFoundException e) {
			// chunk not generated
			nullChunk = true;
		} catch (IOException e) {
			// Oops. Oh well.
		}
	}

	public synchronized void flushCache() {
		loadedLayer = -1;
		layerData = null;
	}
	
	public synchronized int getLoadedLayer() {
		return loadedLayer;
	}

}

package se.llbit.chunky.world;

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
	private byte[] surface;
	private byte[] caves;
	boolean nullChunk = false;
	
	public Chunk(Position pos) {
		this.pos = pos;
	}
	
	public synchronized void renderTileCaves(Graphics g, World w, int x0,
			int z0, int width, int height, int scale) {
		
		if (caves != null)
			renderTiles(g, w, caves, x0, z0, width, height, scale);
	}
	
	public synchronized void renderColorCaves(Graphics g, World w, int x0,
			int z0, int width, int height, int scale) {
		
		if (caves != null)
			renderColors(g, w, caves, x0, z0, width, height, scale);
	}
	
	public synchronized void renderPixelCaves(BufferedImage buf, World w, int x0, int z0, int width, int height) {
		if (caves != null)
			renderPixels(buf, w, caves, x0, z0, width, height);
	}
	
	public synchronized void renderTileSurface(Graphics g, World w, int x0,
			int z0, int width, int height, int scale) {
		
		if (surface != null)
			renderTiles(g, w, surface, x0, z0, width, height, scale);
	}
	
	public synchronized void renderColorSurface(Graphics g, World w, int x0,
			int z0, int width, int height, int scale) {
		
		if (surface != null)
			renderColors(g, w, surface, x0, z0, width, height, scale);
	}
	
	public synchronized void renderPixelSurface(BufferedImage buf, World w, int x0, int z0, int width, int height) {
		if (surface != null)
			renderPixels(buf, w, surface, x0, z0, width, height);
	}

	public synchronized void renderTileLayer(Graphics g, World w, int layer, int x0,
			int z0, int width, int height, int scale) {
		
		if (loadedLayer == layer)
			renderTiles(g, w, layerData, x0, z0, width, height, scale);
	}
	
	public synchronized void renderColorLayer(Graphics g, World w, int layer, int x0,
			int z0, int width, int height, int scale) {
		
		if (loadedLayer == layer)
			renderColors(g, w, layerData, x0, z0, width, height, scale);
	}
	
	public synchronized void renderPixelLayer(BufferedImage buf, World w, int layer, int x0,
			int z0, int width, int height) {

		if (loadedLayer == layer)
			renderPixels(buf, w, layerData, x0, z0, width, height);
	}
	
	private static void renderTiles(Graphics g, World w, byte[] layer, int x0,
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
				
				int block = (int)layer[x*16+z] & 0xFF;
				int terrainIndex = Chunky.terrainmap[block];
				if (terrainIndex < 0)
					continue;
				
				g.drawImage(w.tiles[terrainIndex], xp0, yp0, xp1, yp1, 0, 0, 16, 16, null);
			}
		}
	}
	
	private static void renderColors(Graphics g, World w, byte[] layer, int x0,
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
				
				int block = (int)layer[x*16+z] & 0xFF;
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
	
	private static void renderPixels(BufferedImage buf, World w, byte[] layer, int x0, int z0, int width, int height) {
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
				
				if (surface == null) {
					Object heightmapData = tag.unpack().get("Level").get("HeightMap").payload();
					if (heightmapData instanceof byte[]) {
						byte[] heightmap = (byte[]) heightmapData;
						surface = new byte[16*16];
						caves = new byte[16*16];
						for (int x = 0; x < 16; ++x) {
							for (int z = 0; z < 16; ++z) {
								int y = (int)heightmap[z*16+x] & 0xFF;
								y = Math.max(0, y-1);
								surface[x*16+z] = blocks[y + ( z * 128 + ( x * 128 * 16 ) ) ];
								
								caves[x*16+z] = 0;
								
								// find ground level
								for (; y > 1; --y) {
									byte block = blocks[y + ( z * 128 + ( x * 128 * 16 ) ) ];
									if (block != 0x00 /*air*/
											&& block != 0x12 /*leaves*/
											&& block != 0x11 /*log*/)
										break;
								}
								
								// find caves
								for (; y > 1; --y) {
									byte block = blocks[y + ( z * 128 + ( x * 128 * 16 ) ) ];
									if (Blocks.isUnoccupied(block)) {
										y -= 1;
										byte block1 = blocks[y + ( z * 128 + ( x * 128 * 16 ) ) ];
										if (Blocks.isUnoccupied(block1)) {
											caves[x*16+z] = 1;
											break;
										}
									}
								}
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

package se.llbit.chunky.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;

public class Chunk {
	
	private Position pos;
	private int loadedLayer = -1;
	private Layer layerData;
	private Layer surface;
	private Layer caves;
	boolean nullChunk = false;
	
	public Chunk(Position pos) {
		this.pos = pos;
	}
	
	public synchronized void renderTileCaves(Graphics g, World w, int x0,
			int z0, int width, int height, int scale) {
		
		if (caves != null)
			caves.renderTiles(g, w, x0, z0, width, height, scale);
	}
	
	public synchronized void renderColorCaves(Graphics g, World w, int x0,
			int z0, int width, int height, int scale) {
		
		if (caves != null)
			caves.renderColors(g, w, x0, z0, width, height, scale);
	}
	
	public synchronized void renderPixelCaves(BufferedImage buf, World w, int x0, int z0, int width, int height) {
		if (caves != null)
			caves.renderPixels(buf, w, x0, z0, width, height);
	}
	
	public synchronized void renderTileSurface(Graphics g, World w, int x0,
			int z0, int width, int height, int scale) {
		
		if (surface != null)
			surface.renderTiles(g, w, x0, z0, width, height, scale);
	}
	
	public synchronized void renderColorSurface(Graphics g, World w, int x0,
			int z0, int width, int height, int scale) {
		
		if (surface != null)
			surface.renderColors(g, w, x0, z0, width, height, scale);
	}
	
	public synchronized void renderPixelSurface(BufferedImage buf, World w, int x0, int z0, int width, int height) {
		if (surface != null)
			surface.renderPixels(buf, w, x0, z0, width, height);
	}

	public synchronized void renderTileLayer(Graphics g, World w, int layer, int x0,
			int z0, int width, int height, int scale) {
		
		if (loadedLayer == layer)
			layerData.renderTiles(g, w, x0, z0, width, height, scale);
	}
	
	public synchronized void renderColorLayer(Graphics g, World w, int layer, int x0,
			int z0, int width, int height, int scale) {
		
		if (loadedLayer == layer)
			layerData.renderColors(g, w, x0, z0, width, height, scale);
	}
	
	public synchronized void renderPixelLayer(BufferedImage buf, World w, int layer, int x0,
			int z0, int width, int height) {

		if (loadedLayer == layer)
			layerData.renderPixels(buf, w, x0, z0, width, height);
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
				byte[] layerBuff = new byte[16*16];
				for (int x = 0; x < 16; ++x) {
					for (int z = 0; z < 16; ++z) {
						layerBuff[x*16+z] = blocks[layer + ( z * 128 + ( x * 128 * 16 ) ) ];
					}
				}
				layerData = new Layer(layerBuff);
				
				if (surface == null) {
					Object heightmapData = tag.unpack().get("Level").get("HeightMap").payload();
					if (heightmapData instanceof byte[]) {
						byte[] heightmap = (byte[]) heightmapData;
						byte[] surfaceBuff = new byte[16*16];
						byte[] cavesBuff = new byte[16*16];
						for (int x = 0; x < 16; ++x) {
							for (int z = 0; z < 16; ++z) {
								int y = (int)heightmap[z*16+x] & 0xFF;
								y = Math.max(0, y-1);
								surfaceBuff[x*16+z] = blocks[y + ( z * 128 + ( x * 128 * 16 ) ) ];
								
								cavesBuff[x*16+z] = 0;
								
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
											cavesBuff[x*16+z] = 1;
											break;
										}
									}
								}
							}
						}
						surface = new Layer(surfaceBuff);
						caves = new Layer(cavesBuff);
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

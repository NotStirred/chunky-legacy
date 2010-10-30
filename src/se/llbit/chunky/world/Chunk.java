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
	
	public synchronized void renderCaves(Graphics g, BufferedImage buf, World w, int x0,
			int z0, int width, int height, int scale) {
		
		if (caves != null)
			caves.render(g, buf, x0, z0, width, height, scale);
	}
	
	public synchronized void renderSurface(Graphics g, BufferedImage buf, World w, int x0,
			int z0, int width, int height, int scale) {
		
		if (surface != null)
			surface.render(g, buf, x0, z0, width, height, scale);
	}
	
	public synchronized void renderLayer(Graphics g, BufferedImage buf, int layer, int x0,
			int z0, int width, int height, int scale) {
		
		if (loadedLayer == layer)
			layerData.render(g, buf, x0, z0, width, height, scale);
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
				
				layerData = Layer.loadLayer(blocks, layer);
				
				if (surface == null) {
					Object heightmapData = tag.unpack().get("Level").get("HeightMap").payload();
					if (heightmapData instanceof byte[]) {
						byte[] heightmap = (byte[]) heightmapData;
						surface = Layer.loadSurface(blocks, heightmap);
						caves = Layer.loadCaves(blocks, heightmap);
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

	public void flushAll() {
		flushCache();
		surface = null;
		caves = null;
		nullChunk = true;
	}

}

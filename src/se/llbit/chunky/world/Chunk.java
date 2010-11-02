package se.llbit.chunky.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import javax.swing.JOptionPane;

import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;

public class Chunk {

	public interface Renderer {
		public void render(Chunk chunk, Graphics g, BufferedImage buf, int layer, int x0,
				int z0, int width, int height, int scale);
	}
	
	public static Renderer caveRenderer = new Renderer() {
		public void render(Chunk chunk, Graphics g, BufferedImage buf, int layer, int x0,
				int z0, int width, int height, int scale) {
			chunk.renderCaves(g, buf, x0, z0, width, height, scale);
		}
	};
	
	public static Renderer surfaceRenderer = new Renderer() {
		public void render(Chunk chunk, Graphics g, BufferedImage buf, int layer, int x0,
				int z0, int width, int height, int scale) {
			chunk.renderSurface(g, buf, x0, z0, width, height, scale);
		}
	};
	
	public static Renderer layerRenderer = new Renderer() {
		public void render(Chunk chunk, Graphics g, BufferedImage buf, int layer, int x0,
				int z0, int width, int height, int scale) {
			chunk.renderLayer(g, buf, layer, x0, z0, width, height, scale);
		}
	};
	
	private Position pos;
	private int loadedLayer = -1;
	private Layer layerData;
	private Layer surface;
	private Layer caves;
	boolean nullChunk = false;
	
	public Chunk(Position pos) {
		this.pos = pos;
	}
	
	public synchronized void renderCaves(Graphics g, BufferedImage buf, int x0,
			int z0, int width, int height, int scale) {
		
		if (caves != null)
			caves.render(g, buf, x0, z0, width, height, scale);
	}
	
	public synchronized void renderSurface(Graphics g, BufferedImage buf, int x0,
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
			Object dataObj = tag.unpack().get("Level").get("Data").payload();
			if (blockData instanceof byte[] && dataObj instanceof byte[]) {
				byte[] blocks = (byte[]) blockData;
				byte[] data = (byte[]) dataObj;
				
				layerData = Layer.loadLayer(blocks, layer);
				
				if (surface == null) {
					Object heightmapData = tag.unpack().get("Level").get("HeightMap").payload();
					if (heightmapData instanceof byte[]) {
						byte[] heightmap = (byte[]) heightmapData;
						surface = Layer.loadSurface(blocks, data, heightmap);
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

	public void getBlockInfo(int x, int z, int layer, String worldPath) {
		if (nullChunk)
			JOptionPane.showMessageDialog(null, "Chunk not generated.");
			
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(worldPath+pos.getPosPathPart())));
			AnyTag tag = NamedTag.read(in);
			Object blockObj = tag.unpack().get("Level").get("Blocks").payload();
			Object dataObj = tag.unpack().get("Level").get("Data").payload();
			if (blockObj instanceof byte[]) {
				byte[] blocks = (byte[]) blockObj;
				byte[] data = (byte[]) dataObj;
				int offs = layer + ( z * 128 + ( x * 128 * 16 ) );
				byte block = blocks[offs];
				byte datum = data[offs/2];
				if (offs%2 == 1)
					datum >>>= 4;
				else
					datum &= 0xF;
				String message = "block id: "+block+" ("+Blocks.blocknames[block]+"), data: "+datum;
				JOptionPane.showMessageDialog(null, message);
			} else {
				nullChunk = true;
				JOptionPane.showMessageDialog(null, "Chunk not generated.");
			}
		} catch (FileNotFoundException e) {
			// chunk not generated
			nullChunk = true;
		} catch (IOException e) {
			// Oops. Oh well.
		}
		
	}

}

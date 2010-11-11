/**
 * Copyright (c) 2010 Jesper Öqvist <jesper@llbit.se>
 *
 * This file is part of Chunky.
 *
 * Chunky is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Chunky is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with Chunky.  If not, see <http://www.gnu.org/licenses/>.
 */
package se.llbit.chunky.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import javax.swing.JOptionPane;

import se.llbit.chunky.quadtree.Quadtree;
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;

public class Chunk {

	public interface Renderer {
		public void render(Chunk chunk, Graphics g, BufferedImage buf, int x0,
				int z0, int width, int height, int scale);
	}
	
	public static Renderer caveRenderer = new Renderer() {
		public void render(Chunk chunk, Graphics g, BufferedImage buf, int x0,
				int z0, int width, int height, int scale) {
			chunk.renderCaves(g, buf, x0, z0, width, height, scale);
		}
	};
	
	public static Renderer surfaceRenderer = new Renderer() {
		public void render(Chunk chunk, Graphics g, BufferedImage buf, int x0,
				int z0, int width, int height, int scale) {
			chunk.renderSurface(g, buf, x0, z0, width, height, scale);
		}
	};
	
	public static Renderer layerRenderer = new Renderer() {
		public void render(Chunk chunk, Graphics g, BufferedImage buf, int x0,
				int z0, int width, int height, int scale) {
			chunk.renderLayer(g, buf, x0, z0, width, height, scale);
		}
	};
	
	private Position pos;
	private int loadedLayer = -1;
	private Layer layer = new Layer();
	private Layer surface = new Layer();
	private Layer caves = new Layer();
	private boolean loadedStatic = false;
	
	public Chunk(Position pos) {
		this.pos = pos;
	}
	
	public synchronized void renderCaves(Graphics g, BufferedImage buf, int x0,
			int z0, int width, int height, int scale) {
		
		caves.render(g, buf, x0, z0, width, height, scale);
	}
	
	public synchronized void renderSurface(Graphics g, BufferedImage buf, int x0,
			int z0, int width, int height, int scale) {
		
		surface.render(g, buf, x0, z0, width, height, scale);
	}
	
	public synchronized void renderLayer(Graphics g, BufferedImage buf, int x0,
			int z0, int width, int height, int scale) {
		
		layer.render(g, buf, x0, z0, width, height, scale);
	}
	
	public void loadLayer(int y, String worldPath, Quadtree quadtree) {
		synchronized (this) {
		if (layer == Layer.nullChunk)
			return;
		}
		
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(worldPath+getChunkPath())));
			AnyTag tag = NamedTag.read(in);
			in.close();
			Object blockData = tag.unpack().get("Level").get("Blocks").payload();
			Object dataObj = tag.unpack().get("Level").get("Data").payload();
			if (blockData instanceof byte[] && dataObj instanceof byte[]) {
				byte[] blocks = (byte[]) blockData;
				byte[] data = (byte[]) dataObj;
				
				Layer loadLayer = Layer.loadLayer(blocks, y); 
				synchronized (this) {
					layer = loadLayer;
				}
				
				boolean ls;
				synchronized (this) {
					ls = loadedStatic;
				}
				if (!ls) {
					Object heightmapData = tag.unpack().get("Level").get("HeightMap").payload();
					if (heightmapData instanceof byte[]) {
						byte[] heightmap = (byte[]) heightmapData;
						loadLayer = Layer.loadSurface(blocks, data, heightmap);
						synchronized (this) {
							surface = loadLayer;
						}
						loadLayer = Layer.loadCaves(blocks, heightmap);
						synchronized (this) {
							caves = loadLayer;
						}
						Layer.loadHeightmap(quadtree, pos, blocks, heightmap);
					}
					synchronized (this) {
						loadedStatic = true;
					}
				}
				synchronized (this) {
					loadedLayer = y;
				}
			} else {
				synchronized (this) {
					layer = Layer.nullChunk;
					surface = Layer.nullChunk;
					caves = Layer.nullChunk;
				}
			}
		} catch (FileNotFoundException e) {
			// chunk not generated
			synchronized (this) {
				layer = Layer.nullChunk;
				surface = Layer.nullChunk;
				caves = Layer.nullChunk;
			}
		} catch (IOException e) {
			// Oops. Oh well.
			synchronized (this) {
				layer = Layer.nullChunk;
				surface = Layer.nullChunk;
				caves = Layer.nullChunk;
			}
		}
	}

	private synchronized String getChunkPath() {
		return pos.getPosPathPart();
	}

	public synchronized int getLoadedLayer() {
		return loadedLayer;
	}

	public void flushAll() {
		loadedLayer = -1;
		layer = new Layer();
		surface = new Layer();
		caves = new Layer();
	}

	public void getBlockInfo(int x, int z, int y, String worldPath) {
		if (layer == Layer.nullChunk)
			JOptionPane.showMessageDialog(null, "Chunk not generated.");
			
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(worldPath+getChunkPath())));
			AnyTag tag = NamedTag.read(in);
			in.close();
			Object blockObj = tag.unpack().get("Level").get("Blocks").payload();
			Object dataObj = tag.unpack().get("Level").get("Data").payload();
			if (blockObj instanceof byte[]) {
				byte[] blocks = (byte[]) blockObj;
				byte[] data = (byte[]) dataObj;
				int offs = y + ( z * 128 + ( x * 128 * 16 ) );
				byte block = blocks[offs];
				byte datum = data[offs/2];
				if (offs%2 == 1)
					datum >>>= 4;
				else
					datum &= 0xF;
				String message = "block id: "+block+" ("+Blocks.blocknames[block]+"), data: "+datum;
				JOptionPane.showMessageDialog(null, message);
			} else {
				synchronized (this) {
					layer = Layer.nullChunk;
					surface = Layer.nullChunk;
					caves = Layer.nullChunk;
				}
				JOptionPane.showMessageDialog(null, "Chunk not generated.");
			}
		} catch (FileNotFoundException e) {
			// chunk not generated
			synchronized (this) {
				layer = Layer.nullChunk;
				surface = Layer.nullChunk;
				caves = Layer.nullChunk;
			}
		} catch (IOException e) {
			// Oops. Oh well.
			synchronized (this) {
				layer = Layer.nullChunk;
				surface = Layer.nullChunk;
				caves = Layer.nullChunk;
			}
		}
		
	}

	public synchronized void delete(String worldPath) {
		if (new File(worldPath + getChunkPath()).delete())
			flushAll();
	}

}

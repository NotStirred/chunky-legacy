/* Copyright (c) 2010-2012 Jesper Öqvist <jesper@llbit.se>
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

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.zip.GZIPInputStream;

import javax.swing.JOptionPane;

import se.llbit.chunky.main.RenderBuffer;
import se.llbit.chunky.quadtree.Quadtree;
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;

/**
 * This class represents a loaded or not-yet-loaded chunk in the world.
 * 
 * If the chunk is not yet loaded the loadedLayer field is equal to -1.
 * 
 * @author Jesper
 *
 */
public class Chunk {
	
	public static final int X_MAX = 16;
	public static final int Y_MAX = 256;
	public static final int Z_MAX = 16;

	public interface Renderer {
		public void render(Chunk chunk, RenderBuffer rbuff, int cx, int cz);
	}
	
	public static Renderer caveRenderer = new Renderer() {
		public void render(Chunk chunk, RenderBuffer rbuff, int cx, int cz) {
			chunk.renderCaves(rbuff, cx, cz);
		}
	};
	
	public static Renderer surfaceRenderer = new Renderer() {
		public void render(Chunk chunk, RenderBuffer rbuff, int cx, int cz) {
			chunk.renderSurface(rbuff, cx, cz);
		}
	};
	
	public static Renderer layerRenderer = new Renderer() {
		public void render(Chunk chunk, RenderBuffer rbuff, int cx, int cz) {
			chunk.renderLayer(rbuff, cx, cz);
		}
	};
	
	private ChunkPosition pos;
	private int loadedLayer = -1;
	protected Layer layer = new Layer();
	protected Layer surface = new Layer();
	protected Layer caves = new Layer();
	private boolean loadedStatic = false;

	private byte[] chunkData = null;// chunk buffer
	
	public Chunk(ChunkPosition pos) {
		this.pos = pos;
	}
	
	protected void renderLayer(RenderBuffer rbuff, int cx, int cz) {
		layer.render(rbuff, cx, cz);
	}

	protected void renderSurface(RenderBuffer rbuff, int cx, int cz) {
		surface.render(rbuff, cx, cz);
	}

	protected void renderCaves(RenderBuffer rbuff, int cx, int cz) {
		caves.render(rbuff, cx, cz);
	}

	public synchronized void readLayer(File dataDirectory) {
		try {
			File file = getChunkFile(dataDirectory);
			DataInputStream in = new DataInputStream(new FileInputStream(file));
			chunkData = new byte[(int)file.length()];
			in.readFully(chunkData);
			in.close();
		} catch (FileNotFoundException e) {
			layer = Layer.corruptLayer;
			surface = Layer.corruptLayer;
			caves = Layer.corruptLayer;
		} catch (IOException e) {
			layer = Layer.corruptLayer;
			surface = Layer.corruptLayer;
			caves = Layer.corruptLayer;
		} finally {
			
		}
	}
	
	public synchronized int getLoadedLayer() {
		return loadedLayer;
	}
	
	public void flushLayer() {
		if (layer != Layer.corruptLayer) {
			loadedLayer = -1;
			layer = new Layer();
		}
	}

	public void flushAll() {
		loadedLayer = -1;
		layer = new Layer();
		surface = new Layer();
		caves = new Layer();
	}

	public void getBlockInfo(int x, int z, int y, File dataDirectory) {
		if (layer == Layer.corruptLayer)
			JOptionPane.showMessageDialog(null, "Chunk not loaded.");
			
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(getChunkFile(dataDirectory))));
			AnyTag tag = NamedTag.read(in);
			in.close();
			Object blockObj = tag.unpack().get("Level").get("Blocks").payload();
			Object dataObj = tag.unpack().get("Level").get("Data").payload();
			if (blockObj instanceof byte[]) {
				byte[] blocks = (byte[]) blockObj;
				byte[] data = (byte[]) dataObj;
				int offs = y + ( z * Y_MAX + ( x * Y_MAX * Z_MAX ) );
				byte block = blocks[offs];
				byte datum = data[offs/2];
				if (offs%2 == 1)
					datum >>>= 4;
				else
					datum &= 0xF;
				String message = "block id: "+block+" ("+Block.idtbl[block]+"), data: "+datum;
				JOptionPane.showMessageDialog(null, message);
			} else {
				synchronized (this) {
					layer = Layer.corruptLayer;
					surface = Layer.corruptLayer;
					caves = Layer.corruptLayer;
				}
				JOptionPane.showMessageDialog(null, "Chunk not generated.");
			}
		} catch (FileNotFoundException e) {
			// chunk not generated
			synchronized (this) {
				layer = Layer.corruptLayer;
				surface = Layer.corruptLayer;
				caves = Layer.corruptLayer;
			}
		} catch (IOException e) {
			// Oops. Oh well.
			synchronized (this) {
				layer = Layer.corruptLayer;
				surface = Layer.corruptLayer;
				caves = Layer.corruptLayer;
			}
		}
		
	}

	public synchronized void delete(File dataDirectory) {
		if (getChunkFile(dataDirectory).delete())
			flushAll();
	}

	public ChunkPosition getPosition() {
		return pos;
	}

	public void renderHighlight(RenderBuffer rbuff, int cx, int cz,
			Block hlBlock, Color highlight) {
		layer.renderHighlight(rbuff, cx, cz, hlBlock, highlight);
	}

	public synchronized void parse(int dim, int y, Quadtree quadtree) {
		boolean ls;
		if (chunkData == null)
			return;
		if (layer == Layer.corruptLayer)
			return;
		ls = loadedStatic;
		loadedStatic = true;
		
		try {
			Set<String> request = new HashSet<String>();
			request.add(".Level.Blocks");
			if (!ls) request.add(".Level.HeightMap");
			DataInputStream in = new DataInputStream(new GZIPInputStream(new ByteArrayInputStream(chunkData)));
			Map<String, AnyTag> result = NamedTag.quickParse(in, request);
			in.close();
			
			AnyTag levelBlocks = result.get(".Level.Blocks"); 
			if (levelBlocks.isByteArray(X_MAX*Y_MAX*Z_MAX)) {
				
				byte[] blocks = levelBlocks.byteArray();
				
				layer = Layer.loadLayer(blocks, y); 
				loadedLayer = y;

				AnyTag levelHeightMap = result.get(".Level.HeightMap");
				if (levelHeightMap != null && levelHeightMap.isByteArray(16*16)) {
					
						byte[] heightmap = levelHeightMap.byteArray();
						surface = Layer.loadSurface(dim, blocks);
						caves = Layer.loadCaves(blocks, heightmap);
						Layer.loadHeightmap(quadtree, pos, blocks, heightmap);
				}
				
			} else {
				layer = Layer.corruptLayer;
				surface = Layer.corruptLayer;
				caves = Layer.corruptLayer;
			}
		} catch (FileNotFoundException e) {
			// chunk not generated
			layer = Layer.corruptLayer;
			surface = Layer.corruptLayer;
			caves = Layer.corruptLayer;
		} catch (IOException e) {
			// Oops. Oh well.
			layer = Layer.corruptLayer;
			surface = Layer.corruptLayer;
			caves = Layer.corruptLayer;
		}
	}

	private File getChunkFile(File dataDirectory) {
		return new File(dataDirectory, pos.getPosPathPart());
	}

	public synchronized void flushBuffer() {
		chunkData = null;
	}

	public synchronized boolean isBuffered() {
		return chunkData != null;
	}
}

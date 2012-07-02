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
import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.ref.SoftReference;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import se.llbit.chunky.main.RenderBuffer;
import se.llbit.chunky.world.storage.RegionFileCache;
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.ListTag;
import se.llbit.nbt.NamedTag;
import se.llbit.nbt.SpecificTag;

/**
 * This class represents a loaded or not-yet-loaded chunk in the world.
 * 
 * If the chunk is not yet loaded the loadedLayer field is equal to -1.
 * 
 * @author Jesper Öqvist (jesper@llbit.se)
 */
public class Chunk {
	
	private static final String LEVEL_HEIGHT_MAP = ".Level.HeightMap";
	private static final String LEVEL_SECTIONS = ".Level.Sections";
	private static final String LEVEL_BIOMES = ".Level.Biomes";
	public static final int X_MAX = 16;
	public static final int Y_MAX = 256;
	public static final int Z_MAX = 16;
	private static final int SECTION_Y_MAX = 16;
	private static final int SECTION_BYTES = X_MAX*SECTION_Y_MAX*Z_MAX;
	private static final int SECTION_HALF_BYTES = SECTION_BYTES / 2;
	
	private final ChunkPosition position;
    private int loadedLayer = -1;
    protected Layer layer = Layer.unknownLayer;
    protected Layer surface = Layer.unknownLayer;
    protected Layer caves = Layer.unknownLayer;
    
    private final World world;
    
    private SoftReference<Map<String, AnyTag>> chunkData =
    		new SoftReference<Map<String,AnyTag>>(null);
    
    private int neighbors = -1;
    private static final int[] opposite = { 2, 3, 0, 1 };
    private static final int[] x0 = { 0, 1, 15, 1 };
    private static final int[] x1 = { 0, 14, 15, 14 };
    private static final int[] z0 = { 1, 15, 1, 0 };
    private static final int[] z1 = { 14, 15, 14, 0 };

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
	
	public Chunk(ChunkPosition pos, World world) {
		this.world = world;
		this.position = pos;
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
	
	public synchronized int getLoadedLayer() {
		return loadedLayer;
	}
	
	private DataInputStream getDataInputStream() {
		return RegionFileCache.getChunkDataInputStream(world.getDataDirectory(),
				position.x, position.z);
	}

	public synchronized void delete() {
	    RegionFileCache.deleteChunk(world.getDataDirectory(), position.x, position.z);
	}

	public ChunkPosition getPosition() {
		return position;
	}

	public void renderHighlight(RenderBuffer rbuff, int cx, int cz,
			Block hlBlock, Color highlightColor) {
		layer.renderHighlight(rbuff, cx, cz, hlBlock, highlightColor);
	}

	/**
	 * Parse the chunk from the region file and render the current
	 * layer, surface and cave maps.
	 */
	public synchronized void parse() {
		
        int requestedLayer = world.currentLayer();
        Heightmap heightmap = world.heightmap();
	    
	    loadedLayer = requestedLayer;
		if (layer == Layer.corruptLayer)
			return;
		
		try {
			Set<String> request = new HashSet<String>();
			request.add(LEVEL_SECTIONS);
			request.add(LEVEL_BIOMES);
			if (surface == Layer.unknownLayer)
				request.add(LEVEL_HEIGHT_MAP);

			Map<String, AnyTag> result = chunkData.get();
			
			if (result == null) {
			
    			DataInputStream in = getDataInputStream();
    			if (in == null) {
                    layer = Layer.corruptLayer;
                    return;
                }
    			
    			result = NamedTag.quickParse(in, request);
    			chunkData = new SoftReference<Map<String,AnyTag>>(result);
    			in.close();
			}
			
			AnyTag sections = result.get(LEVEL_SECTIONS); 
			if (sections.isList()) {
				byte[] chunkData = new byte[X_MAX * Y_MAX * Z_MAX];
				byte[] blockData = new byte[X_MAX * Y_MAX * Z_MAX];
				
				for (SpecificTag section : ((ListTag) sections).getItemList()) {
					AnyTag yTag = section.get("Y");
					AnyTag blocks = section.get("Blocks");
					AnyTag data = section.get("Data");
					int yOffset = yTag.byteValue() & 0xFF;
					if (blocks.isByteArray(SECTION_BYTES) && data.isByteArray(SECTION_HALF_BYTES)) {
						System.arraycopy(blocks.byteArray(), 0, chunkData, SECTION_BYTES*yOffset, SECTION_BYTES);
						System.arraycopy(data.byteArray(), 0, blockData, SECTION_HALF_BYTES*yOffset, SECTION_HALF_BYTES);
					}
				}
				
				AnyTag heightmapTag = result.get(LEVEL_HEIGHT_MAP);
				AnyTag biomesTag = result.get(LEVEL_BIOMES);
				if (surface == Layer.unknownLayer
				        && heightmapTag.isIntArray(X_MAX*Z_MAX)
						&& biomesTag.isByteArray(X_MAX*Z_MAX)) {
					
				    int[] chunkHeightmap = heightmapTag.intArray();
					byte[] chunkBiomes = biomesTag.byteArray();
					caves = Layer.loadCaves(chunkData, chunkHeightmap);
					Layer.updateHeightmap(heightmap, position, chunkData, chunkHeightmap);
					surface = Layer.loadSurface(world.currentDimension(), position,
							chunkData, chunkBiomes, blockData);
					layer = Layer.loadLayer(chunkData, requestedLayer);
					renderTopography();
				} else if (surface == Layer.unknownLayer) {
				    layer = Layer.emptyLayer;
				    caves = Layer.emptyLayer;
				    surface = Layer.emptyLayer;
				} else {
				    layer = Layer.loadLayer(chunkData, requestedLayer);
				}

			} else {
				layer = Layer.corruptLayer;
				surface = Layer.corruptLayer;
				caves = Layer.corruptLayer;
			}
		} catch (IOException e) {
			// Chunk failed to load
			layer = Layer.corruptLayer;
			surface = Layer.corruptLayer;
			caves = Layer.corruptLayer;
		}
		
		world.chunkUpdated(this);
	}
	
	public boolean isEmpty() {
	    return false;
	}

	public void renderTopography() {
		surface.renderTopography(position, world.heightmap(), 1, 14, 1, 14);
		
		doNeighbor(0);
		doNeighbor(1);
		doNeighbor(2);
		doNeighbor(3);
		/*if (!isNeighborFinished(4) && hasNeighbor(0) && hasNeighbor(1)) {
			neighborFinished(4);
			surface.renderTopography(position, world.heightmap(),
					0, 0, 15, 15);
			world.chunkUpdated(this);
		}
		if (!isNeighborFinished(5) && hasNeighbor(2) && hasNeighbor(1)) {
			neighborFinished(5);
			surface.renderTopography(position, world.heightmap(),
					15, 15, 15, 15);
			world.chunkUpdated(this);
		}
		if (!isNeighborFinished(6) && hasNeighbor(0) && hasNeighbor(3)) {
			neighborFinished(6);
			surface.renderTopography(position, world.heightmap(),
					0, 0, 0, 0);
			world.chunkUpdated(this);
		}
		if (!isNeighborFinished(7) && hasNeighbor(0) && hasNeighbor(3)) {
			neighborFinished(7);
			surface.renderTopography(position, world.heightmap(),
					15, 15, 0, 0);
			world.chunkUpdated(this);
		}*/
	}
	
	private synchronized void doNeighbor(int i) {
		if (!isNeighborFinished(i) && hasNeighbor(i)) {
			neighborFinished(i);
			surface.renderTopography(position, world.heightmap(),
					x0[i], x1[i], z0[i], z1[i]);
			Chunk neighbor = getNeighbor(i);
			neighbor.doNeighbor(opposite[i]);
			world.chunkUpdated(this);
		}
	}

	private synchronized void neighborFinished(int i) {
		neighbors = neighbors & (~(1<<i));
	}

	private synchronized Chunk getNeighbor(int i) {
		switch (i) {
		case 0:
			return world.getChunk(ChunkPosition.get(position.x-1, position.z));
		case 1:
			return world.getChunk(ChunkPosition.get(position.x, position.z+1));
		case 2:
			return world.getChunk(ChunkPosition.get(position.x+1, position.z));
		case 3:
			return world.getChunk(ChunkPosition.get(position.x, position.z-1));
		default:
			return EmptyChunk.instance;
		}
	}
	
	private synchronized boolean isNeighborFinished(int i) {
		return (neighbors & (1<<i)) == 0;
	}

	private synchronized boolean hasNeighbor(int i) {
		Chunk neighbor = getNeighbor(i);
		return (!neighbor.isEmpty()) && neighbor.isParsed();
	}

	public synchronized int avgColor() {
		return surface.getAvgColor();
	}

    public synchronized void getBlockData(
    		byte[] blocks, byte[] data, byte[] biomes) {
        
        for (int i = 0; i < X_MAX * Y_MAX * Z_MAX; ++i)
            blocks[i] = 0;
        
        for (int i = 0; i < X_MAX * Z_MAX; ++i)
            biomes[i] = 0;
        
        for (int i = 0; i < (X_MAX * Y_MAX * Z_MAX) / 2; ++i)
            data[i] = 0;
        
        try {
            Set<String> request = new HashSet<String>();
            request.add(LEVEL_SECTIONS);
            request.add(LEVEL_BIOMES);
            if (surface == Layer.unknownLayer)
                request.add(LEVEL_HEIGHT_MAP);
            
            Map<String, AnyTag> result = this.chunkData.get();
            
            if (result == null) {
            
                DataInputStream in = getDataInputStream();
                if (in == null) {
                    layer = Layer.corruptLayer;
                    return;
                }
                
                result = NamedTag.quickParse(in, request);
                this.chunkData = new SoftReference<Map<String,AnyTag>>(result);
                in.close();
            }
            
            AnyTag sections = result.get(LEVEL_SECTIONS); 
            AnyTag biomesTag = result.get(LEVEL_BIOMES);
            if (sections.isList() && biomesTag.isByteArray(X_MAX*Z_MAX)) {
            	
            	byte[] chunkBiomes = biomesTag.byteArray();
            	System.arraycopy(chunkBiomes, 0, biomes, 0, chunkBiomes.length);
                
                for (SpecificTag section : ((ListTag) sections).getItemList()) {
                    AnyTag yTag = section.get("Y");
                    AnyTag blocksTag = section.get("Blocks");
                    AnyTag dataTag = section.get("Data");
                    int yOffset = yTag.byteValue() & 0xFF;
                    if (blocksTag.isByteArray(SECTION_BYTES) && dataTag.isByteArray(SECTION_HALF_BYTES)) {
                        System.arraycopy(blocksTag.byteArray(), 0, blocks, SECTION_BYTES*yOffset, SECTION_BYTES);
                        System.arraycopy(dataTag.byteArray(), 0, data, SECTION_HALF_BYTES*yOffset, SECTION_HALF_BYTES);
                    }
                }
            }
        } catch (IOException e) {
            // TODO
        }
    }

	public void writePngLine(int scanline, OutputStream out) throws IOException {
		surface.writePngLine(scanline, out);
	}
	

    public static final int chunkIndex(int x, int y, int z) {
        return x + Chunk.X_MAX * ( z + Chunk.Z_MAX * y ); 
    }

    public static final int chunkXZIndex(int x, int z) {
        return x + Chunk.X_MAX * z;
    }
    
    @Override
    public String toString() {
    	return "Chunk " + position.toString();
    }
    
    public synchronized boolean isParsed() {
		return loadedLayer != -1;
	}

	public synchronized boolean isLayerParsed() {
		return loadedLayer == world.currentLayer();
	}
}

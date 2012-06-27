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

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import se.llbit.chunky.main.ProgressPanel;
import se.llbit.chunky.world.listeners.ChunkDeletionListener;
import se.llbit.chunky.world.listeners.ChunkUpdateListener;
import se.llbit.chunky.world.storage.RegionFile;
import se.llbit.chunky.world.storage.RegionFileCache;
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;
import se.llbit.png.IDAT;
import se.llbit.png.IDAT.IDATOutputStream;
import se.llbit.png.IEND;
import se.llbit.png.IHDR;
import se.llbit.png.PngFileWriter;
import se.llbit.util.IntMap;
import se.llbit.util.Pair;

/**
 * The World class contains information about the currently viewed world.
 * It has a map of all chunks in the world and is responsible for parsing
 * chunks when needed. All rendering is done through the WorldRenderer class.
 * 
 * @author Jesper Öqvist (jesper@llbit.se)
 */
public class World {

    public static final int[] OTHER_DIMENSIONS = new int[] {-1, 1};
    public static final int SEA_LEVEL = 63;
	private static final int DEFAULT_LAYER = SEA_LEVEL;
	private static final int PIXELS_PER_IDAT_CHUNK = 10000;
	
	private IntMap<Region> regionMap = new IntMap<Region>();
	private IntMap<Chunk> chunkMap = new IntMap<Chunk>();
	private Queue<Chunk> parseQueue = new LinkedList<Chunk>();
    private Queue<Chunk> topoQueue = new LinkedList<Chunk>();
    
	private int currentLayer = DEFAULT_LAYER;
	private File worldDirectory = null;
	private boolean havePlayerPos = false;
	private boolean haveSpawnPos = false;
	private double playerX;
	private double playerY;
	private double playerZ;
	private double playerYaw;
	private double playerPitch;
	private int playerDimension = 0;
	private int dimension;
	private WorldScanner worldScanner;
	private ChunkParser chunkParser;
	private TopoRenderer topoRenderer;
	private static Chunk nullChunk = NullChunk.instance;
	
	private Heightmap heightmap = new Heightmap();
	
	private ChunkView view = new ChunkView();
	private boolean mapUpdated = false;
	private String levelName = "unknown";
	
	private Collection<ChunkDeletionListener> chunkDeletionListeners = new LinkedList<ChunkDeletionListener>();
	private Collection<ChunkUpdateListener> chunkUpdateListeners = new LinkedList<ChunkUpdateListener>();
    private int spawnX;
    private int spawnY;
    private int spawnZ;
	private boolean chunksDiscovered = false;
	
	public World(File worldDir) {
		this.worldDirectory = worldDir;
		loadAdditionalData();
	}
	
	protected World() {
	}
	
	public synchronized void addChunkDeletionListener(ChunkDeletionListener listener) {
	    chunkDeletionListeners.add(listener);
	}
	
    public synchronized void removeChunkDeletionListener(ChunkDeletionListener listener) {
        chunkDeletionListeners.remove(listener);
    }

    public synchronized void addChunkUpdateListener(ChunkUpdateListener listener) {
        chunkUpdateListeners.add(listener);
    }
    
    public synchronized void removeChunkUpdateListener(ChunkUpdateListener listener) {
        chunkUpdateListeners.remove(listener);
    }

    private void fireChunkDeleted(ChunkPosition chunk) {
        for (ChunkDeletionListener listener : chunkDeletionListeners)
            listener.chunkDeleted(chunk);
    }
    
    /**
     * Notify the chunk update listeners that a chunk has been updated.
     * @param chunk the updated chunk
     */
    private void fireChunkUpdated(ChunkPosition chunk) {
        Collection<ChunkPosition> chunkList = new LinkedList<ChunkPosition>();
        chunkList.add(chunk);
        for (ChunkUpdateListener listener : chunkUpdateListeners)
            listener.chunksUpdated(chunkList);
    }
    
	public synchronized void loadWorld(int dimension) {
		dispose();
		
		this.dimension = dimension;
		
		worldScanner = new WorldScanner(this);
		worldScanner.start();
		
		currentLayer = DEFAULT_LAYER;
	}

	/**
	 * Parse player location and level name.
	 */
	private void loadAdditionalData() {
		havePlayerPos = false;
		haveSpawnPos = false;
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
				new FileInputStream(new File(worldDirectory, "level.dat")))); //$NON-NLS-1$
			Set<String> request = new HashSet<String>();
			request.add(".Data.Player.Dimension");
			request.add(".Data.Player.Pos.0");
			request.add(".Data.Player.Pos.1");
			request.add(".Data.Player.Pos.2");
			request.add(".Data.Player.Rotation.0");
			request.add(".Data.Player.Rotation.1");
			request.add(".Data.Player.SpawnX");
            request.add(".Data.Player.SpawnY");
            request.add(".Data.Player.SpawnZ");
			request.add(".Data.LevelName");
			Map<String, AnyTag> result = NamedTag.quickParse(in, request);
			
			AnyTag dim = result.get(".Data.Player.Dimension"); 
			playerDimension = dim.intValue();
			
			AnyTag posX = result.get(".Data.Player.Pos.0");
			AnyTag posY = result.get(".Data.Player.Pos.1");
			AnyTag posZ = result.get(".Data.Player.Pos.2");
			AnyTag yaw = result.get(".Data.Player.Rotation.0");
			AnyTag pitch = result.get(".Data.Player.Rotation.1");
			AnyTag spawnX = result.get(".Data.Player.SpawnX");
            AnyTag spawnY = result.get(".Data.Player.SpawnY");
            AnyTag spawnZ = result.get(".Data.Player.SpawnZ");
			
			playerX = posX.doubleValue();
			playerY = posY.doubleValue();
			playerZ = posZ.doubleValue();
			playerYaw = yaw.floatValue();
			playerPitch = pitch.floatValue();
			this.spawnX = spawnX.intValue();
            this.spawnY = spawnY.intValue();
            this.spawnZ = spawnZ.intValue();
			havePlayerPos = ! (posX.isError() || posY.isError() || posZ.isError());
			haveSpawnPos = ! (spawnX.isError() || spawnY.isError() || spawnZ.isError());
			if (havePlayerPos())
			    currentLayer = playerLocY();
			
			AnyTag levelNameTag = result.get(".Data.LevelName");
			if (!levelNameTag.isError())
			    levelName = levelNameTag.stringValue();
			
		} catch (FileNotFoundException e) {
			// chunk not generated
		} catch (IOException e) {
			// Oops. Oh well.
		}
	}

	public synchronized boolean loadingChunks() {
		return !parseQueue.isEmpty();
	}

	public synchronized Chunk getNextFromParseQueue()
			throws InterruptedException {
		while (parseQueue.isEmpty())
			wait();

		return parseQueue.poll();
	}

	public synchronized Chunk getChunk(ChunkPosition pos) {
		int key = pos.getInt();
		if (chunkMap.containsKey(key))
			return chunkMap.get(key);
		return nullChunk;
	}

	private synchronized void updateChunk(ChunkPosition pos) {
		int key = pos.getInt();
		if (!chunkMap.containsKey(key))
			return;
		
		Chunk chunk = chunkMap.get(key);
		if (chunk.getLoadedLayer() != currentLayer()) {
			parseQueue.add(chunk);
			notifyAll();
		}
	}

	public synchronized void setCurrentLayer(int layer) {
		if (layer != currentLayer) {
			currentLayer = layer;
			parseQueue.clear();
		}
	}

	synchronized void updateChunks(List<List<ChunkPosition>> list) {
		parseQueue.clear();
		for (List<ChunkPosition> sublist : list) {
			for (ChunkPosition pos : sublist)
				updateChunk(pos);
		}
	}
	
	public synchronized void setView(ChunkView cv) {
		view = cv;
		for (int x = cv.px0; x <= cv.px1; ++x) {
			for (int z = cv.pz0; z <= cv.pz1; ++z) {
				updateChunk(ChunkPosition.get(x, z));
			}
		}
	}

	public synchronized int currentLayer() {
		return currentLayer;
	}

	/**
	 * Get the data directory for the given dimension
	 * @param dimension the dimension
	 * @return File object pointing to the data directory
	 */
	public synchronized File getDataDirectory(int dimension) {
		return dimension == 0 ? worldDirectory : new File(worldDirectory, "DIM"+dimension); //$NON-NLS-1$
	}
	
	/**
	 * Get the data directory for the current dimension
	 * @return File object pointing to the data directory
	 */
	public synchronized File getDataDirectory() {
        return getDataDirectory(dimension);
    }
	
	public synchronized boolean havePlayerPos() {
		return havePlayerPos && playerDimension == dimension;
	}
	
    public synchronized boolean haveSpawnPos() {
        return haveSpawnPos && playerDimension == 0;
    }
    
	public synchronized int currentDimension() {
		return dimension;
	}
	
	public synchronized double playerPosX() {
		return playerX;
	}
	
	public synchronized double playerPosY() {
		return playerY;
	}
	
	public synchronized double playerPosZ() {
		return playerZ;
	}

	public synchronized double playerYaw() {
		return playerYaw;
	}
	
	public synchronized double playerPitch() {
		return playerPitch;
	}
	
	public synchronized int playerLocY() {
		if (havePlayerPos())
			return (int) (playerY - 0.5);
		return -1;
	}

	public Heightmap heightmap() {
		return heightmap;
	}

	public synchronized void addToParseQueue(Chunk chunk) {
		parseQueue.add(chunk);
		notifyAll();
	}
	
	public synchronized void addExistingChunk(ChunkPosition pos) {
		Chunk newChunk = new Chunk(pos);
		int key = pos.getInt();
		chunkMap.put(key, newChunk);
		if (isVisible(pos))
			updateChunk(pos);
		mapUpdated	= true;
	}

	private boolean isVisible(ChunkPosition pos) {
		return view.isVisible(pos);
	}

	public synchronized void deleteChunk(ChunkPosition pos) {
		int key = pos.getInt();
		if (chunkMap.containsKey(key)) {
			chunkMap.get(key).delete(getDataDirectory());
			chunkMap.remove(key);
			mapUpdated = true;
			fireChunkDeleted(pos);
		}
	}

	public synchronized boolean mapUpdated() {
		boolean res = mapUpdated;
		mapUpdated = false;
		return res;
	}

	public File getWorldDirectory() {
		return worldDirectory;
	}

	public synchronized void addRegion(ChunkPosition pos) {
		for (int i = 0; i < 32; ++i) {
			int chunkX = pos.x*32 + i;
			for (int j = 0; j < 32; ++j) {
				int chunkZ = pos.z*32 + j;
				
				if (RegionFileCache.chunkExists(getDataDirectory(), chunkX, chunkZ)) {
					ChunkPosition chunkPos = ChunkPosition.get(chunkX, chunkZ);
					
					int key = chunkPos.getInt();
					if (!chunkMap.containsKey(key))
						chunkMap.put(key, new Chunk(chunkPos));
					
					if (isVisible(chunkPos))
						updateChunk(chunkPos);
				}
			}
		}
		
		mapUpdated	= true;
	}

	public synchronized void dispose() {
		if (worldScanner != null)
			worldScanner.interrupt();
		if (chunkParser != null)
			chunkParser.interrupt();
		if (topoRenderer != null)
			topoRenderer.interrupt();
		
    	worldScanner = null;
    	chunkParser = null;
    	topoRenderer = null;
    	
    	chunkMap.clear();
		parseQueue.clear();
		topoQueue.clear();
	}
	
	/**
	 * Export the given chunks to a Zip archive.
	 * The Zip arhive is written without compression since the chunks are
	 * already compressed with GZip.
	 * 
	 * @param target
	 * @param chunks
	 * @param progress 
	 * @throws IOException 
	 */
	public synchronized void exportChunksToZip(File target,
	        Collection<ChunkPosition> chunks,
	        int dimension,
	        ProgressPanel progress) throws IOException {
	    
	    Map<ChunkPosition, Set<ChunkPosition>> regionMap =
	            new HashMap<ChunkPosition, Set<ChunkPosition>>();
	    
	    for (ChunkPosition chunk : chunks) {
	        
	        ChunkPosition regionPosition = chunk.regionPosition();
	        Set<ChunkPosition> chunkSet = regionMap.get(regionPosition);
	        if (chunkSet == null) {
	            chunkSet = new HashSet<ChunkPosition>();
	            regionMap.put(regionPosition, chunkSet);
	        }
	        chunkSet.add(ChunkPosition.get(chunk.x & 31, chunk.z & 31));
	    }
	    
	    int work = 0;
        progress.setJobSize(regionMap.size()+1);
        
        ZipOutputStream zout = null;

        String regionDirectory = dimension == 0 ? worldDirectory.getName()
                : worldDirectory.getName() + "/DIM" + dimension;
        regionDirectory += "/region";
        
        try {
            zout = new ZipOutputStream(new FileOutputStream(target));
            writeLevelDatToZip(zout);
            progress.setProgress(++work);
        
    	    for (Map.Entry<ChunkPosition, Set<ChunkPosition>> entry : regionMap.entrySet()) {
    	    	
    	    	if (progress.isInterrupted())
    	    		break;

    	        ChunkPosition region = entry.getKey();
    	        
    	        RegionFile regionFile = RegionFileCache.getRegionFile(
    	                getDataDirectory(dimension),
                        region.x << 5, region.z << 5);
    	        appendRegionToZip(zout, regionFile,
    	                regionDirectory + "/" + region.getMcaName(),
    	                entry.getValue());

                progress.setProgress(++work);
    	    }
    		
    	} finally {
    	    try {
        	    if (zout != null)
        	        zout.close();
    	    } catch (IOException e) {
    	    }
    	}
	}
	
    /**
	 * Export the world to a zip file. The chunks which are included
	 * depends on the selected chunks. If any chunks are selected, then
	 * only those chunks are exported. If no chunks are selected then all
	 * chunks are exported.
	 * 
	 * @param target
	 * @param progress 
	 * @throws IOException 
	 */
	public synchronized void exportWorldToZip(File target, ProgressPanel progress) throws IOException {
	    
	    System.out.println("exporting all dimensions to " + target.getName());

	    final Collection<Pair<File, ChunkPosition>> regions =
                new LinkedList<Pair<File, ChunkPosition>>();
	    regions.clear();
	    
	    WorldScanner.Operator operator = new WorldScanner.Operator() {
            @Override
            public void foundRegion(File worldDirectory, int x, int z) {
                regions.add(new Pair<File, ChunkPosition>(
                        worldDirectory, ChunkPosition.get(x, z)));
            }
        };
        // TODO make this more dynamic
	    WorldScanner.findExistingChunks(worldDirectory, operator);
	    WorldScanner.findExistingChunks(new File(worldDirectory, "DIM-1"), operator);
	    WorldScanner.findExistingChunks(new File(worldDirectory, "DIM1"), operator);
        
        int work = 0;
        progress.setJobSize(regions.size()+1);
        
        ZipOutputStream zout = null;
        try {
            zout = new ZipOutputStream(new FileOutputStream(target));
            writeLevelDatToZip(zout);
            progress.setProgress(++work);

            for (Pair<File, ChunkPosition> region : regions) {
            	
            	if (progress.isInterrupted())
            		break;
                
                String regionDirectory = (region.thing1 == worldDirectory) ?
                        worldDirectory.getName() :
                        worldDirectory.getName() + "/" + region.thing1.getName();
                regionDirectory += "/region";
                RegionFile regionFile = RegionFileCache.getRegionFile(
                        region.thing1,
                        region.thing2.x * 32, region.thing2.z * 32);
                appendRegionToZip(zout, regionFile,
                        regionDirectory + "/" + region.thing2.getMcaName(),
                        null);
                
                progress.setProgress(++work);
            }
            
        } finally {
            try {
                if (zout != null)
                    zout.close();
            } catch (IOException e) {
            }
        }
	}

	/**
	 * Write this worlds level.dat file to a ZipOutputStream.
	 * @param zout
	 * @throws IOException
	 */
	private void writeLevelDatToZip(ZipOutputStream zout) throws IOException {
	    File levelDat = new File(worldDirectory, "level.dat");
        FileInputStream in = new FileInputStream(levelDat);
        zout.putNextEntry(new ZipEntry(worldDirectory.getName()+"/"+"level.dat"));
        byte[] buf = new byte[4096];
        int len;
        while ((len = in.read(buf)) > 0) {
            zout.write(buf, 0, len);
        }
        zout.closeEntry();
        in.close();
    }
	
	private void appendRegionToZip(ZipOutputStream zout, RegionFile regionFile,
	        String regionZipFileName, Set<ChunkPosition> chunks) throws IOException {
	    
	    zout.putNextEntry(new ZipEntry(regionZipFileName));
        regionFile.writeRegion(new DataOutputStream(zout), chunks);
        zout.closeEntry();
    }

    public synchronized Set<ChunkPosition> chunkPositions() {
    	// TODO
	    //return chunkMap.keySet();
    	return new HashSet<ChunkPosition>();
	}

	public boolean isNullWorld() {
	    return false;
	}

	@Override
	public String toString() {
	    return levelName  + " (" + worldDirectory.getName() + ")";
	}
	
	/**
	 * @return The name of the world, not the actual world directory
	 */
	public String levelName() {
	    return levelName;
	}

	public synchronized void doneParsing(Chunk chunk) {
		ChunkPosition position = chunk.getPosition();
		
		if (!chunk.haveTopography()) {
			
			chunk.setNeighbor(0);
			if (chunk.allNeighborsParsed())
				topoQueue.add(chunk);
			
			setNeighbor(1, chunkMap.get(ChunkPosition.getInt(position.x-1, position.z-1)));
			setNeighbor(2, chunkMap.get(ChunkPosition.getInt(position.x-1, position.z  )));
			setNeighbor(3, chunkMap.get(ChunkPosition.getInt(position.x-1, position.z+1)));
			setNeighbor(4, chunkMap.get(ChunkPosition.getInt(position.x,   position.z-1)));
			setNeighbor(5, chunkMap.get(ChunkPosition.getInt(position.x,   position.z+1)));
			setNeighbor(6, chunkMap.get(ChunkPosition.getInt(position.x+1, position.z-1)));
			setNeighbor(7, chunkMap.get(ChunkPosition.getInt(position.x+1, position.z  )));
			setNeighbor(8, chunkMap.get(ChunkPosition.getInt(position.x+1, position.z+1)));
		}
		
		fireChunkUpdated(position);
		notifyAll();// notify chunk refresh waiters
	}
	
	private synchronized void setNeighbor(int i, Chunk neighbor) {
		if (neighbor != null && !neighbor.haveTopography()) {
			
			neighbor.setNeighbor(i);
			if (neighbor.allNeighborsParsed())
				topoQueue.add(neighbor);
		}
	}

	public synchronized Chunk getNextFromTopoQueue()
			throws InterruptedException {
		while (topoQueue.isEmpty())
			wait();
	
		return topoQueue.poll();
	}

	public synchronized void doneTopo(ChunkPosition position) {
		fireChunkUpdated(position);
		notifyAll();// notify chunk refresh waiters
	}

	public synchronized void finalizeChunkDiscovery() {
		
		for (Chunk chunk : chunkMap) {
			ChunkPosition position = chunk.getPosition();
			if (chunkMap.containsKey(ChunkPosition.getInt(position.x-1, position.z-1)))
				chunk.setNeighborMask(8);
			if (chunkMap.containsKey(ChunkPosition.getInt(position.x-1, position.z  )))
				chunk.setNeighborMask(7);
			if (chunkMap.containsKey(ChunkPosition.getInt(position.x-1, position.z+1)))
				chunk.setNeighborMask(6);
			if (chunkMap.containsKey(ChunkPosition.getInt(position.x  , position.z-1)))
				chunk.setNeighborMask(5);
			if (chunkMap.containsKey(ChunkPosition.getInt(position.x  , position.z+1)))
				chunk.setNeighborMask(4);
			if (chunkMap.containsKey(ChunkPosition.getInt(position.x+1, position.z-1)))
				chunk.setNeighborMask(3);
			if (chunkMap.containsKey(ChunkPosition.getInt(position.x+1, position.z  )))
				chunk.setNeighborMask(2);
			if (chunkMap.containsKey(ChunkPosition.getInt(position.x+1, position.z+1)))
				chunk.setNeighborMask(1);
		}
		
		chunkParser = new ChunkParser(this);
		chunkParser.start();
		topoRenderer = new TopoRenderer(this);
		topoRenderer.start();
		
		chunksDiscovered  = true;
		notifyAll();
	}

	public synchronized boolean haveDimension(int i) {
		File dir = getDataDirectory(i);
		return dir.exists() && dir.isDirectory();
	}

    public double spawnPosZ() {
        return spawnZ;
    }

    public double spawnPosY() {
        return spawnY;
    }
    
    public double spawnPosX() {
        return spawnX;
    }

	public synchronized void renderPng(File targetFile, ProgressPanel progress) throws InterruptedException {
		
		progress.setJobName("Refreshing Chunks");
	    
	    Set<ChunkPosition> needRefresh = new HashSet<ChunkPosition>();
	    
		int x0 = Integer.MAX_VALUE;// bottom chunk
		int x1 = Integer.MIN_VALUE;// top chunk
		int z0 = Integer.MAX_VALUE;// right chunk
		int z1 = Integer.MIN_VALUE;// left chunk
		// TODO
		/*for (Map.Entry<ChunkPosition, Chunk> entry : chunkMap.entrySet()) {
		    ChunkPosition pos = entry.getKey();
		    
			if (pos.x < x0)
				x0 = pos.x;
			if (pos.x > x1)
				x1 = pos.x;
			if (pos.z < z0)
				z0 = pos.z;
			if (pos.z > z1)
				z1 = pos.z;
			
			if (!entry.getValue().haveTopography()) {
			    needRefresh.add(pos.regionPosition());
			}
		}*/
		int width = (z1-z0+1) * 16;
		int height = (x1-x0+1) * 16;
		
		int numRefresh = 0;
		for (ChunkPosition region : needRefresh) {
		    for (int x = 0; x < 32; ++x) {
		        for (int z = 0; z < 32; ++z) {
		            int key = ChunkPosition.getInt(region.x * 32 + x, region.z * 32 + z);
		            Chunk chunk = chunkMap.get(key);
		            if (chunk != null && !chunk.haveTopography()) {
		                parseQueue.add(chunk);
		                numRefresh++;
		            }
		        }
		    }
		}
		
		progress.setJobSize(numRefresh);
		notifyAll();
		
		while (!parseQueue.isEmpty() || !topoQueue.isEmpty()) {
		    if (progress.isInterrupted()) {
		        parseQueue.clear();
		        topoQueue.clear();
		        return;
		    }
		    progress.setProgress(numRefresh - parseQueue.size());
		    wait();
		}
		progress.finishJob();
		progress.setJobName("Rendering PNG");
		progress.setJobSize(height);
		
		try {
			PngFileWriter pngWriter = new PngFileWriter(targetFile);
			pngWriter.writeChunk(new IHDR(width, height));
			
			IDAT idat = new IDAT();
			IDATOutputStream idatOut = idat.getIDATOutputStream();
			
			int pixels = 0;
			
			render_loop:
			for (int x = x0; x <= x1; ++x) {
				for (int line = 0; line < 16; ++line) {
					progress.setProgress((x-x0)*16 + line);
					idatOut.write(IDAT.FILTER_TYPE_NONE);
					
					for (int z = z1; z >= z0; --z) {
					    if (progress.isInterrupted())
					        break render_loop;
					    
					    
					    if (pixels >= PIXELS_PER_IDAT_CHUNK) {
	                        pixels = 0;
	                        idatOut.finishChunk();
	                        pngWriter.writeChunk(idat);
	                        idatOut.reset();
	                    }
					    
						Chunk chunk = getChunk(ChunkPosition.get(x, z));
						chunk.writePngLine(line, idatOut);
						
						pixels += 1;
					}
				}
			}
			
			if (pixels > 0) {
				idatOut.close();
				pngWriter.writeChunk(idat);
			}
			
			pngWriter.writeChunk(new IEND());
			pngWriter.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
	}

	public synchronized int numChunks() {
		return chunkMap.size();
	}

	public synchronized void awaitChunkDiscovery() throws InterruptedException {
		while (!chunksDiscovered)
			wait();
	}

	public static boolean isWorldDir(File worldDir) {
		if (worldDir.exists() && worldDir.isDirectory()) {
			File levelDat = new File(worldDir, "level.dat");
			return levelDat.exists() && levelDat.isFile();
		}
		return false;
	}

}

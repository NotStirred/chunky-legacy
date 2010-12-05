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

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.CRC32;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import se.llbit.chunky.main.ProgressPanel;
import se.llbit.chunky.main.RenderBuffer;
import se.llbit.chunky.quadtree.Quadtree;
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;
import se.llbit.resources.ImageLoader;

/**
 * The World class contains information about the currently viewed
 * layer and selected chunks. All rendering is done through the World class.
 * 
 * @author Jesper
 *
 */
public class World {

	private static final int DEFAULT_LAYER = 63;
	public static Image[] tiles;
	public static Color[] colors;
	private HashMap<ChunkPosition, Chunk> map = new HashMap<ChunkPosition, Chunk>();
	private Set<ChunkPosition> selected = new HashSet<ChunkPosition>();
	private List<Chunk> readQueue = new ArrayList<Chunk>();
	private List<Chunk> parseQueue = new ArrayList<Chunk>();
	private Set<Chunk> buffered = new HashSet<Chunk>();
	private int currentLayer = DEFAULT_LAYER;
	private String worldPath;
	private boolean playerLoc = false;
	private double playerX;
	private double playerY;
	private double playerZ;
	private Image face;
	private Image clock;
	public static Image load;
	private int playerDimension = 0;
	private int currentDimension;
	private static final int NULL_HEIGHT = 0x100;// this is out of the range of the loaded height values
	private Quadtree quadtree = new Quadtree(32, NULL_HEIGHT);
	private Quadtree minimap = new Quadtree(32, 0);
	private boolean topoOverlay;
	private Image transparentFace;
	private boolean highlightEnabled;
	private BlockType hlType = BlockType.cobblestone;
	private Color hlColor = Color.red;
	private WorldScanner worldScanner;
	private Set<ChunkPosition> updated = new HashSet<ChunkPosition>();
	private static Chunk nullChunk = NullChunk.instance;
	
	private ChunkView view = new ChunkView(0, 0, 0, 0);
	private boolean mapUpdated = false;
	
	public World() {
		loadBitmaps();
		
		ChunkReader reader = new ChunkReader(this);
		reader.start();
		for (int i = 0; i < 3; ++i) {
			ChunkParser parser = new ChunkParser(this);
			parser.start();
		}
	}

	public synchronized void loadWorld(String path, int dimension) {
		currentDimension = dimension;
		worldPath = path;
		minimap = new Quadtree(32, 0);
		map.clear();
		readQueue.clear();
		parseQueue.clear();
		selected.clear();
		buffered.clear();
		updated.clear();
		
		if (worldScanner != null) {
			try {
				worldScanner.join();
			} catch (InterruptedException e) {
			}
		}
		
		worldScanner = new WorldScanner(this, worldPath);
		worldScanner.start();

		currentLayer = DEFAULT_LAYER;
		loadPlayerPos();
	}

	/**
	 * Attempt to load player pos. This should not be fatal if it fails.
	 * 
	 */
	private synchronized void loadPlayerPos() {
		playerLoc = false;
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(new File(worldPath, "level.dat")))); //$NON-NLS-1$
			Set<String> request = new HashSet<String>();
			request.add(".Data.Player.Dimension");
			request.add(".Data.Player.Pos.0");
			request.add(".Data.Player.Pos.1");
			request.add(".Data.Player.Pos.2");
			Map<String, AnyTag> result = NamedTag.quickParse(in, request);
			
			AnyTag dim = result.get(".Data.Player.Dimension"); 
			playerDimension = dim.intValue();
			
			AnyTag posX = result.get(".Data.Player.Pos.0");
			AnyTag posY = result.get(".Data.Player.Pos.1");
			AnyTag posZ = result.get(".Data.Player.Pos.2");
			
			playerX = posX.doubleValue();
			playerY = posY.doubleValue();
			playerZ = posZ.doubleValue();
			playerLoc = ! (posX.isError() || posY.isError() || posZ.isError());
			if (hasPlayerLoc())
				currentLayer = playerLocY();
			
		} catch (FileNotFoundException e) {
			// chunk not generated
		} catch (IOException e) {
			// Oops. Oh well.
		}
	}

	private void renderEmpty(Graphics g, int width, int height) {
		g.setColor(Color.white);
		g.fillRect(0, 0, width, height);
		g.setFont(new Font("Sans serif", Font.BOLD, 11)); //$NON-NLS-1$
		g.setColor(Color.black);
		g.drawString(Messages.getString("World.8"), 20, 20); //$NON-NLS-1$
	}

	public void renderMinimap(RenderBuffer rbuff) {
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();
		Graphics g = rbuff.getGraphics();

		if (worldPath == null) {
			renderEmpty(g, width, height);
			return;
		}
		
		g.setColor(Color.white);
		g.fillRect(0, 0, width, height);

		int x0 = (int) Math.floor(rbuff.getX0());
		int cz = (int) Math.floor(rbuff.getZ0()) + width;
		for (int x = 0; x < width; x++, cz--) {
			int cx = x0;
			for (int y = 0; y < height; y++, cx++) {
				if (minimap.get(cx, cz) == 1)
					rbuff.setRGB(x, y, 0xFF0000FF);
			}
		}
	}

	public void render(RenderBuffer rbuff, Chunk.Renderer renderer) {
		
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();
		
		Set<ChunkPosition> visible = getVisibleChunks(rbuff.getView());
		Set<ChunkPosition> updated = this.updated;
		this.updated = new HashSet<ChunkPosition>();

		Graphics g = rbuff.getGraphics();
		if (worldPath == null) {
			renderEmpty(g, width, height);
			return;
		}

		List<ChunkPosition> renderedChunks = new LinkedList<ChunkPosition>();
		for (ChunkPosition pos: visible) {
			
			if (updated.contains(pos) || !rbuff.isBuffered(pos)) {
				
				Chunk chunk = getChunk(pos);
				renderer.render(chunk, rbuff, pos.x, pos.z);
				if (highlightEnabled && renderer == Chunk.layerRenderer)
					chunk.renderHighlight(rbuff, pos.x, pos.z, hlType, hlColor);
				renderedChunks.add(pos);
				rbuff.setBuffered(pos);
			}
		}

		if (topoOverlay)
			renderTopography(rbuff, renderedChunks);
	}
	
	public void renderHUD(Graphics g, RenderBuffer rbuff,
			Chunk.Renderer renderer, boolean loadIndicator) {
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();
		int scale = rbuff.getScale()/16;
		double x0 = rbuff.getX0();
		double z0 = rbuff.getZ0();
		
		Set<ChunkPosition> visible = getVisibleChunks(rbuff.getView());
		
		int w = 16 * scale;
		int ix0 = (int) (w * x0);
		int iz0 = (int) (w * z0);
		
		for (ChunkPosition pos: visible) {
			if (selected.contains(pos))
				Layer.renderSelection(g, pos.x * w - ix0, pos.z * w - iz0,
						width, height, scale);
		}
		
		if (loadIndicator && loadingChunks()) {
			g.drawImage(clock, width-32, 0, 32, 32, null);
		}
		
		if (hasPlayerLoc()) {
			renderPlayer(g, w * x0, w * z0, width, height, scale,
					renderer == Chunk.surfaceRenderer || playerLocY() == getCurrentLayer());
		}
	}

	private void renderTopography(RenderBuffer rbuff, List<ChunkPosition> renderedChunks) {
		
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();
		int scale = rbuff.getScale()/16;
		double x0 = rbuff.getX0();
		double z0 = rbuff.getZ0();
		
		Graphics g = rbuff.getGraphics();
		
		if (scale == 1) {
			int ix0 = (int) (16 * x0);
			int iz0 = (int) (16 * z0);
			for (ChunkPosition pos : renderedChunks) {
				int cx = pos.x;
				int cz = pos.z;
				
				int x0_ = cx * 16 - ix0;
				int z0_ = cz * 16 - iz0;
				for (int x = 0; x < 16; ++x) {
					int yp0 = x0_ + x;
					if (yp0 >= height)
						break;
					if (yp0 < 0)
						continue;
		
					for (int z = 0; z < 16; ++z) {
						int xp0 = width - z0_ - z - 1;
						if (xp0 >= width)
							continue;
						if (xp0 < 0)
							continue;
						
						int v = quadtree.get(cx*16 + x, cz*16 + z);
						if (v == NULL_HEIGHT)
							continue;
						int v1 = quadtree.get(cx*16 + x + 1, cz*16 + z);
						if (v1 == NULL_HEIGHT)
							continue;
						int v2 = quadtree.get(cx*16 + x, cz*16 + z + 1);
						if (v2 == NULL_HEIGHT)
							continue;
						
						if (v != v1 || v != v2) {
							int diff = Math.abs(v1-v);
							diff = Math.min(255, 20+diff*6);
							int diff2 = Math.abs(v2-v);
							diff2 = Math.min(255, 20+diff2*6);
							double mix = 1.0 - (diff+diff2)/510.0; 
							Color orig = new Color(rbuff.getRGB(xp0, yp0));
							Color mixed = new Color((int) (orig.getRed()*mix),
									(int) (orig.getGreen()*mix),
									(int) (orig.getBlue()*mix));
							rbuff.setRGB(xp0, yp0, mixed.getRGB());
						}
					}
				}
			}
		} else {
			int w = 16 * scale;
			int ix0 = (int) (w * x0);
			int iz0 = (int) (w * z0);
			for (ChunkPosition pos : renderedChunks) {
				int cx = pos.x;
				int cz = pos.z;
				
				int x0_ = cx * w - ix0;
				int z0_ = cz * w - iz0;
				for (int x = 0; x < 16; ++x) {
					int yp0 = x0_ + x * scale;
					if (yp0 >= height)
						break;
					int yp1 = yp0 + scale - 1;
					if (yp1 < 0)
						continue;
		
					for (int z = 0; z < 16; ++z) {
						int xp0 = width - z0_ - z * scale - scale;
						if (xp0 >= width)
							continue;
						int xp1 = xp0 + scale - 1;
						if (xp1 < 0)
							break;
						
						int v = quadtree.get(cx*16 + x, cz * 16+ z);
						if (v == NULL_HEIGHT)
							continue;
						
						int v1 = quadtree.get(cx*16 + x + 1, cz * 16 + z);
						int v2 = quadtree.get(cx*16 + x, cz * 16 + z + 1);
						if (v1 != NULL_HEIGHT && v != v1) {
							int diff = Math.abs(v1-v);
							diff = Math.min(255, 20+diff*6);
							Color c = new Color(0, 0, 0, diff);
							g.setColor(c);
							g.drawLine(xp0, yp1, xp1, yp1);
						}
						if (v2 != NULL_HEIGHT && v != v2) {
							int diff = Math.abs(v2-v);
							diff = Math.min(255, 20+diff*6);
							Color c = new Color(0, 0, 0, diff);
							g.setColor(c);
							g.drawLine(xp0, yp0, xp0, yp1);
						}
					}
				}
			}
		}
	}

	private boolean loadingChunks() {
		return !readQueue.isEmpty();
	}

	public synchronized boolean isInReadQueue(Chunk chunk) {
		return readQueue.contains(chunk);
	}

	public synchronized Chunk getNextFromReadQueue()
			throws InterruptedException {
		while (readQueue.isEmpty())
			wait();

		return readQueue.remove(0);
	}
	
	public synchronized Chunk getNextFromParseQueue()
			throws InterruptedException {
		while (parseQueue.isEmpty())
			wait();

		return parseQueue.remove(0);
	}

	public synchronized Chunk getChunk(ChunkPosition pos) {
		if (map.containsKey(pos))
			return map.get(pos);
		return nullChunk;
	}

	private synchronized void updateChunk(ChunkPosition pos) {
		if (!map.containsKey(pos))
			return;
		
		Chunk chunk = map.get(pos);
		if (chunk.getLoadedLayer() != getCurrentLayer()) {
			if (!chunk.isBuffered()) {
				readQueue.add(chunk);
				parseQueue.remove(chunk);
			} else {
				parseQueue.add(chunk);
			}
			notifyAll();
		}
	}

	private void loadBitmaps() {

		GraphicsConfiguration gc = GraphicsEnvironment
				.getLocalGraphicsEnvironment().getDefaultScreenDevice()
				.getDefaultConfiguration();

		face = ImageLoader.instance.get(Messages.getString("World.9")); //$NON-NLS-1$
		transparentFace = ImageLoader.instance.get(Messages.getString("World.10")); //$NON-NLS-1$
		clock = ImageLoader.instance.get(Messages.getString("World.11")); //$NON-NLS-1$
		load = ImageLoader.instance.get(Messages.getString("World.12")); //$NON-NLS-1$
		BufferedImage source = ImageLoader.instance.get(Messages.getString("World.13")); //$NON-NLS-1$

		colors = new Color[256];
		tiles = new Image[256];
		int k = 0;
		for (int i = 0; i < 16; ++i) {
			for (int j = 0; j < 16; ++j) {
				int x0 = j * 16;
				int y0 = i * 16;
				int x1 = x0 + 16;
				int y1 = y0 + 16;
				float ra = 0;
				float ga = 0;
				float ba = 0;
				float aa = 0;
				
				// calculate average tile color
				for (int x = x0; x < x1; ++x) {
					for (int y = y0; y < y1; ++y) {
						int color = source.getRGB(x, y);
						float alpha = (color >>> 24)/255.f;
						aa += alpha;
						ra += alpha * (0xFF & (color >>> 16))/255.f;
						ga += alpha * (0xFF & (color >>> 8))/255.f;
						ba += alpha * (0xFF & color)/255.f;
					}
				}
				if (aa == 0.f)
					colors[k] = new Color(0, 0, 0, 0);
				else
					colors[k] = new Color(ra/aa, ga/aa, ba/aa, aa/256);
				tiles[k] = gc.createCompatibleImage(16, 16,
						Transparency.TRANSLUCENT);
				tiles[k++].getGraphics().drawImage(source, 0, 0, 16, 16,
						x0, y0, x1, y1, null);
			}
		}
	}

	/**
	 * Notify the world that the chunk at the given position has been updated.
	 * 
	 * @param pos
	 */
	public synchronized void setUpdated(ChunkPosition pos) {
		updated.add(pos);
	}

	public synchronized boolean isUpdated() {
		return !updated.isEmpty();
	}
	
	public synchronized void setCurrentLayer(int layer) {
		if (layer != currentLayer) {
			currentLayer = layer;
			readQueue.clear();
			parseQueue.clear();
		}
	}

	private synchronized void updateChunks(Set<ChunkPosition> visible) {
		readQueue.clear();
		parseQueue.clear();
		for (ChunkPosition pos: visible)
			updateChunk(pos);
	}
	
	private synchronized void flushBufferedNotVisible(Set<ChunkPosition> visible) {
		Set<Chunk> flushed = new HashSet<Chunk>();
		for (Chunk chunk : buffered) {
			if (!visible.contains(chunk.getPosition()))
				flushed.add(chunk);
		}
		for (Chunk chunk: flushed) {
			chunk.flushBuffer();
			buffered.remove(chunk);
		}
	}

	public synchronized Set<ChunkPosition> getVisibleChunks(ChunkView cv) {
		Set<ChunkPosition> visible = new HashSet<ChunkPosition>();
		for (int cx = (int) Math.floor(cv.x0); cx <= (int) Math.ceil(cv.x1); cx++) {
			for (int cz = (int) Math.floor(cv.z0); cz <= (int) Math.ceil(cv.z1); cz++) {
				visible.add(new ChunkPosition(cx, cz));
			}
		}
		return visible;
	}
	
	public synchronized void setView(ChunkView cv) {
		view = cv;
		Set<ChunkPosition> visible = getVisibleChunks(view);
		updateChunks(visible);
		flushBufferedNotVisible(visible);
	}

	public synchronized int getCurrentLayer() {
		return currentLayer;
	}

	private void renderPlayer(Graphics g, double x0, double z0, int width,
			int height, int scale, boolean sameLayer) {
		int ppx = (int) (width - ((playerZ + 0.5) * scale - z0));
		int ppy = (int) ((playerX - 0.5) * scale - x0);
		int pw = Math.max(8, Math.min(16, scale * 2));
		ppx = Math.min(width-pw, Math.max(0, ppx));
		ppy = Math.min(height-pw, Math.max(0, ppy));
		
		if (sameLayer)
			g.drawImage(face, ppx, ppy, ppx + pw, ppy + pw, 0, 0, 8, 8, null);
		else
			g.drawImage(transparentFace, ppx, ppy, ppx + pw, ppy + pw, 0, 0, 8, 8, null);
	}

	/**
	 * Toggle the selected status of the chunk at the given coordinates.
	 * 
	 * @param cx
	 * @param cz
	 */
	public synchronized void selectChunk(int cx, int cz) {
		// TODO: ignore chunks which do not exist!
		ChunkPosition pos = new ChunkPosition(cx, cz);
		if (!map.containsKey(pos))
			return;
		if (selected.contains(pos)) {
			selected.remove(pos);
			setUpdated(pos);
		} else if (map.containsKey(pos)) {
			selected.add(pos);
			setUpdated(pos);
		}
	}

	/**
	 * Delete the selected chunks and display a progress
	 * dialog which indicates the job progress.
	 * 
	 * @param parentFrame the parent frame for the progress dialog
	 */
	public synchronized void deleteSelected(ProgressPanel progress) {
		if (!selected.isEmpty() && !progress.isBusy()) {
			DeleteChunksJob job = new DeleteChunksJob(this, progress);
			job.start();
		}
	}

	public synchronized String getDataPath() {
		return currentDimension == 0 ? worldPath : worldPath+"/DIM"+currentDimension; //$NON-NLS-1$
	}

	public synchronized int numSelectedChunks() {
		return selected.size();
	}
	
	public synchronized boolean hasPlayerLoc() {
		return playerLoc && playerDimension == currentDimension;
	}
	
	public synchronized int currentDimension() {
		return currentDimension;
	}
	
	public synchronized double playerPosX() {
		return playerX;
	}
	
	public synchronized double playerPosZ() {
		return playerZ;
	}

	public synchronized int playerLocY() {
		if (hasPlayerLoc())
			return (int) (playerY - 0.5);
		return -1;
	}

	public synchronized void getBlockInfo(double x, double z) {
		int cx = (int)Math.floor(x);
		int cz = (int)Math.floor(z);
		int cx1 = (int) Math.floor(16 * (x - cx));
		int cz1 = (int) Math.floor(16 * (z - cz));
		ChunkPosition pos = new ChunkPosition(cx, cz);
		if (map.containsKey(pos)) {
			map.get(pos).getBlockInfo(cx1, cz1, getCurrentLayer(), getDataPath());
		}
	}

	public synchronized void selectChunks(int cx0, int cz0, int cx1, int cz1) {
		for (int cx = cx0; cx <= cx1; ++cx) {
			for (int cz = cz0; cz <= cz1; ++cz) {
				ChunkPosition pos = new ChunkPosition(cx, cz);
				if (!selected.contains(pos) && map.containsKey(pos)) {
					selected.add(pos);
					setUpdated(pos);
				}
			}
		}
	}

	public void clearSelected() {
		if (!selected.isEmpty()) {
			for (ChunkPosition pos: selected) {
				setUpdated(pos);
			}
			selected.clear();
		}
	}

	public Quadtree quadtree() {
		return quadtree;
	}

	public synchronized void setTopographicalOverlay(boolean value) {
		topoOverlay = value;
	}

	/**
	 * @return a copy of the selection set
	 */
	public synchronized Set<ChunkPosition> getSelection() {
		return new HashSet<ChunkPosition>(selected);
	}

	public synchronized void setHighlightEnabled(boolean value) {
		highlightEnabled = value;
	}

	public synchronized void setHighlightID(BlockType bt) {
		hlType = bt;
	}

	public synchronized void setHighlightColor(Color newColor) {
		hlColor = newColor;
	}
	
	public synchronized boolean isHighlightEnabled() {
		return highlightEnabled;
	}

	public synchronized BlockType getHighlightBlockType() {
		return hlType;
	}

	public synchronized Color getHighlightColor() {
		return hlColor;
	}

	public synchronized void addToParseQueue(Chunk chunk) {
		parseQueue.add(chunk);
		notifyAll();
	}

	public synchronized void selectAll() {
		selected.addAll(map.keySet());
	}

	public synchronized void invertSelection() {
		Set<ChunkPosition> prev = selected;
		selected = new HashSet<ChunkPosition>();
		for (ChunkPosition pos : map.keySet()) {
			if (!prev.contains(pos))
				selected.add(pos);
		}
	}
	
	public synchronized void addBuffered(Chunk chunk) {
		buffered.add(chunk);
	}

	public synchronized void addExistingChunk(ChunkPosition pos) {
		Chunk newChunk = new Chunk(pos);
		map.put(pos, newChunk);
		minimap.set(1, pos.x, pos.z);
		if (isVisible(pos))
			updateChunk(pos);
		mapUpdated  = true;
	}

	private boolean isVisible(ChunkPosition pos) {
		return view.isVisible(pos);
	}

	public synchronized void deleteChunk(ChunkPosition pos) {
		if (map.containsKey(pos)) {
			map.get(pos).delete(getDataPath());
			map.remove(pos);
			minimap.set(0, pos.x, pos.z);
			mapUpdated = true;
			selected.remove(pos);
			setUpdated(pos);
		}
	}

	public ChunkView getView() {
		return view;
	}

	public synchronized boolean mapUpdated() {
		boolean res = mapUpdated;
		mapUpdated = false;
		return res;
	}

	/**
	 * Export the world to a zip file. The chunks which are included
	 * depends on the selected chunks. If any chunks are selected, then
	 * only those chunks are exported. If no chunks are selected then all
	 * chunks are exported.
	 * 
	 * @param file
	 * @param progress 
	 * @throws IOException 
	 */
	public void exportZip(File file, ProgressPanel progress) throws IOException {
		if (!selected.isEmpty()) {
			// Export all chunks
			exportChunksToZip(file, selected, progress);
		} else {
			// Export selected chunks
			exportChunksToZip(file, map.keySet(), progress);
		}
	}

	/**
	 * Export the given chunks to a Zip archive.
	 * The Zip arhive is written without compression since the chunks are
	 * already compressed with GZip.
	 * 
	 * @param file
	 * @param chunks
	 * @param progress 
	 * @throws IOException 
	 */
	private void exportChunksToZip(File file, Set<ChunkPosition> chunks,
			ProgressPanel progress) throws IOException {
		
		try {
			int work = 0;
			progress.setJob("Zip Export", chunks.size());
			
			// TODO: handle nether chunks
			String worldName = new File(worldPath).getName() + "/";
			FileOutputStream out = new FileOutputStream(file);
			ZipOutputStream zout = new ZipOutputStream(out);
			File levelDat = new File(worldPath+"/level.dat");
			DataInputStream in = new DataInputStream(new FileInputStream(levelDat));
			long size = levelDat.length();
			byte[] data = new byte[(int) size];
			in.readFully(data);
			in.close();
			ZipEntry entry = new ZipEntry(worldName+"level.dat");
			entry.setMethod(ZipEntry.STORED);
			entry.setCompressedSize(size);
			CRC32 crc = new CRC32();
			crc.update(data);
			entry.setCrc(crc.getValue());
			zout.putNextEntry(entry);
			zout.write(data);
			zout.closeEntry();
			for (ChunkPosition pos: chunks) {
				File dat = new File(worldPath, pos.getPosPathPart());
				size = dat.length();
				DataInputStream indat = new DataInputStream(new FileInputStream(dat));
				data = new byte[(int) size];
				indat.readFully(data);
				indat.close();
				entry = new ZipEntry(worldName+pos.getPosPathPart());
				entry.setMethod(ZipEntry.STORED);
				entry.setCompressedSize(size);
				crc = new CRC32();
				crc.update(data);
				entry.setCrc(crc.getValue());
				zout.putNextEntry(entry);
				zout.write(data);
				zout.closeEntry();
				progress.setValue(++work);
			}
			zout.close();
		} finally {
			progress.finishJob();
		}
	}

	public File getWorldDirectory() {
		return new File(worldPath);
	}
}

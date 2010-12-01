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
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

import se.llbit.chunky.main.Chunky;
import se.llbit.chunky.main.ProgressPanel;
import se.llbit.chunky.main.RenderBuffer;
import se.llbit.chunky.quadtree.Quadtree;
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.NamedTag;
import se.llbit.resources.ImageLoader;
import se.llbit.util.Base36;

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
	private boolean updated = false;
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
	private static Chunk nullChunk = NullChunk.instance;
	private static Pattern chunkPattern = Pattern.compile("c\\.([^\\.]+)\\.([^\\.]+)\\.dat");
	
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
		findExistingChunks();
		selected.clear();

		currentLayer = DEFAULT_LAYER;
		loadPlayerPos();
	}

	private void findExistingChunks() {
		// Find all existing chunks
		String path = getPath();
		File worldDirectory = new File(path);
		for (String child : worldDirectory.list()) {
			File childFile = new File(path, child);
			if (childFile.isDirectory() && isValidChunkDir(childFile)) {
				for (String child2 : childFile.list()) {
					File childFile2 = new File(childFile, child2);
					if (childFile2.isDirectory() && isValidChunkDir(childFile2)) {
						scanDirectory(childFile2);
					}
				}
			}
		}
	}

	private void scanDirectory(File directory) {
		for (String child : directory.list()) {
			try {
				Matcher matcher = chunkPattern.matcher(child);
				if (matcher.matches()) {
					String group1 = matcher.group(1);
					String group2 = matcher.group(2);
					if (group1 != null && group2 != null &&
							Base36.validate(group1) && Base36.validate(group2)) {
						ChunkPosition pos = new ChunkPosition(Base36.decode(group1), Base36.decode(group2));
						map.put(pos, new Chunk(pos));
						minimap.set(1, pos.x, pos.z);
					}
				}
			} catch (IllegalStateException e) {
				// no match found - ignore file
			}
		}
	}

	private boolean isValidChunkDir(File childFile) {
		String name = childFile.getName();
		if (!Base36.validate(name))
			return false;
		int value = Base36.decode(name);
		return value >= 0 && value < 64;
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

	public void renderLayer(RenderBuffer rbuff) {
		render(rbuff, Chunk.layerRenderer);
	}

	public void renderSurface(RenderBuffer rbuff) {
		render(rbuff, Chunk.surfaceRenderer);
	}
	
	public void renderCaves(RenderBuffer rbuff) {
		render(rbuff, Chunk.caveRenderer);
	}
	
	public void renderMinimap(RenderBuffer rbuff) {
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();

		if (worldPath == null) {
			Graphics g = rbuff.getGraphics();
			renderEmpty(g, width, height);
			return;
		}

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
		double x0 = rbuff.getX0();
		double z0 = rbuff.getZ0();
		double x1 = rbuff.getX1();
		double z1 = rbuff.getZ1();

		Graphics g = rbuff.getGraphics();
		if (worldPath == null) {
			renderEmpty(g, width, height);
			return;
		}

		List<ChunkPosition> renderedChunks = new LinkedList<ChunkPosition>();

		for (int cx = (int) Math.floor(x0); cx <= (int) Math.ceil(x1); cx++) {
			for (int cz = (int) Math.floor(z0); cz <= (int) Math.ceil(z1); cz++) {
				ChunkPosition pos = new ChunkPosition(cx, cz);
				Chunk chunk = getChunk(pos);
				if (!rbuff.isBuffered(pos) && renderer.render(chunk, rbuff, cx, cz)) {
					if (highlightEnabled && renderer == Chunk.layerRenderer)
						chunk.renderHighlight(rbuff, cx, cz, hlType, hlColor);
					rbuff.addVisible(pos);
					renderedChunks.add(pos);
				}
			}
		}

		if (topoOverlay)
			renderTopography(rbuff, renderedChunks);
	}
	
	public void renderHUD(Graphics g, RenderBuffer rbuff, int rendermode, boolean loadIndicator) {
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();
		int scale = rbuff.getScale()/16;
		double x0 = rbuff.getX0();
		double z0 = rbuff.getZ0();
		double x1 = rbuff.getX1();
		double z1 = rbuff.getZ1();
		
		int w = 16 * scale;
		int ix0 = (int) (w * x0);
		int iz0 = (int) (w * z0);
		
		for (int cx = (int) Math.floor(x0); cx <= (int) Math.ceil(x1); cx++) {
			for (int cz = (int) Math.floor(z0); cz <= (int) Math.ceil(z1); cz++) {
				ChunkPosition pos = new ChunkPosition(cx, cz);
				if (selected.contains(pos))
					Layer.renderSelection(g, cx * w - ix0, cz * w - iz0,
							width, height, scale);
			}
		}
		
		if (loadIndicator && loadingChunks()) {
			g.drawImage(clock, width-32, 0, 32, 32, null);
		}
		
		if (hasPlayerLoc()) {
			renderPlayer(g, w * x0, w * z0, width, height, scale,
					rendermode == Chunky.RENDER_SURFACE || playerLocY() == getCurrentLayer());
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
	 * Track updated chunks.
	 * 
	 * TODO: figure out how this should really work.
	 * 
	 * @param chunk
	 */
	public synchronized void setUpdated(Chunk chunk) {
		updated = true;
	}

	public synchronized boolean updated() {
		boolean res = updated;
		updated = false;
		return res;
	}

	public synchronized void setCurrentLayer(int layer) {
		if (layer != currentLayer) {
			currentLayer = layer;
			readQueue.clear();
			parseQueue.clear();
			flushChunkCaches();
		}
	}

	private void flushChunkCaches() {
		for (Chunk chunk : map.values())
			chunk.flushLayer();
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

	public synchronized Set<ChunkPosition> getVisibleChunks(double x0, double z0, double x1, double z1) {
		Set<ChunkPosition> visible = new HashSet<ChunkPosition>();
		for (int cx = (int) Math.floor(x0); cx <= (int) Math.ceil(x1); cx++) {
			for (int cz = (int) Math.floor(z0); cz <= (int) Math.ceil(z1); cz++) {
				visible.add(new ChunkPosition(cx, cz));
			}
		}
		return visible;
	}
	
	public synchronized void setView(double x0, double z0, double x1, double z1) {
		Set<ChunkPosition> visible = getVisibleChunks(x0, z0, x1, z1);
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

	public synchronized void selectChunk(int cx, int cz) {
		ChunkPosition pos = new ChunkPosition(cx, cz);
		if (selected.contains(pos)) {
			selected.remove(pos);
			setUpdated(null);// FIXME
		} else if (map.containsKey(pos)) {
			selected.add(pos);
			setUpdated(null);// FIXME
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
					setUpdated(null);// FIXME
				}
			}
		}
	}

	public void clearSelected() {
		if (!selected.isEmpty()) {
			selected.clear();
			setUpdated(null);// FIXME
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

	public synchronized String getPath() {
		if (currentDimension == 0)
			return worldPath;
		else
			return worldPath+System.getProperty("file.separator", "/")+"DIM"+currentDimension;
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
}

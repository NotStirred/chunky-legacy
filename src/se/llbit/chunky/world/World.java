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
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.GZIPInputStream;

import javax.imageio.ImageIO;

import se.llbit.chunky.quadtree.Quadtree;
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.IntTag;
import se.llbit.nbt.ListTag;
import se.llbit.nbt.NamedTag;

public class World {

	private static final int DEFAULT_LAYER = 63;
	public static Image[] tiles;
	public static Color[] colors;
	private HashMap<Position, Chunk> map = new HashMap<Position, Chunk>();
	private Set<Position> selected = new HashSet<Position>();
	private WorldLoader loader;
	private List<Chunk> loadQueue = new ArrayList<Chunk>();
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
	private Quadtree quadtree = new Quadtree(32);
	private boolean topoOverlay;
	private BufferedImage transparentFace;

	public World() {
		loadBitmaps();
	}

	public synchronized void loadWorld(String path, int dimension) {
		if (loader != null) {
			loader.interrupt();
		}

		currentDimension = dimension;
		worldPath = path;
		loader = new WorldLoader(this, getDataPath());
		loader.start();
		map.clear();
		selected.clear();
		loadQueue.clear();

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
					new FileInputStream(worldPath + "/level.dat")));
			AnyTag tag = NamedTag.read(in);
			AnyTag dimObj = tag.unpack().get("Data").get("Player").get("Dimension");
			if (dimObj instanceof IntTag) {
				playerDimension = dimObj.intValue();
			} else {
				playerDimension = 0;
			}
			AnyTag posList = tag.unpack().get("Data").get("Player").get("Pos");
			if (posList instanceof ListTag) {
				playerX = posList.get(0).doubleValue();
				playerY = posList.get(1).doubleValue();
				playerZ = posList.get(2).doubleValue();
				playerLoc = true;
				if (hasPlayerLoc())
					currentLayer = playerLocY();
			}

		} catch (FileNotFoundException e) {
			// chunk not generated
		} catch (IOException e) {
			// Oops. Oh well.
		}
	}

	private void renderEmpty(Graphics g, int width, int height) {
		g.clearRect(0, 0, width, height);
		g.setFont(new Font("Sans serif", Font.BOLD, 11));
		g.setColor(Color.black);
		g.drawString("no world loaded", 20, 20);
	}

	public void renderLayer(Graphics g, double x0, double z0, double x1,
			double z1, int scale, int width, int height) {
		render(Chunk.layerRenderer, g, x0, z0, x1, z1, scale, width, height);
	}

	public void renderSurface(Graphics g, double x0, double z0, double x1,
			double z1, int scale, int width, int height) {
		render(Chunk.surfaceRenderer, g, x0, z0, x1, z1, scale, width, height);
	}
	
	public void renderCaves(Graphics g, double x0, double z0, double x1,
			double z1, int scale, int width, int height) {
		render(Chunk.caveRenderer, g, x0, z0, x1, z1, scale, width, height);
	}

	public void render(Chunk.Renderer renderer, Graphics g, double x0,
			double z0, double x1, double z1, int scale, int width, int height) {

		if (loader == null) {
			renderEmpty(g, width, height);
			return;
		}

		g.clearRect(0, 0, width, height);

		int w = 16 * scale;
		int ix0 = (int) (w * x0);
		int iz0 = (int) (w * z0);

		BufferedImage buf = new BufferedImage(width, height,
				BufferedImage.TYPE_INT_ARGB);

		for (int cx = (int) Math.floor(x0); cx <= (int) Math.ceil(x1); cx++) {
			for (int cz = (int) Math.floor(z0); cz <= (int) Math.ceil(z1); cz++) {
				Position pos = new Position(cx, cz);
				Chunk chunk = getChunk(pos);
				int x0_ = cx * w - ix0;
				int z0_ = cz * w - iz0;
				renderer.render(chunk, g, buf, x0_, z0_, width, height, scale);
			}
		}

		g.drawImage(buf, 0, 0, null);
		
		if (topoOverlay)
			renderTopography(g, x0, z0, x1, z1, scale, width, height);

		for (int cx = (int) Math.floor(x0); cx <= (int) Math.ceil(x1); cx++) {
			for (int cz = (int) Math.floor(z0); cz <= (int) Math.ceil(z1); cz++) {
				Position pos = new Position(cx, cz);
				if (selected.contains(pos)) {
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						Layer.renderSelection(g, cx * w - ix0, cz * w - iz0,
								width, height, scale);
				}
			}
		}
		
		if (loadingChunks()) {
			g.drawImage(clock, width-32, 0, 32, 32, null);
		}
		
		if (hasPlayerLoc()) {
			renderPlayer(g, w * x0, w * z0, width, height, scale,
					renderer == Chunk.surfaceRenderer || playerLocY() == getCurrentLayer());
		}
	}

	private void renderTopography(Graphics g, double x0, double z0, double x1,
			double z1, int scale, int width, int height) {
		int w = 16 * scale;
		int ix0 = (int) (w * x0);
		int iz0 = (int) (w * z0);
		for (int cx = (int) Math.floor(x0); cx <= (int) Math.ceil(x1); cx++) {
			for (int cz = (int) Math.floor(z0); cz <= (int) Math.ceil(z1); cz++) {
				int x0_ = cx * w - ix0;
				int z0_ = cz * w - iz0;
				for (int x = 0; x < 16; ++x) {
					int yp0 = x0_ + x * scale;
					if (yp0 >= height)
						break;
					int yp1 = yp0 + scale;
					if (yp1 < 0)
						continue;
		
					for (int z = 0; z < 16; ++z) {
						int xp0 = width - z0_ - z * scale - scale;
						if (xp0 >= width)
							continue;
						int xp1 = xp0 + scale;
						if (xp1 < 0)
							break;
						
						int v = quadtree.get(cx*16 + x, cz * 16+ z);
						int v1 = quadtree.get(cx*16 + x + 1, cz * 16 + z);
						int v2 = quadtree.get(cx*16 + x, cz * 16 + z + 1);
						if (v != v1) {
							int diff = Math.abs(v1-v);
							diff = Math.min(255, 20+diff*6);
							Color c = new Color(0, 0, 0, diff);
							g.setColor(c);
							g.drawLine(xp0, yp1, xp1, yp1);
						}
						if (v != v2) {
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
		return !loadQueue.isEmpty();
	}

	private synchronized boolean isInLoadQueue(Chunk chunk) {
		return loadQueue.contains(chunk);
	}

	public synchronized Chunk getNextFromLoadQueue()
			throws InterruptedException {
		while (loadQueue.isEmpty())
			wait();

		return loadQueue.remove(0);
	}

	private synchronized Chunk getChunk(Position pos) {
		if (map.containsKey(pos))
			return map.get(pos);
		return loadChunk(pos);
	}

	private synchronized void updateChunk(Position pos) {
		Chunk chunk;
		if (map.containsKey(pos))
			chunk = map.get(pos);
		else
			chunk = loadChunk(pos);
		if (chunk.getLoadedLayer() != getCurrentLayer()) {
			loadQueue.add(chunk);
			notifyAll();
		}
	}

	private synchronized Chunk loadChunk(Position pos) {
		Chunk chunk = new Chunk(pos);
		map.put(pos, chunk);
		return chunk;
	}

	private void loadBitmaps() {

		try {
			GraphicsConfiguration gc = GraphicsEnvironment
					.getLocalGraphicsEnvironment().getDefaultScreenDevice()
					.getDefaultConfiguration();

			URL url = getClass().getResource("/face.png");
			if (url == null) {
				System.err.println("Could not find image file: \"face.png");
				System.exit(1);
			}

			face = ImageIO.read(url);
			
			url = getClass().getResource("/face_t.png");
			if (url == null) {
				System.err.println("Could not find image file: \"face_t.png");
				System.exit(1);
			}

			transparentFace = ImageIO.read(url);
			
			url = getClass().getResource("/clock.png");
			if (url == null) {
				System.err.println("Could not find image file: \"clock.png");
				System.exit(1);
			}

			clock = ImageIO.read(url);
			
			url = getClass().getResource("/load.png");
			if (url == null) {
				System.err.println("Could not find image file: \"load.png");
				System.exit(1);
			}

			load = ImageIO.read(url);

			// load tiles
			url = getClass().getResource("/terrain.png");
			if (url == null) {
				System.err.println("Could not find image file: \"terrain.png");
				System.exit(1);
			}
			BufferedImage source = ImageIO.read(url);

			colors = new Color[256];
			tiles = new Image[256];
			int k = 0;
			for (int i = 0; i < 16; ++i) {
				for (int j = 0; j < 16; ++j) {
					int x0 = j * 16;
					int y0 = i * 16;
					int x1 = x0 + 16;
					int y1 = y0 + 16;
					int ra = 0;
					int ga = 0;
					int ba = 0;
					int aa = 0;
					for (int x = x0; x < x1; ++x) {
						for (int y = y0; y < y1; ++y) {
							int color = source.getRGB(x, y);
							aa += color >>> 24;
							ra += 0xFF & (color >>> 16);
							ga += 0xFF & (color >>> 8);
							ba += 0xFF & color;
						}
					}
					colors[k] = new Color(ra >>> 8, ga >>> 8, ba >>> 8);
					tiles[k] = gc.createCompatibleImage(16, 16,
							Transparency.BITMASK);
					tiles[k++].getGraphics().drawImage(source, 0, 0, 16, 16,
							x0, y0, x1, y1, null);
				}
			}

		} catch (IOException e) {
			e.printStackTrace();
			System.exit(1);
		}

	}

	public synchronized void setUpdated() {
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
			loadQueue.clear();
			//flushChunkCaches();
		}
	}

	private synchronized void loadVisibleChunks(double x0, double z0,
			double x1, double z1, int scale) {
		for (int cx = (int) Math.floor(x0); cx <= (int) Math.ceil(x1); cx++) {
			for (int cz = (int) Math.floor(z0); cz <= (int) Math.ceil(z1); cz++) {
				updateChunk(new Position(cx, cz));
			}
		}
	}

	public synchronized void setView(double x0, double z0, double x1,
			double z1, int scale) {
		if (loader != null)
			loadVisibleChunks(x0, z0, x1, z1, scale);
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
		Position pos = new Position(cx, cz);
		if (selected.contains(pos)) {
			selected.remove(pos);
			setUpdated();
		} else if (map.containsKey(pos)) {
			selected.add(pos);
			setUpdated();
		}
	}

	public synchronized void deleteSelected() {
		if (!selected.isEmpty()) {
			for (Position pos : selected) {
				if (map.containsKey(pos))
					map.get(pos).delete(getDataPath());
			}
			selected.clear();
			setUpdated();
		}
	}

	private synchronized String getDataPath() {
		return currentDimension == 0 ? worldPath : worldPath+"/DIM"+currentDimension;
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
		Position pos = new Position(cx, cz);
		if (map.containsKey(pos)) {
			map.get(pos).getBlockInfo(cx1, cz1, getCurrentLayer(), getDataPath());
		}
	}

	public synchronized void selectChunks(int cx0, int cz0, int cx1, int cz1) {
		for (int cx = cx0; cx <= cx1; ++cx) {
			for (int cz = cz0; cz <= cz1; ++cz) {
				Position pos = new Position(cx, cz);
				if (!selected.contains(pos) && map.containsKey(pos)) {
					selected.add(pos);
					setUpdated();
				}
			}
		}
	}

	public void clearSelected() {
		if (!selected.isEmpty()) {
			selected.clear();
			setUpdated();
		}
	}

	public Quadtree quadtree() {
		return quadtree;
	}

	public synchronized void setTopographicalOverlay(boolean value) {
		topoOverlay = value;
	}
}

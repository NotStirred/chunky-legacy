package se.llbit.chunky.world;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.imageio.ImageIO;

public class World {

	public Image[] tiles;
	public Color[] colors;
	private HashMap<Position, Chunk> map = new HashMap<Position, Chunk>();
	private WorldLoader loader;
	private List<Chunk> loadQueue = new ArrayList<Chunk>();
	private boolean updated = false;
	private int currentLayer = 64;
	private int x0 = 0;
	private int z0 = 0;
	private int x1 = 0;
	private int z1 = 0;
	private int scale = 16;

	public World() {
		loadBitmaps();
	}
	
	public void loadWorld(String path) {
		if (loader != null) {
			loader.interrupt();
		}
		
		loader = new WorldLoader(this, path);
		loader.start();
		map.clear();
		loadQueue.clear();
	}
	

	private void renderEmpty(Graphics g, int width, int height) {
		g.clearRect(0, 0, width, height);
		g.setFont(new Font("Sans serif", Font.BOLD, 11));
		g.setColor(Color.black);
		g.drawString("no world loaded", 20, 20);
	}

	public void renderTiles(Graphics g, int x0,
			int z0, int x1, int z1, int width, int height) {
		
		if (loader == null) {
			renderEmpty(g, width, height);
			return;
		}
		
		int cw = scale*16;
		
		int cx0 = x0 / cw;
		if (x0 < 0)
			cx0 = (x0 - cw - 1) / cw;
		int cz0 = z0 / cw;
		if (z0 < 0)
			cz0 = (z0 - cw - 1) / cw;
		int cx1 = x1 / cw;
		if (x1 < 0)
			cx1 = (x1 - cw - 1) / cw;
		int cz1 = z1 / cw;
		if (z1 < 0)
			cz1 = (z1 - cw - 1) / cw;
		for (int cx = cx0; cx <= cx1; cx++) {

			for (int cz = cz0; cz <= cz1; cz++) {
				Position pos = new Position(cx, cz);
				getChunk(pos).renderTileLayer(g, this, currentLayer(), cx * cw - x0,
						cz * cw - z0, width, height, getScale());
			}
		}

	}
	
	public void renderColors(Graphics g, int x0,
			int z0, int x1, int z1, int width, int height) {
		
		if (loader == null) {
			renderEmpty(g, width, height);
			return;
		}
		
		int cw = scale*16;
		
		int cx0 = x0 / cw;
		if (x0 < 0)
			cx0 = (x0 - cw - 1) / cw;
		int cz0 = z0 / cw;
		if (z0 < 0)
			cz0 = (z0 - cw - 1) / cw;
		int cx1 = x1 / cw;
		if (x1 < 0)
			cx1 = (x1 - cw - 1) / cw;
		int cz1 = z1 / cw;
		if (z1 < 0)
			cz1 = (z1 - cw - 1) / cw;
		for (int cx = cx0; cx <= cx1; cx++) {

			for (int cz = cz0; cz <= cz1; cz++) {
				Position pos = new Position(cx, cz);
				getChunk(pos).renderColorLayer(g, this, currentLayer(), cx * cw - x0,
						cz * cw - z0, width, height, getScale());
			}
		}

	}
	
	public void renderPixels(Graphics g, int x0,
			int z0, int x1, int z1, int width, int height) {
		
		if (loader == null) {
			renderEmpty(g, width, height);
			return;
		}
		
		BufferedImage buf = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		
		int cx0 = x0 / 16;
		if (x0 < 0)
			cx0 = (x0 - 15) / 16;
		int cz0 = z0 / 16;
		if (z0 < 0)
			cz0 = (z0 - 15) / 16;
		int cx1 = x1 / 16;
		if (x1 < 0)
			cx1 = (x1 - 15) / 16;
		int cz1 = z1 / 16;
		if (z1 < 0)
			cz1 = (z1 - 15) / 16;
		for (int cx = cx0; cx <= cx1; cx++) {
			for (int cz = cz0; cz <= cz1; cz++) {
				Position pos = new Position(cx, cz);
				getChunk(pos).renderPixelLayer(buf, this, currentLayer(), cx * 16- x0,
						cz * 16 - z0, width, height);
			}
		}
		
		g.clearRect(0, 0, width, height);
		g.drawImage(buf, 0, 0, null);

	}
	
	public void renderMap(Graphics g, int x0,
			int z0, int x1, int z1, int width, int height) {
		
		if (loader == null) {
			renderEmpty(g, width, height);
			return;
		}
		
		BufferedImage buf = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		
		int cx0 = x0 / 16;
		if (x0 < 0)
			cx0 = (x0 - 15) / 16;
		int cz0 = z0 / 16;
		if (z0 < 0)
			cz0 = (z0 - 15) / 16;
		int cx1 = x1 / 16;
		if (x1 < 0)
			cx1 = (x1 - 15) / 16;
		int cz1 = z1 / 16;
		if (z1 < 0)
			cz1 = (z1 - 15) / 16;
		for (int cx = cx0; cx <= cx1; cx++) {
			for (int cz = cz0; cz <= cz1; cz++) {
				Position pos = new Position(cx, cz);
				getChunk(pos).renderMap(buf, this, cx * 16- x0,	cz * 16 - z0, width, height);
			}
		}
		
		g.clearRect(0, 0, width, height);
		g.drawImage(buf, 0, 0, null);

	}
	
	public synchronized Chunk getNextFromLoadQueue() throws InterruptedException {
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
		if (chunk.getLoadedLayer() != currentLayer()) {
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

		URL url = getClass().getResource("/terrain.png");
		if (url == null) {
			System.err.println("Could not find image file: \"terrain.png");
			System.exit(1);
		}
	
		try {
			BufferedImage source = ImageIO.read(url);

			GraphicsConfiguration gc = GraphicsEnvironment
					.getLocalGraphicsEnvironment().getDefaultScreenDevice()
					.getDefaultConfiguration();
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
					colors[k] = new Color(ra >>> 8, ga >>> 8, ba >>> 8,
							aa >>> 8);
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
		updated  = true;
	}
	
	public synchronized boolean updated() {
		boolean res = updated;
		updated = false;
		return res;
	}
	
	public synchronized void setCurrentLayer(int layer) {
		if (layer != currentLayer) {
			currentLayer = layer;
			flushChunkCaches();
			loadVisibleChunks();
		}
	}

	private synchronized void loadVisibleChunks() {
		int cw = 16*scale;
		int cx0 = x0 / cw;
		if (x0 < 0)
			cx0 = (x0 - cw - 1) / cw;
		int cz0 = z0 / cw;
		if (z0 < 0)
			cz0 = (z0 - cw - 1) / cw;
		int cx1 = x1 / cw;
		if (x1 < 0)
			cx1 = (x1 - cw - 1) / cw;
		int cz1 = z1 / cw;
		if (z1 < 0)
			cz1 = (z1 - cw - 1) / cw;
		for (int cx = cx0; cx <= cx1; cx++) {
			for (int cz = cz0; cz <= cz1; cz++) {
				updateChunk(new Position(cx, cz));
			}
		}
	}

	private synchronized void flushChunkCaches() {
		loadQueue.clear();
		for (Chunk chunk: map.values()) {
			chunk.flushCache();
		}
	}
	
	public synchronized void setView(int x0, int y0, int x1, int y1, int scale) {
		this.x0 = x0;
		this.z0 = y0;
		this.x1 = x1;
		this.z1 = y1;
		this.scale  = scale;
		
		if (loader != null)
			loadVisibleChunks();
	}
	
	public synchronized int getX0() {
		return x0;
	}
	
	public synchronized int getX1() {
		return x1;
	}
	
	public synchronized int getZ0() {
		return z0;
	}
	
	public synchronized int getZ1() {
		return z1;
	}
	
	public synchronized int getScale() {
		return scale;
	}

	public synchronized int currentLayer() {
		return currentLayer;
	}
}

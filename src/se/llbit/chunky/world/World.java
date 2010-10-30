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
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.GZIPInputStream;

import javax.imageio.ImageIO;

import se.llbit.nbt.AnyTag;
import se.llbit.nbt.ListTag;
import se.llbit.nbt.NamedTag;

public class World {

	public Image[] tiles;
	public Color[] colors;
	private HashMap<Position, Chunk> map = new HashMap<Position, Chunk>();
	private Set<Position> selected = new HashSet<Position>();
	private WorldLoader loader;
	private List<Chunk> loadQueue = new ArrayList<Chunk>();
	private boolean updated = false;
	private int currentLayer = 63;
	private String path;
	private boolean playerLoc = false;
	private double playerX;
	private double playerY;
	private double playerZ;
	private Image face;

	public World() {
		loadBitmaps();
	}
	
	public void loadWorld(String path) {
		if (loader != null) {
			loader.interrupt();
		}
		
		this.path = path;
		loader = new WorldLoader(this, path);
		loader.start();
		map.clear();
		selected.clear();
		loadQueue.clear();
		
		loadPlayerPos();
	}
	

	/**
	 * Attempt to load player pos. This should not be fatal if it fails.
	 * 
	 */
	private void loadPlayerPos() {
		playerLoc = false;
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(path+"/level.dat")));
			AnyTag tag = NamedTag.read(in);
			AnyTag posList = tag.unpack().get("Data").get("Player").get("Pos");
			if (posList instanceof ListTag) {
				playerX = posList.get(0).doubleValue();
				playerY = posList.get(1).doubleValue();
				playerZ = posList.get(2).doubleValue();
				playerLoc = true;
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

	public void renderLayer(Graphics g, double x0,
			double z0, double x1, double z1, int scale, int width, int height) {
		
		if (loader == null) {
			renderEmpty(g, width, height);
			return;
		}
		
		g.clearRect(0, 0, width, height);

		int w = 16 * scale;
		int ix0 = (int) (w * x0);
		int iz0 = (int) (w * z0);
		if (scale == 1) {

			// render pixels
			BufferedImage buf = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
			for (int cx = (int)Math.floor(x0); cx < (int)Math.ceil(x1); cx++) {
				for (int cz = (int)Math.floor(z0); cz < (int)Math.ceil(z1); cz++) {
					Position pos = new Position(cx, cz);
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						chunk.renderPixelLayer(buf, this, currentLayer(),
								cx*w - ix0, cz*w - iz0, width, height);
				}
			}
			g.drawImage(buf, 0, 0, null);

		} else if (scale < 12) {
			
			// render colors
			for (int cx = (int)Math.floor(x0); cx <= (int)Math.ceil(x1); cx++) {
				for (int cz = (int)Math.floor(z0); cz <= (int)Math.ceil(z1); cz++) {
					Position pos = new Position(cx, cz);
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						chunk.renderColorLayer(g, this, currentLayer(), cx*w - ix0,
							cz*w - iz0, width, height, scale);
				}
			}

		} else {

			// render tiles
			for (int cx = (int)Math.floor(x0); cx <= (int)Math.ceil(x1); cx++) {
				for (int cz = (int)Math.floor(z0); cz <= (int)Math.ceil(z1); cz++) {
					Position pos = new Position(cx, cz);
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						chunk.renderTileLayer(g, this, currentLayer(), cx*w - ix0,
							cz*w - iz0, width, height, scale);
				}
			}
		}
		
		for (int cx = (int)Math.floor(x0); cx <= (int)Math.ceil(x1); cx++) {
			for (int cz = (int)Math.floor(z0); cz <= (int)Math.ceil(z1); cz++) {
				Position pos = new Position(cx, cz);
				if (selected.contains(pos)) {
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						Layer.renderSelection(g, cx*w - ix0, cz*w - iz0, width, height, scale);
				}
			}
		}
		
		if (playerLoc && (int)(playerY-0.5) == currentLayer()) {
			renderPlayer(g, ix0, iz0, width, height, scale);
		}

	}
	
	private synchronized boolean isInLoadQueue(Chunk chunk) {
		return loadQueue.contains(chunk);
	}

	public void renderSurface(Graphics g, double x0, double z0, double x1, double z1, int scale,
			int width, int height) {
		
		if (loader == null) {
			renderEmpty(g, width, height);
			return;
		}
		
		g.clearRect(0, 0, width, height);
		
		int w = 16 * scale;
		int ix0 = (int) (w * x0);
		int iz0 = (int) (w * z0);
		if (scale == 1) {

			// render pixels
			BufferedImage buf = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
			for (int cx = (int)Math.floor(x0); cx < (int)Math.ceil(x1); cx++) {
				for (int cz = (int)Math.floor(z0); cz < (int)Math.ceil(z1); cz++) {
					Position pos = new Position(cx, cz);
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						chunk.renderPixelSurface(buf, this,
							cx*w - ix0, cz*w - iz0, width, height);
				}
			}
			g.drawImage(buf, 0, 0, null);

		} else if (scale < 12) {
			
			// render colors
			for (int cx = (int)Math.floor(x0); cx <= (int)Math.ceil(x1); cx++) {
				for (int cz = (int)Math.floor(z0); cz <= (int)Math.ceil(z1); cz++) {
					Position pos = new Position(cx, cz);
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						chunk.renderColorSurface(g, this, cx*w - ix0,
							cz*w - iz0, width, height, scale);
				}
			}

		} else {

			// render tiles
			for (int cx = (int)Math.floor(x0); cx <= (int)Math.ceil(x1); cx++) {
				for (int cz = (int)Math.floor(z0); cz <= (int)Math.ceil(z1); cz++) {
					Position pos = new Position(cx, cz);
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						chunk.renderTileSurface(g, this, cx*w - ix0,
							cz*w - iz0, width, height, scale);
				}
			}
		}
		
		for (int cx = (int)Math.floor(x0); cx <= (int)Math.ceil(x1); cx++) {
			for (int cz = (int)Math.floor(z0); cz <= (int)Math.ceil(z1); cz++) {
				Position pos = new Position(cx, cz);
				if (selected.contains(pos)) {
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						Layer.renderSelection(g, cx*w - ix0, cz*w - iz0, width, height, scale);
				}
			}
		}
		
		if (playerLoc) {
			renderPlayer(g, ix0, iz0, width, height, scale);
		}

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

	
		try {
			GraphicsConfiguration gc = GraphicsEnvironment
					.getLocalGraphicsEnvironment().getDefaultScreenDevice()
					.getDefaultConfiguration();
			
			URL url = getClass().getResource("/face.png");
			if (url == null) {
				System.err.println("Could not find image file: \"terrain.png");
				System.exit(1);
			}
			
			face = ImageIO.read(url);
			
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
		}
	}

	private synchronized void loadVisibleChunks(double x0, double z0, double x1, double z1, int scale) {
		for (int cx = (int)Math.floor(x0); cx <= (int)Math.ceil(x1); cx++) {
			for (int cz = (int)Math.floor(z0); cz <= (int)Math.ceil(z1); cz++) {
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
	
	public synchronized void setView(double x0, double z0, double x1, double z1, int scale) {
		if (loader != null)
			loadVisibleChunks(x0, z0, x1, z1, scale);
	}
	
	public synchronized int currentLayer() {
		return currentLayer;
	}

	public synchronized int getCurrentLayer() {
		return currentLayer;
	}

	public void renderCaves(Graphics g, double x0, double z0, double x1, double z1, int scale,
			int width, int height) {

		if (loader == null) {
			renderEmpty(g, width, height);
			return;
		}
		
		g.clearRect(0, 0, width, height);
		
		int w = 16 * scale;
		int ix0 = (int) (w * x0);
		int iz0 = (int) (w * z0);
		if (scale == 1) {

			// render pixels
			BufferedImage buf = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
			for (int cx = (int)Math.floor(x0); cx < (int)Math.ceil(x1); cx++) {
				for (int cz = (int)Math.floor(z0); cz < (int)Math.ceil(z1); cz++) {
					Position pos = new Position(cx, cz);
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						chunk.renderPixelCaves(buf, this,
							cx*w - ix0, cz*w - iz0, width, height);
				}
			}
			g.drawImage(buf, 0, 0, null);

		} else if (scale < 12) {
			
			// render colors
			for (int cx = (int)Math.floor(x0); cx <= (int)Math.ceil(x1); cx++) {
				for (int cz = (int)Math.floor(z0); cz <= (int)Math.ceil(z1); cz++) {
					Position pos = new Position(cx, cz);
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						chunk.renderColorCaves(g, this, cx*w - ix0,
							cz*w - iz0, width, height, scale);
				}
			}

		} else {

			// render tiles
			for (int cx = (int)Math.floor(x0); cx <= (int)Math.ceil(x1); cx++) {
				for (int cz = (int)Math.floor(z0); cz <= (int)Math.ceil(z1); cz++) {
					Position pos = new Position(cx, cz);
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						chunk.renderTileCaves(g, this, cx*w - ix0,
							cz*w - iz0, width, height, scale);
				}
			}
		}
		
		for (int cx = (int)Math.floor(x0); cx <= (int)Math.ceil(x1); cx++) {
			for (int cz = (int)Math.floor(z0); cz <= (int)Math.ceil(z1); cz++) {
				Position pos = new Position(cx, cz);
				if (selected.contains(pos)) {
					Chunk chunk = getChunk(pos);
					if (!isInLoadQueue(chunk))
						Layer.renderSelection(g, cx*w - ix0, cz*w - iz0, width, height, scale);
				}
			}
		}
		
		if (playerLoc) {
			renderPlayer(g, ix0, iz0, width, height, scale);
		}
	}

	private void renderPlayer(Graphics g, int ix0, int iz0, int width, int height, int scale) {
		int ppx = (int)(width - ((playerZ-0.5)*scale - iz0));
		int ppy = (int)((playerX-0.5)*scale - ix0);
		int pw = Math.max(8, Math.min(16, scale*2));
		g.drawImage(face, ppx, ppy, ppx+pw, ppy+pw, 0, 0, 8, 8, null);	
	}

	public synchronized void selectChunk(double x, double z) {
		int cx = (int)Math.floor(x);
		int cz = (int)Math.floor(z);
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
			for (Position pos: selected) {
				if (map.containsKey(pos))
					map.get(pos).flushAll();
				new File(path+pos.getPosPathPart()).delete();
			}
			selected.clear();
			setUpdated();
		}
	}
}

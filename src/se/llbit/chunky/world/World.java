package se.llbit.chunky.world;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;

import javax.imageio.ImageIO;

import se.llbit.chunky.main.Chunky;
import se.llbit.chunky.octree.Octree;

public class World {

	public Image[] tiles;
	public Color[] colors;
	private String worldPath;
	private Set<Position> loaded = new HashSet<Position>();
	public Octree octree = new Octree();

	public World(String path) {
		worldPath = path;
		loadBitmaps();
	}

	public void renderTileLayer(Graphics g, int layer, int x0,
			int z0, int x1, int z1, int width, int height) {
		int cx0 = x0 / 256;
		if (x0 < 0)
			cx0 = (x0 - 255) / 256;
		int cz0 = z0 / 256;
		if (z0 < 0)
			cz0 = (z0 - 255) / 256;
		int cx1 = x1 / 256;
		if (x1 < 0)
			cx1 = (x1 - 255) / 256;
		int cz1 = z1 / 256;
		if (z1 < 0)
			cz1 = (z1 - 255) / 256;
		for (int cx = cx0; cx <= cx1; cx++) {

			for (int cz = cz0; cz <= cz1; cz++) {
				Position pos = new Position(cx, cz);
				loadChunk(pos);
				//getChunk(pos).renderTileLayer(g, this, layer, cx * 256 - x0,
				//		cz * 256 - z0, width, height);
			}
		}

	}
	
	public void renderColorLayer(Graphics g, int layer, int x0,
			int z0, int x1, int z1, int width, int height) {
		int cx0 = x0 / 256;
		if (x0 < 0)
			cx0 = (x0 - 255) / 256;
		int cz0 = z0 / 256;
		if (z0 < 0)
			cz0 = (z0 - 255) / 256;
		int cx1 = x1 / 256;
		if (x1 < 0)
			cx1 = (x1 - 255) / 256;
		int cz1 = z1 / 256;
		if (z1 < 0)
			cz1 = (z1 - 255) / 256;
		for (int cx = cx0; cx <= cx1; cx++) {

			for (int cz = cz0; cz <= cz1; cz++) {
				Position pos = new Position(cx, cz);
				loadChunk(pos);
				//getChunk(pos).renderColorLayer(g, this, layer, cx * 256 - x0,
				//		cz * 256 - z0, width, height);
			}
		}
		
		Octree node = octree;
		g.clearRect(0, 0, width, height);
		for (int x = cx0<<4; x < (cx1+1)<<4; ++x) {
			for (int z = cz0<<4; z < (cz1+1)<<4; ++z) {
				node = node.find(x, layer, z);
				int index = Chunky.terrainmap[node.type];
				if (index >= 0) {
					g.setColor(colors[index]);
					g.fillRect((node.x0<<4)-x0, (node.z0<<4)-z0, 1<<(node.level+4), 1<<(node.level+4));
				}
				g.setColor(Color.black);
				g.drawRect((node.x0<<4)-x0, (node.z0<<4)-z0, 1<<(node.level+4), 1<<(node.level+4));
			}
		}

	}
	
	public void renderPixelLayer(Graphics g, int layer, int x0,
			int z0, int x1, int z1, int width, int height) {
		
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
				loadChunk(pos);
				//getChunk(pos).renderPixelLayer(buf, this, layer, cx * 16- x0,
				//		cz * 16 - z0, width, height);
			}
		}
		
		Octree node = octree;
		g.clearRect(0, 0, width, height);
		for (int x = x0; x < x1; ++x) {
			for (int z = z0; z < z1; ++z) {
				node = node.find(x, layer, z);
				int index = Chunky.terrainmap[node.type];
				if (index >= 0) {
					g.setColor(colors[index]);
					g.fillRect((node.x0-x0)<<4, (node.z0-z0)<<4, 1<<(node.level+4), 1<<(node.level+4));
					g.setColor(Color.black);
					g.drawRect((node.x0-x0)<<4, (node.z0-z0)<<4, 1<<(node.level+4), 1<<(node.level+4));
				}
			}
		}

	}

	private void loadChunk(Position pos) {
		if (loaded.contains(pos))
			return;
		Chunk.loadChunk(this, worldPath+pos.getPosPathPart(), pos.x*16, pos.z*16);
		loaded.add(pos);
		System.out.println("chunks loaded: "+loaded.size());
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
}

package se.llbit.chunky.world;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

import javax.imageio.ImageIO;

public class World {

	private Image[] terrain;
	private Color[] colors;
	String worldPath;
	HashMap<Position, Chunk> map = new HashMap<Position, Chunk>();

	public void load(String path) {
		worldPath = path;
	}

	public void renderLayer(Graphics g, int layer, int x0,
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
				getChunk(pos).renderLayer(g, terrain, layer, cx * 256 - x0,
						cz * 256 - z0, width, height);
			}
		}

	}

	private Chunk getChunk(Position pos) {
		if (map.containsKey(pos))
			return map.get(pos);
		return loadChunk(pos);
	}

	private Chunk loadChunk(Position pos) {
		Chunk chunk = new Chunk(worldPath + pos.getPosPathPart());
		map.put(pos, chunk);
		return chunk;
	}

	public void loadBitmaps() {

		BufferedImage source = null;
		try {
			URL url = new File("terrain.png").toURI().toURL();
			source = ImageIO.read(url);
		} catch (IOException e) {
			try {
				URL url = getClass().getClassLoader()
						.getResource("terrain.png");
				source = ImageIO.read(url);
			} catch (IOException e1) {
				e1.printStackTrace();
				System.exit(1);
			}
		}

		GraphicsConfiguration gc = GraphicsEnvironment
				.getLocalGraphicsEnvironment().getDefaultScreenDevice()
				.getDefaultConfiguration();
		colors = new Color[256];
		terrain = new Image[256];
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
				colors[i] = new Color(ra >>> 8, ga >>> 8, ba >>> 8, aa >>> 8);
				terrain[k] = gc.createCompatibleImage(16, 16,
						Transparency.BITMASK);
				terrain[k++].getGraphics().drawImage(source, 0, 0, 16, 16, x0,
						y0, x1, y1, null);
			}
		}

	}
}

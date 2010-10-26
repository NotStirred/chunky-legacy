package se.llbit.chunky.world;

import java.awt.Graphics;
import java.awt.Image;
import java.util.HashMap;

public class World {

	String worldPath;
	HashMap<Position, Chunk> map = new HashMap<Position, Chunk>();

	public void load(String path) {
		worldPath = path;
	}

	public void renderLayer(Graphics g, Image[] terrain, int layer, int x0,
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
}

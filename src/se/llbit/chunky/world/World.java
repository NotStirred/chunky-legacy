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

	public void renderLayer(Graphics g, Image[] terrain, int layer, int x0, int z0, int x1, int z1) {
		int cx = x0/256;
		if (x0 < 0)
			cx = (x0-255)/256;
		for (int x = x0; x < x1; x += 256, cx++) {
			int cz = z0/256;
			if (z0 < 0)
				cz = (z0-255)/256;
			for (int z = z0; z < z1; z += 256, cz++) {
				Position pos = new Position(cx, cz);
				getChunk(pos).renderLayer(g, terrain, layer, cx*256-x0, cz*256-z0);
			}
		}

	}

	private Chunk getChunk(Position pos) {
		if (map.containsKey(pos))
			return map.get(pos);
		return loadChunk(pos);
	}

	private Chunk loadChunk(Position pos) {
		Chunk chunk = new Chunk(worldPath+pos.getPosPathPart());
		map.put(pos, chunk);
		return chunk;
	}
}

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

	public void renderLayer(Graphics g, Image[] terrain, int layer, int x0, int z0, int width, int height) {
		for (int x = x0; x < x0 + width; ++x) {
			for (int z = z0; z < z0 + height; ++z) {
				Position pos = new Position(x, z);
				getChunk(pos).renderLayer(g, terrain, layer, x * 256, z * 256);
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

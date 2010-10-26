package se.llbit.chunky.world;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import se.llbit.chunky.main.Chunky;
import se.llbit.chunky.nbt.AnyTag;
import se.llbit.chunky.nbt.NamedTag;

public class Chunk {
	boolean loaded = false;
	byte[] blocks;

	public Chunk(String path) {
		try {
			DataInputStream in = new DataInputStream(new GZIPInputStream(
					new FileInputStream(path)));
			AnyTag tag = NamedTag.read(in);
			Object blocks = tag.unpack().get("Level").get("Blocks").payload();
			if (blocks instanceof byte[]) {
				this.blocks = (byte[]) blocks;
				loaded = true;
			}
		} catch (FileNotFoundException e) {
			System.err.println("could not find chunk " + path);
		} catch (IOException e) {
		}
	}

	public void renderLayer(Graphics g, Image[] tiles, int layer, int x0,
			int z0, int width, int height) {
		g.clearRect(Math.max(0, x0), Math.max(0, z0),
				Math.min(width, x0 + 256), Math.min(height, z0 + 256));

		if (!loaded)
			return;

		int y = layer;
		for (int x = 0; x < 16; ++x) {
			for (int z = 0; z < 16; ++z) {
				byte block = blocks[y + (z * 128 + (x * 128 * 16))];
				int terrainIndex = Chunky.terrainmap[(int) block & 0xFF];
				if (terrainIndex < 0)
					continue;
				int xp = x0+x*16;
				int yp = z0+z*16;
				g.drawImage(tiles[terrainIndex], xp, yp, null);
			}
		}
	}

}

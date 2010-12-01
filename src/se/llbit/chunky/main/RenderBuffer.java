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
package se.llbit.chunky.main;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import se.llbit.chunky.world.Chunk;
import se.llbit.chunky.world.Chunk.Renderer;
import se.llbit.chunky.world.ChunkPosition;
import se.llbit.chunky.world.ChunkView;

/**
 * Chunks have three rendering states:
 * 1. visible
 * 2. updated
 * 3. hidden
 * 
 * A visible chunk is any chunk that has been rendered in the
 * current render buffer. A hidden chunk is not part of the
 * area covered by the render buffer. An updated chunk is
 * any chunk which is visible but has either been updated through
 * the WorldLoader or because the previous state of the render buffer
 * included less of the chunk than the current state.
 * 
 * Currently the updated chunk state is not implemented.
 * 
 * @author Jesper
 *
 */
public class RenderBuffer {
	
	private BufferedImage buffer;
	private int buffW;
	private int buffH;
	private int buffScale;
	private Chunk.Renderer buffMode;
	private int buffLayer;
	private ChunkView view = new ChunkView();
	private Set<ChunkPosition> buffered = new HashSet<ChunkPosition>();
	
	public RenderBuffer() {
		buffer = null;
		buffW = buffH = 0;
	}
	
	public void flushCache() {
		buffer = null;
		buffered.clear();
	}
	
	public void setView(double x0, double z0, double x1, double z1, int width, int height, int scale,
			Renderer renderer, int layer) {
		BufferedImage prev = buffer;
		buffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		if (prev != null && scale == buffScale && buffMode == renderer &&
				(buffMode != Chunk.layerRenderer || buffLayer == layer)) {
			int ix0 = (int) (scale * view.x0) - (int) (scale * x0);
			int iz0 = (int) (scale * view.z0) - (int) (scale * z0);
			flushHidden();
			Graphics g = buffer.getGraphics();
			g.drawImage(prev, -iz0, ix0, null);
		} else {
			buffered.clear();
		}
		view.set(x0, z0, x1, z1);
		buffW = width;
		buffH = height;
		buffScale = scale;
		buffMode = renderer;
		buffLayer = layer;
	}
	
	private void flushHidden() {
		Iterator<ChunkPosition> iter = buffered.iterator();
		while (iter.hasNext()) {
			ChunkPosition next = iter.next();
			if (!isVisible(next))
				iter.remove();
		}
	}

	public boolean isBuffered(ChunkPosition chunk) {
		return buffered.contains(chunk);
	}
	
	public void setBuffered(ChunkPosition chunk) {
		if (isVisible(chunk))
			buffered.add(chunk);
	}
	
	private boolean isVisible(ChunkPosition chunk) {
		int cx = chunk.x;
		int cz = chunk.z;
		return cx >= view.x0 && cx+1 <= view.x1 &&
			cz >= view.z0 && cz+1 <= view.z1;
	}

	public void renderBuffered(Graphics g) {
		if (buffer != null)
			g.drawImage(buffer, 0, 0, null);
	}

	public Graphics getGraphics() {
		return buffer.getGraphics();
	}

	public int getWidth() {
		return buffW;
	}

	public int getHeight() {
		return buffH;
	}
	
	public int getScale() {
		return buffScale;
	}

	public double getX0() {
		return view.x0;
	}

	public double getZ0() {
		return view.z0;
	}

	public double getX1() {
		return view.x1;
	}

	public double getZ1() {
		return view.z1;
	}

	public BufferedImage getBuffer() {
		return buffer;
	}

	public void setRGB(int xp, int yp, int rgb) {
		buffer.setRGB(xp, yp, rgb);
	}

	public int getRGB(int x, int y) {
		return buffer.getRGB(x, y);
	}

	public ChunkView getView() {
		return view;
	}

}

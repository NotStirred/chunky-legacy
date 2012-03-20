/* Copyright (c) 2010 Jesper Öqvist <jesper@llbit.se>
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

import java.awt.Color;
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
 * Keeps a buffered image of rendered chunks. Only re-render chunks when
 * they are not buffered.
 * 
 * @author Jesper
 *
 */
public class RenderBuffer {
	
	private BufferedImage buffer;
	private int buffW;
	private int buffH;
	private Chunk.Renderer buffMode;
	private int buffLayer;
	private ChunkView view;
	private Set<ChunkPosition> buffered = new HashSet<ChunkPosition>();
	private int x_offset = 0;
	private int y_offset = 0;
	private int width;
	private int height;
	
	public RenderBuffer(ChunkView view) {
		this.view = view;
		buffW = (int) (view.scale * 16 * (view.iz1 - view.iz0 + 1));
		buffH = (int) (view.scale * 16 * (view.ix1 - view.ix0 + 1));
		buffer = new BufferedImage(buffW, buffH,
				BufferedImage.TYPE_INT_ARGB);
	}
	
	public void flushCache() {
		buffer.getGraphics().setColor(Color.white);
		buffer.getGraphics().fillRect(0, 0, buffW, buffH);
		buffered.clear();
	}
	
	public synchronized void setView(ChunkView newView, int width,
			int height, Renderer renderer, int layer) {
		
		this.width = width;
		this.height = height;
		
		boolean bufferedMode = buffMode == renderer
				&& (buffMode != Chunk.layerRenderer || buffLayer == layer);
		
		if (!newView.equals(view) || !bufferedMode) {
			
			BufferedImage prev = buffer;
			buffW = (int) (newView.scale * (newView.iz1 - newView.iz0 + 1));
			buffH = (int) (newView.scale * (newView.ix1 - newView.ix0 + 1));
			buffer = new BufferedImage(buffW, buffH,
					BufferedImage.TYPE_INT_ARGB);

			int ix0 = newView.scale * (view.ix0 - newView.ix0);
			int iz0 = newView.scale * (view.iz1 - newView.iz1);

			if (newView.scale != view.scale)
				buffer.getGraphics().drawImage(prev, -iz0, ix0,
						(int) (newView.scale * (view.iz1 - view.iz0 + 1)),
						(int) (newView.scale * (view.ix1 - view.ix0 + 1)), null);
			else
				buffer.getGraphics().drawImage(prev, -iz0, ix0, null);
			
			flushHidden(newView);
			
			if (bufferedMode && view.scale == newView.scale) {
				
				flushHidden(newView);
				
			} else {
				
				buffered.clear();
			}
		}
		
		buffMode = renderer;
		buffLayer = layer;
		
		view = newView;
		x_offset = - (int) (view.scale * (view.iz1 - view.z1));
		y_offset = (int) (view.scale * (view.ix0 - view.x0));
	}
	
	private void flushHidden(ChunkView view) {
		Iterator<ChunkPosition> iter = buffered.iterator();
		while (iter.hasNext()) {
			ChunkPosition next = iter.next();
			if (!view.isVisible(next))
				iter.remove();
		}
	}

	public synchronized boolean isBuffered(ChunkPosition chunk) {
		return buffered.contains(chunk);
	}
	
	public synchronized void setBuffered(ChunkPosition chunk) {
		if (view.isVisible(chunk))
			buffered.add(chunk);
	}
	
	public synchronized void renderBuffered(Graphics g) {
		if (buffer != null)
			g.drawImage(buffer, x_offset, y_offset, null);
	}

	public synchronized Graphics getGraphics() {
		return buffer.getGraphics();
	}

	public synchronized int getInnerWidth() {
		return width;
	}

	public synchronized int getInnerHeight() {
		return height;
	}
	
	public synchronized int getWidth() {
		return buffW;
	}

	public synchronized int getHeight() {
		return buffH;
	}
	
	public synchronized int getScale() {
		return view.scale;
	}

	public synchronized int getX0() {
		return view.ix0;
	}

	public synchronized int getZ0() {
		return view.iz0;
	}

	public synchronized int getX1() {
		return view.ix1;
	}

	public synchronized int getZ1() {
		return view.iz1;
	}

	public synchronized void setRGB(int xp, int yp, int rgb) {
		buffer.setRGB(xp, yp, rgb);
	}

	public synchronized int getRGB(int x, int y) {
		return buffer.getRGB(x, y);
	}

	public ChunkView getView() {
		return view;
	}

}

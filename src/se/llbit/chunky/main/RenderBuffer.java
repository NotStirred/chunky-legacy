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

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import se.llbit.chunky.world.Rect;

/**
 * @author Jesper
 *
 */
public class RenderBuffer {
	
	private BufferedImage buffer;
	private int buffW;
	private int buffH;
	private int buffScale;
	private int buffMode;
	private int buffLayer;
	private double wx0;
	private double wx1;
	private double wz0;
	private double wz1;
	private Rect buffered = new Rect(0, 0, 0, 0);
	
	public RenderBuffer() {
		buffer = null;
		buffW = buffH = 0;
	}
	
	public void flushCache() {
		buffer = null;
		buffered = new Rect(0, 0, 0, 0);
	}
	
	public void setView(double x0, double z0, double x1, double z1, int width, int height, int scale,
			int mode, int layer) {
		BufferedImage prev = buffer;
		buffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		if (prev != null && scale == buffScale && buffMode == mode &&
				(buffMode != Chunky.RENDER_LAYER || buffLayer == layer)) {
			buffered = new Rect(wx0, wz0, wx1, wz1);
			int w = 16 * scale;
			int ix0 = (int) (w * wx0) - (int) (w * x0);
			int iz0 = (int) (w * wz0) - (int) (w * z0);
			Graphics g = buffer.getGraphics();
			g.drawImage(prev, -iz0, ix0, null);
		} else {
			buffered = new Rect(0, 0, 0, 0);
		}
		wx0 = x0;
		wz0 = z0;
		wx1 = x1;
		wz1 = z1;
		buffW = width;
		buffH = height;
		buffScale = scale;
		buffMode = mode;
		buffLayer = layer;
	}
	
	public boolean isBuffered(Rect area) {
		return buffered.contains(area);
	}
	
	public void renderBuffered(Graphics g) {
		if (buffer == null)
			return;
		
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
		return wx0;
	}

	public double getZ0() {
		return wz0;
	}

	public double getX1() {
		return wx1;
	}

	public double getZ1() {
		return wz1;
	}

}

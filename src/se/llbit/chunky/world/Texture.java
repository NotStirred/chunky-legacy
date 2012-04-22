/* Copyright (c) 2012 Jesper Öqvist <jesper@llbit.se>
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
package se.llbit.chunky.world;

import java.awt.image.BufferedImage;

import se.llbit.chunky.math.Ray;
import se.llbit.resources.ImageLoader;

public class Texture {
	
	public static final Texture SnowSide = new Texture();
	public static final Texture BedFootTop = new Texture();
	public static final Texture BedHeadTop = new Texture();
	public static final Texture BedFootEnd = new Texture();
	public static final Texture BedFootSide = new Texture();
	public static final Texture BedHeadSide = new Texture();
	public static final Texture BedHeadEnd = new Texture();
	
	private BufferedImage buffer;
	
	public Texture() {
		buffer = ImageLoader.get("missing-image");
	}
	
	public Texture(BufferedImage img) {
		buffer = img;
	}
	
	public void setTexture(BufferedImage newImg) {
		buffer = newImg;
	}

	public int getColor(double u, double v) {
		return buffer.getRGB(
				(int) (u * buffer.getWidth() - Ray.EPSILON),
				(int) (v * buffer.getHeight() - Ray.EPSILON));
	}
	
}

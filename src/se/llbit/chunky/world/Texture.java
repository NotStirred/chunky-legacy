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
	
	public static final Texture snowSide = new Texture();
	public static final Texture bedFootTop = new Texture();
	public static final Texture bedHeadTop = new Texture();
	public static final Texture bedFootEnd = new Texture();
	public static final Texture bedFootSide = new Texture();
	public static final Texture bedHeadSide = new Texture();
	public static final Texture bedHeadEnd = new Texture();
	public static final Texture deadBush = new Texture();
	public static final Texture tallGrass = new Texture();
	public static final Texture fern = new Texture();
	public static final Texture vines = new Texture();
	public static final Texture wheat1 = new Texture();
	public static final Texture wheat2 = new Texture();
	public static final Texture wheat3 = new Texture();
	public static final Texture wheat4 = new Texture();
	public static final Texture wheat5 = new Texture();
	public static final Texture wheat6 = new Texture();
	public static final Texture wheat7 = new Texture();
	public static final Texture wheat8 = new Texture();
	public static final Texture oakLeaves = new Texture();
	public static final Texture pineLeaves = new Texture();
	public static final Texture jungleTreeLeaves = new Texture();
	public static final Texture oakSapling = new Texture();
	public static final Texture pineSapling = new Texture();
	public static final Texture birchSapling = new Texture();
	public static final Texture jungleTreeSapling = new Texture();
	public static final Texture rails = new Texture();
	public static final Texture railsCurved = new Texture();
	public static final Texture poweredRailsOn = new Texture();
	public static final Texture poweredRailsOff = new Texture();
	public static final Texture detectorRails = new Texture();
	
	public static final Texture[] woodenDoor =
		{ new Texture(), new Texture() };
	public static final Texture[] ironDoor =
		{ new Texture(), new Texture() };
	
	public static final Texture[] poweredRails =
		{ poweredRailsOff, poweredRailsOn };
	public static final Texture[] railsType =
		{ rails, rails, rails, rails, rails, rails,
		railsCurved, railsCurved, railsCurved, railsCurved };
	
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
				(int) ((1-v) * buffer.getHeight() - Ray.EPSILON));
	}
	
}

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
package se.llbit.chunky.model;

import se.llbit.chunky.world.Texture;
import se.llbit.math.AABB;
import se.llbit.math.Ray;

/**
 * A lava block. The height the top lava block is slightly lower
 * than a regular block.
 * @author Jesper Öqvist <jesper@llbit.se>
 */
public class LavaModel {
	private static AABB[] block = {
		new AABB(0, 1, 0, .875, 0, 1),
		new AABB(0, 1, 0, 1, 0, 1)
	};
	private static double opacity = .36;

	public static boolean intersect(Ray ray) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		if (block[(ray.currentMaterial >> 16) & 1].intersect(ray, tNear, uv)) {
			int rgb = Texture.lava.getColor(uv[0], uv[1]);
			ray.color[3] = opacity;
			ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
			ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
			ray.color[2] = (0xFF & rgb) / 255.0;
			tNear[1] = tNear[0];
			ray.x.scaleAdd(tNear[1], ray.d, ray.x);
			return true;
		}
		return false;
	}
}

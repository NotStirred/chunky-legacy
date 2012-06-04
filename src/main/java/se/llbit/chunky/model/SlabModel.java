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

public class SlabModel {
	private static AABB[] aabb = {
		// lower half-block
		new AABB(0, 1, 0, .5, 0, 1),
		
		// upper half-block
		new AABB(0, 1, .5, 1, 0, 1),
	};

	public static boolean intersect(Ray ray, Texture sideTexture, Texture topTexture) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		int which = (ray.getBlockMetadata() & 0x8) >> 3;
		if (aabb[which].intersect(ray, tNear, uv)) {
			int rgb;
			if (ray.n.y != 0)
				rgb = topTexture.getColor(uv[0], uv[1]);
			else
				rgb = sideTexture.getColor(uv[0], uv[1]);
			ray.color[3] = 1;
            ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
            ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
            ray.color[2] = (0xFF & rgb) / 255.0;
            ray.x.scaleAdd(tNear[0], ray.d, ray.x);
            return true;
		}
		return false;
	}
}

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

public class FarmlandModel {
	protected static AABB block = new AABB(0, 1, 0, .9375, 0, 1);

	private static final Texture[] tex = {
		Texture.farmlandDry,
		Texture.farmlandWet,
		Texture.farmlandWet,
		Texture.farmlandWet,
		Texture.farmlandWet,
		Texture.farmlandWet,
		Texture.farmlandWet,
		Texture.farmlandWet,
		Texture.farmlandWet,
	};
	
	public static boolean intersect(Ray ray) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		if (block.intersect(ray, tNear, uv)) {
			int rgb;
			if (ray.intersectionNormal.y == 1)
				rgb = tex[ray.getBlockMetadata() % 9].getColor(uv[0], uv[1]);
			else
				rgb = Texture.dirt.getColor(uv[0], uv[1]);
			int alpha = rgb >>> 24;
			if (alpha != 0) {
				ray.color[3] = alpha / 255.0;
				ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
				ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
				ray.color[2] = (0xFF & rgb) / 255.0;
				tNear[1] = tNear[0];
				ray.intersection.scaleAdd(tNear[1], ray.d, ray.intersection);
				return true;
			}
		}
		return false;
	}
}

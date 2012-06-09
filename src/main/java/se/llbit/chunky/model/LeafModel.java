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
import se.llbit.math.Color;
import se.llbit.math.Ray;

public class LeafModel extends BlockModel {
	
	public static boolean intersect(Ray ray) {
		ray.t = Double.POSITIVE_INFINITY;
		if (block.intersect(ray)) {
			int rgb = Texture.leaves[ray.getBlockMetadata() & 3].getColor(ray.u, ray.v);
			int alpha = rgb >>> 24; 
			if (alpha != 0) {
				int biomeColor = ray.getBiomeColor();
				ray.color.w = alpha / 255.;
				Color.getRGBComponents(rgb, ray.color);
				ray.color.x *= (0xFF & (biomeColor >>> 16)) / 255.;
				ray.color.y *= (0xFF & (biomeColor >>> 8)) / 255.;
				ray.color.z *= (0xFF & biomeColor) / 255.;
				ray.distance += ray.tNear;
				ray.x.scaleAdd(ray.tNear, ray.d, ray.x);
				return true;
			}
		}
		return false;
	}
}

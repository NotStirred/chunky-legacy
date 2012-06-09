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
import se.llbit.math.Color;
import se.llbit.math.Ray;

public class EndPortalFrameModel {
	private static AABB frame = new AABB(0, 1, 0, .75, 0, 1);
	private static AABB eyeOfTheEnder = new AABB(.25, .75, .75, 1, .25, .75);

	public static boolean intersect(Ray ray) {
		boolean hit = false;
		ray.t = Double.POSITIVE_INFINITY;
		if (frame.intersect(ray)) {
			int rgb;
			if (ray.n.y > 0)
				rgb = Texture.endPortalFrameTop.getColor(ray.u, ray.v);
			else if (ray.n.y < 0)
				rgb = Texture.endStone.getColor(ray.u, ray.v);
			else
				rgb = Texture.endPortalFrameSide.getColor(ray.u, ray.v);
			ray.color.w = 1;
			Color.getRGBComponents(rgb, ray.color);
			ray.t = ray.tNear;
			hit = true;
		}
		if ((ray.getBlockMetadata() & 4) != 0 && eyeOfTheEnder.intersect(ray)) {
			int rgb;
			if (ray.n.y > 0)
				rgb = Texture.eyeOfTheEnder.getColor(ray.u, ray.v);
			else
				rgb = Texture.eyeOfTheEnder.getColor(ray.u, ray.v);
			ray.color.w = 1;
			Color.getRGBComponents(rgb, ray.color);
			ray.t = ray.tNear;
			hit = true;
		}
		if (hit) {
			ray.distance += ray.t;
			ray.x.scaleAdd(ray.t, ray.d, ray.x);
		}
		return hit;
	}
}

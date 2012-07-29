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

@SuppressWarnings("javadoc")
public class TripwireHookModel {
	private static final AABB box = new AABB(
			6/16., 10/16., 1/16., 9/16., 0, 2/16.);
	
	public static boolean intersect(Ray ray) {
		//int data = ray.getBlockData();
		boolean hit = false;
		ray.t = Double.POSITIVE_INFINITY;
		if (box.intersect(ray)) {
			ray.t = ray.tNear;
			Texture.oakPlanks.getColor(ray);
			hit = true;
		}
		return hit;
	}
}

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

import se.llbit.chunky.resources.Texture;
import se.llbit.math.Quad;
import se.llbit.math.Ray;
import se.llbit.math.Vector3d;
import se.llbit.math.Vector4d;

@SuppressWarnings("javadoc")
public class RedstoneRepeaterModel {
	private static Quad[] north = {
		// front
		new Quad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 0),
				new Vector3d(1, .125, 0), new Vector4d(1, 0, 0, .125)),
	
		// back
		new Quad(new Vector3d(0, 0, 1), new Vector3d(1, 0, 1),
				new Vector3d(0, .125, 1), new Vector4d(0, 1, 0, .125)),
		
		// right
		new Quad(new Vector3d(0, 0, 0), new Vector3d(0, 0, 1),
				new Vector3d(0, .125, 0), new Vector4d(0, 1, 0, .125)),
	
		// left
		new Quad(new Vector3d(1, 0, 1), new Vector3d(1, 0, 0),
				new Vector3d(1, .125, 1), new Vector4d(1, 0, 0, .125)),
	
		// top
		new Quad(new Vector3d(1, .125, 0), new Vector3d(0, .125, 0),
				new Vector3d(1, .125, 1), new Vector4d(1, 0, 1, 0)),
	};
	
	private static final Quad[][] rot = new Quad[4][];
	
	static {
		rot[0] = north;
		rot[1] = Model.rotateY(rot[0]);
		rot[2] = Model.rotateY(rot[1]);
		rot[3] = Model.rotateY(rot[2]);
	}

	public static boolean intersect(Ray ray, Texture texture) {
		boolean hit = false;
		ray.t = Double.POSITIVE_INFINITY;
		Quad[] faces = rot[ray.getBlockData() & 3];
		for (Quad face : faces) {
			if (face.intersect(ray)) {
				texture.getColor(ray);
				ray.n.set(face.n);
				ray.t = ray.tNear;
				hit = true;
			}
		}
		if (hit) {
			ray.color.w = 1;
			ray.distance += ray.t;
			ray.x.scaleAdd(ray.t, ray.d, ray.x);
		}
		return hit;
	}
}

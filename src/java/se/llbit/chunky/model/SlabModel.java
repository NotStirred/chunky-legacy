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

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;
import se.llbit.chunky.math.Vector3d;
import se.llbit.chunky.math.Vector4d;
import se.llbit.chunky.world.Texture;

public class SlabModel {
	private static Quad[][] quads = {
		// right side up
		{
			// front
			new Quad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 0),
					new Vector3d(1, .5, 0), new Vector4d(1, 0, 0, .5)),
		
			// back
			new Quad(new Vector3d(0, 0, 1), new Vector3d(1, 0, 1),
					new Vector3d(0, .5, 1), new Vector4d(0, 1, 0, .5)),
			
			// right
			new Quad(new Vector3d(0, 0, 0), new Vector3d(0, 0, 1),
					new Vector3d(0, .5, 0), new Vector4d(0, 1, 0, .5)),
		
			// left
			new Quad(new Vector3d(1, 0, 1), new Vector3d(1, 0, 0),
					new Vector3d(1, .5, 1), new Vector4d(1, 0, 0, .5)),
		
			// top
			new Quad(new Vector3d(1, .5, 0), new Vector3d(0, .5, 0),
					new Vector3d(1, .5, 1), new Vector4d(1, 0, 0, 1)),
			
			// bottom
			new Quad(new Vector3d(0, 0, 0), new Vector3d(1, 0, 0),
					new Vector3d(0, 0, 1), new Vector4d(0, 1, 0, 1)),
		},
		
		// upside down
		{
			// front
			new Quad(new Vector3d(1, .5, 0), new Vector3d(0, .5, 0),
					new Vector3d(1, 1, 0), new Vector4d(1, 0, .5, 1)),

			// back
			new Quad(new Vector3d(0, .5, 1), new Vector3d(1, .5, 1),
					new Vector3d(0, 1, 1), new Vector4d(0, 1, .5, 1)),
			
			// right
			new Quad(new Vector3d(0, .5, 0), new Vector3d(0, .5, 1),
					new Vector3d(0, 1, 0), new Vector4d(0, 1, .5, 1)),

			// left
			new Quad(new Vector3d(1, .5, 1), new Vector3d(1, .5, 0),
					new Vector3d(1, 1, 1), new Vector4d(1, 0, .5, 1)),

			// top
			new Quad(new Vector3d(1, 1, 0), new Vector3d(0, 1, 0),
					new Vector3d(1, 1, 1), new Vector4d(1, 0, 0, 1)),
			
			// bottom
			new Quad(new Vector3d(0, .5, 0), new Vector3d(1, .5, 0),
					new Vector3d(0, .5, 1), new Vector4d(0, 1, 0, 1)),
			},
		};

	public static boolean intersect(Ray ray, Texture sideTexture, Texture topTexture) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		for (Quad quad : quads[(ray.getBlockMetadata() & 0x8) >> 3]) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int rgb;
					if (quad.n.y != 0)
						rgb = topTexture.getColor(uv[0], uv[1]);
					else
						rgb = sideTexture.getColor(uv[0], uv[1]);
					ray.color[3] = 1;
                    ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
                    ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
                    ray.color[2] = (0xFF & rgb) / 255.0;
                    ray.intersectionNormal.set(quad.n);
                    tNear[1] = tNear[0];
                    hit = true;
				}
			}
		}
		if (hit) {
			ray.intersection.scaleAdd(tNear[1], ray.d, ray.intersection);
		}
		return hit;
	}
}

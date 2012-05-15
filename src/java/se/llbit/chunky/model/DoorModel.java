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

public class DoorModel {
	protected static Quad[][] faces = {
		{
			// front
			new Quad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 0),
					new Vector3d(1, 1, 0), new Vector4d(0, 1, 0, 1)),
	
			// back
			new Quad(new Vector3d(0, 0, .1875), new Vector3d(1, 0, .1875),
					new Vector3d(0, 1, .1875), new Vector4d(1, 0, 0, 1)),
			
			// right
			new Quad(new Vector3d(0, 0, 0), new Vector3d(0, 0, .1875),
					new Vector3d(0, 1, 0), new Vector4d(0, .1875, 0, 1)),
	
			// left
			new Quad(new Vector3d(1, 0, .1875), new Vector3d(1, 0, 0),
					new Vector3d(1, 1, .1875), new Vector4d(0, .1875, 0, 1)),
	
			// top
			new Quad(new Vector3d(0, 1, 0), new Vector3d(0, 1, .1875),
					new Vector3d(1, 1, 0), new Vector4d(0, .1875, 0, 1)),
			
			// bottom
			new Quad(new Vector3d(0, 0, 0), new Vector3d(1, 0, 0),
					new Vector3d(0, 0, .1875), new Vector4d(0, 1, 0, .1875)),
		},
		
		{
			// front
			new Quad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 0),
					new Vector3d(1, 1, 0), new Vector4d(1, 0, 0, 1)),
	
			// back
			new Quad(new Vector3d(0, 0, .1875), new Vector3d(1, 0, .1875),
					new Vector3d(0, 1, .1875), new Vector4d(0, 1, 0, 1)),
			
			// right
			new Quad(new Vector3d(0, 0, 0), new Vector3d(0, 0, .1875),
					new Vector3d(0, 1, 0), new Vector4d(0, .1875, 0, 1)),
	
			// left
			new Quad(new Vector3d(1, 0, .1875), new Vector3d(1, 0, 0),
					new Vector3d(1, 1, .1875), new Vector4d(0, .1875, 0, 1)),
	
			// top
			new Quad(new Vector3d(0, 1, 0), new Vector3d(0, 1, .1875),
					new Vector3d(1, 1, 0), new Vector4d(0, .1875, 0, 1)),
			
			// bottom
			new Quad(new Vector3d(0, 0, 0), new Vector3d(1, 0, 0),
					new Vector3d(0, 0, .1875), new Vector4d(0, 1, 0, .1875)),
		},
	};
	
	private static Quad[][][] rot = new Quad[2][4][];
	
	static {
		rot[0][1] = faces[0];
		rot[1][1] = faces[1];
		
		for (int mirror = 0; mirror < 2; ++mirror) {
			rot[mirror][2] = new Quad[faces[0].length];
			for (int i = 0; i < faces[0].length; ++i) {
				rot[mirror][2][i] = rot[mirror][1][i].getYRotated();
			}
		}
		
		for (int mirror = 0; mirror < 2; ++mirror) {
			rot[mirror][3] = new Quad[faces[0].length];
			for (int i = 0; i < faces[0].length; ++i) {
				rot[mirror][3][i] = rot[mirror][2][i].getYRotated();
			}
		}
		
		for (int mirror = 0; mirror < 2; ++mirror) {
			rot[mirror][0] = new Quad[faces[0].length];
			for (int i = 0; i < faces[0].length; ++i) {
				rot[mirror][0][i] = rot[mirror][3][i].getYRotated();
			}
		}
	}

	public static boolean intersect(Ray ray, Texture texture) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		int bottom = ray.getBiomeId();
		int rotation = ((bottom & 3) + (bottom >> 2)) % 4;
		int mirror = ((ray.getBlockMetadata() & 1) + ((bottom >> 2) & 1)) % 2;
		for (Quad quad : rot[mirror][rotation]) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int rgb = texture.getColor(uv[0], uv[1]);
					int alpha = rgb >>> 24;
	                if (alpha != 0) {
	                    ray.color[3] = alpha / 255.0;
	                    ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
	                    ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
	                    ray.color[2] = (0xFF & rgb) / 255.0;
	                    ray.intersectionNormal.set(quad.n);
	                    tNear[1] = tNear[0];
	                    hit = true;
	                }
				}
			}
		}
		if (hit) {
			ray.intersection.scaleAdd(tNear[1], ray.d, ray.intersection);
		}
		return hit;
	}
}

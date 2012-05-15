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

public class BedModel {
	private static Quad[] foot = {
		// end
		new Quad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 0),
				new Vector3d(1, .5, 0), new Vector4d(1, 0, 0, .5)),
		
		// right side
		new Quad(new Vector3d(0, 0, 0), new Vector3d(0, 0, 1),
				new Vector3d(0, .5, 0), new Vector4d(0, 1, 0, .5)),
	
		// left side
		new Quad(new Vector3d(1, 0, 1), new Vector3d(1, 0, 0),
				new Vector3d(1, .5, 1), new Vector4d(1, 0, 0, .5)),
	
		// top
		new Quad(new Vector3d(1, .5, 0), new Vector3d(0, .5, 0),
				new Vector3d(1, .5, 1), new Vector4d(1, 0, 0, 1)),
		
		// bottom
		new Quad(new Vector3d(0, .25, 0), new Vector3d(1, .25, 0),
				new Vector3d(0, .25, 1), new Vector4d(0, 1, 0, 1)),
	};
	
	private static Quad[] head = {
		// end
		new Quad(new Vector3d(0, 0, 1), new Vector3d(1, 0, 1),
				new Vector3d(0, .5, 1), new Vector4d(0, 1, 0, .5)),
		
		// right side
		new Quad(new Vector3d(0, 0, 0), new Vector3d(0, 0, 1),
				new Vector3d(0, .5, 0), new Vector4d(0, 1, 0, .5)),
	
		// left side
		new Quad(new Vector3d(1, 0, 1), new Vector3d(1, 0, 0),
				new Vector3d(1, .5, 1), new Vector4d(1, 0, 0, .5)),
	
		// top
		new Quad(new Vector3d(1, .5, 0), new Vector3d(0, .5, 0),
				new Vector3d(1, .5, 1), new Vector4d(1, 0, 0, 1)),
		
		// bottom
		new Quad(new Vector3d(0, .25, 0), new Vector3d(1, .25, 0),
				new Vector3d(0, .25, 1), new Vector4d(0, 1, 0, 1)),
	};
	
	private static Quad[][][] rot = new Quad[2][4][];
	static {
		rot[0][0] = foot;
		rot[1][0] = head;
		for (int isHead = 0; isHead < 2; ++isHead) {
			for (int angle = 1; angle < 4; ++angle) {
				rot[isHead][angle] = new Quad[rot[isHead][angle-1].length];
				for (int i = 0; i < rot[isHead][angle-1].length; ++i) {
					rot[isHead][angle][i] = rot[isHead][angle-1][i].getYRotated();
				}
				
			}
		}
	}

	public static boolean intersect(Ray ray) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		int isHead = (ray.getBlockMetadata() & 8) != 0 ? 1 : 0;
		int angle = ray.getBlockMetadata() & 3;
		for (Quad quad : rot[isHead][angle]) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int rgb;
					if (isHead == 1) {
						if (quad == rot[isHead][angle][3])
							rgb = Texture.bedHeadTop.getColor(uv[1], uv[0]);
						else if (quad == rot[isHead][angle][4])
							rgb = Texture.woodPlankOak.getColor(uv[0], uv[1]);
						else if (quad == rot[isHead][angle][0])
							rgb = Texture.bedHeadEnd.getColor(uv[0], uv[1]);
						else
							rgb = Texture.bedHeadSide.getColor(uv[0], uv[1]);
					} else {
						if (quad == rot[isHead][angle][3])
							rgb = Texture.bedFootTop.getColor(uv[1], uv[0]);
						else if (quad == rot[isHead][angle][4])
							rgb = Texture.woodPlankOak.getColor(uv[0], uv[1]);
						else if (quad == rot[isHead][angle][0])
							rgb = Texture.bedFootEnd.getColor(uv[0], uv[1]);
						else
							rgb = Texture.bedFootSide.getColor(uv[0], uv[1]);
					}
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

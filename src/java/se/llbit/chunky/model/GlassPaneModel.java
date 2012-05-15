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

public class GlassPaneModel {
	
	private static Quad cap =
			new Quad(new Vector3d(.5625, 1, .5), new Vector3d(.4375, 1, .5),
				new Vector3d(.4375, 0, .5), new Vector4d(.5625, .4375, 1, 0));
	
	private static Quad[][] connector = {
		// front
		{
			// left
			new Quad(new Vector3d(.4375, 1, .5), new Vector3d(.4375, 1, 0),
					new Vector3d(.4375, 0, .5), new Vector4d(.5, 0, 1, 0)),
	
			// right
			new Quad(new Vector3d(.5625, 1, 0), new Vector3d(.5625, 1, .5),
					new Vector3d(.5625, 0, 0), new Vector4d(0, .5, 1, 0)),
		
			// top
			new Quad(new Vector3d(.5625, 1, 0), new Vector3d(.4375, 1, 0),
					new Vector3d(.5625, 1, .5), new Vector4d(.5625, .4375, 0, .5)),
					
			// bottom
			new Quad(new Vector3d(.4375, 0, 0), new Vector3d(.5625, 0, 0),
					new Vector3d(.4375, 0, .5), new Vector4d(.4375, .5625, 0, .5)),
			
		},
		// back
		{
			// left
			new Quad(new Vector3d(.4375, 1, 1), new Vector3d(.4375, 1, .5),
					new Vector3d(.4375, 0, 1), new Vector4d(1, .5, 1, 0)),
	
			// right
			new Quad(new Vector3d(.5625, 1, .5), new Vector3d(.5625, 1, 1),
					new Vector3d(.5625, 0, .5), new Vector4d(.5, 1, 1, 0)),
		
			// top
			new Quad(new Vector3d(.5625, 1, .5), new Vector3d(.4375, 1, .5),
					new Vector3d(.5625, 1, 1), new Vector4d(.5625, .4375, .5, 1)),
					
			// bottom
			new Quad(new Vector3d(.4375, 0, .5), new Vector3d(.5625, 0, .5),
					new Vector3d(.4375, 0, 1), new Vector4d(.4375, .5625, .5, 1)),
		},
	};
	
	private static Quad[][] panes = new Quad[4][];
	private static Quad[] rotCap = new Quad[4];
	
	static {
		panes[0] = connector[0];
		panes[1] = connector[1];
		for (int j = 2; j < 4; ++j) {
	        panes[j] = new Quad[connector[j-2].length];
	        for (int i = 0; i < connector[j-2].length; ++i) {
	            panes[j][i] = connector[j-2][i].getYRotated();
	        }
		}
		rotCap[0] = cap;
		rotCap[2] = rotCap[0].getYRotated();
		rotCap[1] = rotCap[2].getYRotated();
		rotCap[3] = rotCap[1].getYRotated();
	}

	public static boolean intersect(Ray ray, Texture texture, Texture sideTexture) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		int metadata = ray.getBlockMetadata();
		boolean hit = false;
		for (int i = 0; i < 4; ++i) {
			if (metadata == 0 || ((metadata & (1 << i)) != 0)) {
				for (int j = 0; j < panes[i].length; ++j) {
					Quad quad = panes[i][j];
					if (quad.intersect(ray, tNear, uv)) {
						if (tNear[0] < tNear[1]) {
							int rgb = j < 2 ? texture.getColor(uv[0], uv[1])
									: sideTexture.getColor(uv[0], uv[1]);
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
				if (metadata == (1 << i)) {
					if (rotCap[i].intersect(ray, tNear, uv)) {
						int rgb = sideTexture.getColor(uv[0], uv[1]);
	                    ray.color[3] = 1;
	                    ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
	                    ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
	                    ray.color[2] = (0xFF & rgb) / 255.0;
	                    ray.intersectionNormal.set(rotCap[i].n);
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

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
package se.llbit.chunky.world;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class FenceModel {
	private static Quad[] post = {
		new Quad(new Vector3d(.625, 0, .375), new Vector3d(.375, 0, .375),
				new Vector3d(.625, 1, .375), new Vector4d(.625, .375, 0, 1)),

		new Quad(new Vector3d(.375, 0, .625), new Vector3d(.625, 0, .625),
				new Vector3d(.375, 1, .625), new Vector4d(.375, .625, 0, 1)),
				
		new Quad(new Vector3d(.375, 0, .375), new Vector3d(.375, 0, .625),
				new Vector3d(.375, 1, .375), new Vector4d(.375, .625, 0, 1)),

		new Quad(new Vector3d(.625, 0, .625), new Vector3d(.625, 0, .375),
				new Vector3d(.625, 1, .625), new Vector4d(.625, .375, 0, 1)),

		// top
		new Quad(new Vector3d(.625, 1, .375), new Vector3d(.375, 1, .375),
				new Vector3d(.625, 1, .625), new Vector4d(.625, .375, .375, .625)),
				
		// bottom
		new Quad(new Vector3d(.375, 0, .375), new Vector3d(.625, 0, .375),
				new Vector3d(.375, 0, .625), new Vector4d(.375, .625, .375, .625)),
				
	};
	
	private static Quad[][] plank = {
		// front
		{
			// -- bottom plank
			
			// left
			new Quad(new Vector3d(.4375, .5625, .4), new Vector3d(.4375, .5625, 0),
					new Vector3d(.4375, .375, .4), new Vector4d(.4, 0, .5625, .375)),
	
			// right
			new Quad(new Vector3d(.5625, .5625, 0), new Vector3d(.5625, .5625, .4),
					new Vector3d(.5625, .375, 0), new Vector4d(0, .4, .5625, .375)),
		
			// top
			new Quad(new Vector3d(.4375, .5625, 0), new Vector3d(.4375, .5625, .4),
					new Vector3d(.5625, .5625, 0), new Vector4d(0, .4, .4375, .5625)),
					
			// bottom
			new Quad(new Vector3d(.5625, .375, 0), new Vector3d(.5625, .375, .4),
					new Vector3d(.4375, .375, 0), new Vector4d(0, .4, .5625, .4375)),
			
			// -- top plank
					
			// left
			new Quad(new Vector3d(.4375, .9375, .4), new Vector3d(.4375, .9375, 0),
					new Vector3d(.4375, .75, .4), new Vector4d(.4, 0, .9375, .75)),
	
			// right
			new Quad(new Vector3d(.5625, .9375, 0), new Vector3d(.5625, .9375, .4),
					new Vector3d(.5625, .75, 0), new Vector4d(0, .4, .9375, .75)),
		
			// top
			new Quad(new Vector3d(.4375, .9375, 0), new Vector3d(.4375, .9375, .4),
					new Vector3d(.5625, .9375, 0), new Vector4d(0, .4, .4375, .5625)),
					
			// bottom
			new Quad(new Vector3d(.5625, .75, 0), new Vector3d(.5625, .75, .4),
					new Vector3d(.4375, .75, 0), new Vector4d(0, .4, .5625, .4375)),
		},
		// back
		{
			// -- bottom plank
			
			// left
			new Quad(new Vector3d(.4375, .5625, 1), new Vector3d(.4375, .5625, .6),
					new Vector3d(.4375, .375, 1), new Vector4d(1, .6, .5625, .375)),
	
			// right
			new Quad(new Vector3d(.5625, .5625, .6), new Vector3d(.5625, .5625, 1),
					new Vector3d(.5625, .375, .6), new Vector4d(.6, 1, .5625, .375)),
		
			// top
			new Quad(new Vector3d(.4375, .5625, .6), new Vector3d(.4375, .5625, 1),
					new Vector3d(.5625, .5625, .6), new Vector4d(.6, 1, .4375, .5625)),
					
			// bottom
			new Quad(new Vector3d(.5625, .375, .6), new Vector3d(.5625, .375, 1),
					new Vector3d(.4375, .375, .6), new Vector4d(.6, 1, .5625, .4375)),
					
			// -- top plank
			
			// left
			new Quad(new Vector3d(.4375, .9375, 1), new Vector3d(.4375, .9375, .6),
					new Vector3d(.4375, .75, 1), new Vector4d(1, .6, .9375, .75)),
	
			// right
			new Quad(new Vector3d(.5625, .9375, .6), new Vector3d(.5625, .9375, 1),
					new Vector3d(.5625, .75, .6), new Vector4d(.6, 1, .9375, .75)),
		
			// top
			new Quad(new Vector3d(.4375, .9375, .6), new Vector3d(.4375, .9375, 1),
					new Vector3d(.5625, .9375, .6), new Vector4d(.6, 1, .4375, .5625)),
					
			// bottom
			new Quad(new Vector3d(.5625, .75, .6), new Vector3d(.5625, .75, 1),
					new Vector3d(.4375, .75, .6), new Vector4d(.6, 1, .5625, .4375)),
		},
	};
	
	private static Quad[][] rotPlank = new Quad[4][];
	
	static {
		rotPlank[0] = plank[0];
		rotPlank[1] = plank[1];
		for (int j = 2; j < 4; ++j) {
	        rotPlank[j] = new Quad[plank[j-2].length];
	        for (int i = 0; i < plank[j-2].length; ++i) {
	            rotPlank[j][i] = plank[j-2][i].getYRotated();
	        }
		}
	}

	public static boolean intersect(Ray ray, Block material) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		for (Quad quad : post) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int rgb = material.getFrontColor(uv[0], uv[1]);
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
		for (int i = 0; i < 4; ++i) {
			if ((ray.getBlockMetadata() & (1 << i)) != 0) {
				for (Quad quad : rotPlank[i]) {
					if (quad.intersect(ray, tNear, uv)) {
						if (tNear[0] < tNear[1]) {
							int rgb = material.getFrontColor(uv[0], uv[1]);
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
			}
		}
		if (hit) {
			ray.intersection.scaleAdd(tNear[1], ray.d, ray.intersection);
		}
		return hit;
	}
}

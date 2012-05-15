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
import se.llbit.chunky.world.Block;

public class TorchModel {
	private static Quad[] faces = {
		new Quad(new Vector3d(.75, 0, .4375), new Vector3d(.25, 0, .4375),
				new Vector3d(.75, 1, .4375), new Vector4d(.75, .25, 0, 1)),

		new Quad(new Vector3d(.25, 0, .5625), new Vector3d(.75, 0, .5625),
				new Vector3d(.25, 1, .5625), new Vector4d(.25, .75, 0, 1)),
				
		new Quad(new Vector3d(.4375, 0, .25), new Vector3d(.4375, 0, .75),
				new Vector3d(.4375, 1, .25), new Vector4d(.25, .75, 0, 1)),

		new Quad(new Vector3d(.5625, 0, .75), new Vector3d(.5625, 0, .25),
				new Vector3d(.5625, 1, .75), new Vector4d(.75, .25, 0, 1)),
				
		// top
		new Quad(new Vector3d(.4375, .625, .5625), new Vector3d(.5625, .625, .5625),
				new Vector3d(.4375, .625, .4375), new Vector4d(.4375, .5625, .5, .625)),
	};
	
	private static Quad[][] rot = new Quad[5][];
	
	static {
		// on ground
		rot[4] = faces;
		
		// pointing east
		rot[0] = new Quad[faces.length];
		for (int i = 0; i < faces.length; ++i) {
			rot[0][i] = faces[i].getZRotated(- Math.PI / 4);
		}
		
		// pointing west
		rot[1] = new Quad[faces.length];
		for (int i = 0; i < faces.length; ++i) {
			rot[1][i] = faces[i].getZRotated(Math.PI / 4);
		}
		
		// pointing south
		rot[2] = new Quad[faces.length];
		for (int i = 0; i < faces.length; ++i) {
			rot[2][i] = faces[i].getXRotated(Math.PI / 4);
		}
		
		// pointing north
		rot[3] = new Quad[faces.length];
		for (int i = 0; i < faces.length; ++i) {
			rot[3][i] = faces[i].getXRotated(- Math.PI / 4);
		}
	}

	public static boolean intersect(Ray ray, Block material) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		for (Quad quad : rot[ray.getBlockMetadata() - 1]) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int rgb = material.getColor(uv[0], uv[1]);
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

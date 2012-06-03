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
import se.llbit.math.Quad;
import se.llbit.math.Ray;
import se.llbit.math.Vector3d;
import se.llbit.math.Vector4d;

public class StairModel {
    private static Quad[] quads = {
        new Quad(new Vector3d(0, .5, 0), new Vector3d(1, .5, 0),
                    new Vector3d(0, 0, 0), new Vector4d(0, 1, .5, 0)),

        new Quad(new Vector3d(0, 1, .5), new Vector3d(1, 1, .5),
                new Vector3d(0, .5, .5), new Vector4d(0, 1, 1, .5)),

        new Quad(new Vector3d(0, .5, .5), new Vector3d(1, .5, .5),
                new Vector3d(0, .5, 0), new Vector4d(0, 1, .5, 0)),

        new Quad(new Vector3d(0, 1, 1), new Vector3d(1, 1, 1),
                new Vector3d(0, 1, .5), new Vector4d(0, 1, 1, .5)),

        new Quad(new Vector3d(0, 0, 0), new Vector3d(0, 0, 1),
                new Vector3d(0, .5, 0), new Vector4d(0, 1, 0, .5)),

        new Quad(new Vector3d(0, .5, .5), new Vector3d(0, .5, 1),
                new Vector3d(0, 1, .5), new Vector4d(.5, 1, .5, 1)),

        new Quad(new Vector3d(1, .5, 0), new Vector3d(1, .5, 1),
                new Vector3d(1, 0, 0), new Vector4d(1, 0, 0, .5)),

        new Quad(new Vector3d(1, 1, .5), new Vector3d(1, 1, 1),
                new Vector3d(1, .5, .5), new Vector4d(.5, 1, .5, 1)),

        new Quad(new Vector3d(0, 0, 1), new Vector3d(1, 0, 1),
                new Vector3d(0, 1, 1), new Vector4d(0, 1, 0, 1)),

        new Quad(new Vector3d(0, 0, 0), new Vector3d(1, 0, 0),
                new Vector3d(0, 0, 1), new Vector4d(0, 1, 0, 1)),
    };
        
    private static Quad[][][] rot = new Quad[2][4][];
    
    static {
        rot[0][0] = quads;
        rot[1][0] = new Quad[quads.length];
        for (int i = 0; i < quads.length; ++i) {
            rot[1][0][i] = rot[0][0][i].getFlipped();
        }
        for (int flipped = 0; flipped <= 1; ++flipped) {
	        for (int angle = 1; angle < 4; ++angle) {
	            rot[flipped][angle] = new Quad[quads.length];
	            for (int i = 0; i < quads.length; ++i) {
	                rot[flipped][angle][i] =
	                		rot[flipped][angle-1][i].getYRotated();
	            }
	        }
        }
    }
    
    public static boolean intersect(Ray ray, Texture texture) {
        double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
        double uv[] = new double[2];
        boolean hit = false;
        Quad[] rotated = null;
        int flipped = (ray.getBlockMetadata() & 4) >> 2;
        switch (ray.getBlockMetadata() & 3) {
        case 0:
            rotated = rot[flipped][3];
            break;
        case 1:
            rotated = rot[flipped][1];
            break;
        case 2:
            rotated = rot[flipped][0];
            break;
        case 3:
            rotated = rot[flipped][2];
            break;
        }
        for (Quad quad : rotated) {
        	if (quad.intersect(ray, tNear, uv)) {
				int rgb = texture.getColor(uv[0], uv[1]);
                ray.color[3] = 1;// stair textures are assumed to be opaque
                ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
                ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
                ray.color[2] = (0xFF & rgb) / 255.0;
                ray.n.set(quad.n);
                tNear[1] = tNear[0];
                hit = true;
			}
        }
        if (hit) {
            ray.x.scaleAdd(tNear[0], ray.d, ray.x);
        }
        return hit;
    }
    
    public static boolean intersect(Ray ray, Texture texture,
    		Texture textureTop, Texture textureBottom) {
    	
        double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
        double uv[] = new double[2];
        boolean hit = false;
        Quad[] rotated = null;
        int flipped = (ray.getBlockMetadata() & 4) >> 2;
        switch (ray.getBlockMetadata() & 3) {
        case 0:
            rotated = rot[flipped][3];
            break;
        case 1:
            rotated = rot[flipped][1];
            break;
        case 2:
            rotated = rot[flipped][0];
            break;
        case 3:
            rotated = rot[flipped][2];
            break;
        }
        for (Quad quad : rotated) {
        	if (quad.intersect(ray, tNear, uv)) {
				int rgb;
				if (quad.n.y > 0)
					rgb = textureTop.getColor(uv[0], uv[1]);
				else if (quad.n.y < 0)
					rgb = textureBottom.getColor(uv[0], uv[1]);
				else
					rgb = texture.getColor(uv[0], uv[1]);
                ray.color[3] = 1;// stair textures are assumed to be opaque
                ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
                ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
                ray.color[2] = (0xFF & rgb) / 255.0;
                ray.n.set(quad.n);
                tNear[1] = tNear[0];
                hit = true;
			}
        }
        if (hit) {
            ray.x.scaleAdd(tNear[0], ray.d, ray.x);
        }
        return hit;
    }
}

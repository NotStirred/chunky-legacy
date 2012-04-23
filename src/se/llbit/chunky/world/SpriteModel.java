package se.llbit.chunky.world;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

import se.llbit.chunky.math.DoubleSidedQuad;
import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class SpriteModel {
    protected static Quad[] quads = {
        new DoubleSidedQuad(new Vector3d(0, 0, 0), new Vector3d(1, 0, 1),
                    new Vector3d(0, 1, 0), new Vector4d(0, 1, 0, 1)),
                    
        new DoubleSidedQuad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 1),
                new Vector3d(1, 1, 0), new Vector4d(0, 1, 0, 1)),
    };
        
    public static boolean intersect(Ray ray, Block material) {
    	double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		for (Quad quad : quads) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int rgb = material.getFrontColor(uv[0], uv[1]);
					int alpha = rgb >>> 24; 
	                if (alpha != 0) {
	                    ray.color[3] = alpha / 255.0;
	                    ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
	                    ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
	                    ray.color[2] = (0xFF & rgb) / 255.0;
	                    tNear[1] = tNear[0];
	                    ray.intersectionNormal.set(quad.n);
	                    ray.intersectionNormal.scale(-Math.signum(ray.d.dot(quad.n)));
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

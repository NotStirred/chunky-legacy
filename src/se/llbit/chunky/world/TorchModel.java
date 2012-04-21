package se.llbit.chunky.world;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class TorchModel {
	private static Quad[] quads = {
		new Quad(new Vector3d(.75, 0, .4375), new Vector3d(.25, 0, .4375),
				new Vector3d(.75, 1, .4375), new Vector4d(.75, .25, 0, 1)),

		new Quad(new Vector3d(.25, 0, .5625), new Vector3d(.75, 0, .5625),
				new Vector3d(.25, 1, .5625), new Vector4d(.25, .75, 0, 1)),
				
		new Quad(new Vector3d(.4375, 0, .25), new Vector3d(.4375, 0, .75),
				new Vector3d(.4375, 1, .25), new Vector4d(.25, .75, 0, 1)),

		new Quad(new Vector3d(.5625, 0, .75), new Vector3d(.5625, 0, .25),
				new Vector3d(.5625, 1, .75), new Vector4d(.75, .25, 0, 1)),
		};

	public static boolean intersect(Ray ray, Block material) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		for (Quad quad : quads) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int rgb = material.getFrontColor(uv[0], 1-uv[1]);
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

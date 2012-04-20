package se.llbit.chunky.world;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class FenceModel {
	private static Quad[] quads = {
		new Quad(new Vector3d(.6, 0, .4), new Vector3d(.4, 0, .4),
				new Vector3d(.6, 1, .4), new Vector4d(.6, .4, 0, 1)),

		new Quad(new Vector3d(.4, 0, .6), new Vector3d(.6, 0, .6),
				new Vector3d(.4, 1, .6), new Vector4d(.4, .6, 0, 1)),
				
		new Quad(new Vector3d(.4, 0, .4), new Vector3d(.4, 0, .6),
				new Vector3d(.4, 1, .4), new Vector4d(.4, .6, 0, 1)),

		new Quad(new Vector3d(.6, 0, .6), new Vector3d(.6, 0, .4),
				new Vector3d(.6, 1, .6), new Vector4d(.6, .4, 0, 1)),

		// top
		new Quad(new Vector3d(.6, 1, .4), new Vector3d(.4, 1, .4),
				new Vector3d(.6, 1, .6), new Vector4d(.6, .4, .4, .6)),
				
		};

	public static boolean intersect(Ray ray, Block material) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		for (Quad quad : quads) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int rgb = material.getFrontColor(uv[0], 1-uv[1]);
	                double alpha = (rgb >>> 24) / 255.0;
	                if (alpha > 0) {
	                    ray.color[3] = alpha;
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

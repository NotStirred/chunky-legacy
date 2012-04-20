package se.llbit.chunky.world;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class PressurePlateModel {
	private static Quad[] quads = {
		// front
		new Quad(new Vector3d(.8, 0, .2), new Vector3d(.2, 0, .2),
				new Vector3d(.8, .1, .2), new Vector4d(.8, .2, 0, .1)),

		// back
		new Quad(new Vector3d(.2, 0, .8), new Vector3d(.8, 0, .8),
				new Vector3d(.2, .1, .8), new Vector4d(.2, .8, 0, .1)),
		
		// right
		new Quad(new Vector3d(.2, 0, .2), new Vector3d(.2, 0, .8),
				new Vector3d(.2, .1, .2), new Vector4d(.2, .8, 0, .1)),

		// left
		new Quad(new Vector3d(.8, 0, .8), new Vector3d(.8, 0, .2),
				new Vector3d(.8, .1, .8), new Vector4d(.8, .2, 0, .1)),

		// top
		new Quad(new Vector3d(.8, .1, .2), new Vector3d(.2, .1, .2),
				new Vector3d(.8, .1, .8), new Vector4d(.8, .2, 0, .8)),
		
		// bottom
		new Quad(new Vector3d(.2, 0, .2), new Vector3d(.8, 0, .2),
				new Vector3d(.2, 0, .8), new Vector4d(.2, .8, 0, .8)),
				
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

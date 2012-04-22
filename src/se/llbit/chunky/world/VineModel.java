package se.llbit.chunky.world;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class VineModel {
	protected static Quad[] quads = {
		// back
		new Quad(new Vector3d(1, 0, 1), new Vector3d(0, 0, 1),
				new Vector3d(1, 1, 1), new Vector4d(1, 0, 0, 1)),
				
		// right
		new Quad(new Vector3d(0, 0, 1), new Vector3d(0, 0, 0),
				new Vector3d(0, 1, 1), new Vector4d(1, 0, 0, 1)),

		// front
		new Quad(new Vector3d(0, 0, 0), new Vector3d(1, 0, 0),
				new Vector3d(0, 1, 0), new Vector4d(0, 1, 0, 1)),
		
		// left
		new Quad(new Vector3d(1, 0, 0), new Vector3d(1, 0, 1),
				new Vector3d(1, 1, 0), new Vector4d(0, 1, 0, 1)),

//		// bottom
//		new Quad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 0),
//				new Vector3d(1, 0, 1), new Vector4d(1, 0, 0, 1)),
//		
//		// top
//		new Quad(new Vector3d(0, 1, 0), new Vector3d(1, 1, 0),
//				new Vector3d(0, 1, 1), new Vector4d(0, 1, 0, 1)),
				
	};

	public static boolean intersect(Ray ray) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		for (int i = 0; i < quads.length; ++i) {
			if ((ray.getBlockMetadata() & (1<<i)) != 0) {
				Quad quad = quads[i];
				if (quad.intersect(ray, tNear, uv)) {
					if (tNear[0] < tNear[1]) {
						int rgb = Texture.vines.getColor(uv[0], uv[1]);
						int alpha = rgb >>> 24;
		                if (alpha != 0) {
		                	int biomeColor = ray.getBiomeColor();
		                    ray.color[3] = alpha / 255.0;
		                    ray.color[0] = ((0xFF & (rgb >>> 16)) / 255.0)
		                    		* ((0xFF & (biomeColor >>> 16)) / 255.0);
		                    ray.color[1] = ((0xFF & (rgb >>> 8)) / 255.0)
		                    		* ((0xFF & (biomeColor >>> 8)) / 255.0);
		                    ray.color[2] = ((0xFF & rgb) / 255.0)
		                    		* ((0xFF & biomeColor) / 255.0);
		                    ray.intersectionNormal.set(quad.n);
		                    tNear[1] = tNear[0];
		                    hit = true;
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

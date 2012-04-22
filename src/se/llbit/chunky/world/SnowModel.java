package se.llbit.chunky.world;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class SnowModel {
	protected static Quad[][] quads = new Quad[8][];
	static {
		for (int i = 0; i < 8; ++i) {
			double height = (i+1) * .125;
			
			quads[i] = new Quad[6];
			
			// front
			quads[i][0] = new Quad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 0),
					new Vector3d(1, height, 0), new Vector4d(1, 0, 0, height));
			// back
			quads[i][1] = new Quad(new Vector3d(0, 0, 1), new Vector3d(1, 0, 1),
					new Vector3d(0, height, 1), new Vector4d(0, 1, 0, height));
			
			// right
			quads[i][2] = new Quad(new Vector3d(0, 0, 0), new Vector3d(0, 0, 1),
					new Vector3d(0, height, 0), new Vector4d(0, 1, 0, height));

			// left
			quads[i][3] = new Quad(new Vector3d(1, 0, 1), new Vector3d(1, 0, 0),
					new Vector3d(1, height, 1), new Vector4d(1, 0, 0, height));

			// top
			quads[i][4] = new Quad(new Vector3d(1, height, 0), new Vector3d(0, height, 0),
					new Vector3d(1, height, 1), new Vector4d(1, 0, 0, 1));
			
			// bottom
			quads[i][5] = new Quad(new Vector3d(0, 0, 0), new Vector3d(1, 0, 0),
					new Vector3d(0, 0, 1), new Vector4d(0, 1, 0, 1));
		}
	};

	public static boolean intersect(Ray ray, Block material) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		for (Quad quad : quads[ray.getBlockMetadata() & 7]) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int rgb;
					rgb = material.getFrontColor(uv[0], 1-uv[1]);
                    ray.color[3] = 1;
                    ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
                    ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
                    ray.color[2] = (0xFF & rgb) / 255.0;
                    ray.intersectionNormal.set(quad.n);
                    tNear[1] = tNear[0];
                    hit = true;
				}
			}
		}
		if (hit) {
			ray.intersection.scaleAdd(tNear[1], ray.d, ray.intersection);
		}
		return hit;
	}
}

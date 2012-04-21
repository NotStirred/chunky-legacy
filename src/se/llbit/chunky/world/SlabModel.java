package se.llbit.chunky.world;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class SlabModel {
	private static Quad[][] quads = {
		// right side up
		{
			// front
			new Quad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 0),
					new Vector3d(1, .5, 0), new Vector4d(1, 0, 0, .5)),
		
			// back
			new Quad(new Vector3d(0, 0, 1), new Vector3d(1, 0, 1),
					new Vector3d(0, .5, 1), new Vector4d(0, 1, 0, .5)),
			
			// right
			new Quad(new Vector3d(0, 0, 0), new Vector3d(0, 0, 1),
					new Vector3d(0, .5, 0), new Vector4d(0, 1, 0, .5)),
		
			// left
			new Quad(new Vector3d(1, 0, 1), new Vector3d(1, 0, 0),
					new Vector3d(1, .5, 1), new Vector4d(1, 0, 0, .5)),
		
			// top
			new Quad(new Vector3d(1, .5, 0), new Vector3d(0, .5, 0),
					new Vector3d(1, .5, 1), new Vector4d(1, 0, 0, 1)),
			
			// bottom
			new Quad(new Vector3d(0, 0, 0), new Vector3d(1, 0, 0),
					new Vector3d(0, 0, 1), new Vector4d(0, 1, 0, 1)),
		},
		
		// upside down
		{
			// front
			new Quad(new Vector3d(1, .5, 0), new Vector3d(0, .5, 0),
					new Vector3d(1, 1, 0), new Vector4d(1, 0, .5, 0)),

			// back
			new Quad(new Vector3d(0, .5, 1), new Vector3d(1, .5, 1),
					new Vector3d(0, 1, 1), new Vector4d(0, 1, .5, 0)),
			
			// right
			new Quad(new Vector3d(0, .5, 0), new Vector3d(0, .5, 1),
					new Vector3d(0, 1, 0), new Vector4d(0, 1, .5, 0)),

			// left
			new Quad(new Vector3d(1, .5, 1), new Vector3d(1, .5, 0),
					new Vector3d(1, 1, 1), new Vector4d(1, 0, .5, 0)),

			// top
			new Quad(new Vector3d(1, 1, 0), new Vector3d(0, 1, 0),
					new Vector3d(1, 1, 1), new Vector4d(1, 0, 0, 1)),
			
			// bottom
			new Quad(new Vector3d(0, .5, 0), new Vector3d(1, .5, 0),
					new Vector3d(0, .5, 1), new Vector4d(0, 1, 0, 1)),
			},
		};

	public static boolean intersect(Ray ray, Block material) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		for (Quad quad : quads[(ray.getBlockMetadata() & 0x8) >> 3]) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int rgb;
					if (quad.n.y != 0)
						rgb = material.getTopColor(uv[0], uv[1]);
					else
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

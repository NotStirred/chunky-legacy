package se.llbit.chunky.world;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class FenceModel {
	private static Quad[] post = {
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
	
	private static Quad[][] plank = {
		// front
		{
			// left
			new Quad(new Vector3d(.4, .6, .4), new Vector3d(.4, .6, 0),
					new Vector3d(.4, .4, .4), new Vector4d(.4, 0, .6, .4)),
	
			// right
			new Quad(new Vector3d(.6, .6, 0), new Vector3d(.6, .6, .4),
					new Vector3d(.6, .4, 0), new Vector4d(0, .4, .6, .4)),
		
			// top
			new Quad(new Vector3d(.4, .6, 0), new Vector3d(.4, .6, .4),
					new Vector3d(.6, .6, 0), new Vector4d(0, .4, .4, .6)),
					
			// bottom
			new Quad(new Vector3d(.6, .4, 0), new Vector3d(.6, .4, .4),
					new Vector3d(.4, .4, 0), new Vector4d(0, .4, .6, .4)),
		},
		// back
		{
			// left
			new Quad(new Vector3d(.4, .6, 1), new Vector3d(.4, .6, .6),
					new Vector3d(.4, .4, 1), new Vector4d(1, .6, .6, .4)),
	
			// right
			new Quad(new Vector3d(.6, .6, .6), new Vector3d(.6, .6, 1),
					new Vector3d(.6, .4, .6), new Vector4d(.6, 1, .6, .4)),
		
			// top
			new Quad(new Vector3d(.4, .6, .6), new Vector3d(.4, .6, 1),
					new Vector3d(.6, .6, .6), new Vector4d(.6, 1, .4, .6)),
					
			// bottom
			new Quad(new Vector3d(.6, .4, .6), new Vector3d(.6, .4, 1),
					new Vector3d(.4, .4, .6), new Vector4d(.6, 1, .6, .4)),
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
		for (int i = 0; i < 4; ++i) {
			if ((ray.getBlockMetadata() & (1 << i)) != 0) {
				for (Quad quad : rotPlank[i]) {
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
			}
		}
		if (hit) {
			ray.intersection.scaleAdd(tNear[1], ray.d, ray.intersection);
		}
		return hit;
	}
}

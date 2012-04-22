package se.llbit.chunky.world;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class ButtonModel {
	protected static Quad[] quads = {
		// front
		new Quad(new Vector3d(.6875, .375, .875), new Vector3d(.3125, .375, .875),
				new Vector3d(.6875, .625, .875), new Vector4d(.6875, .3125, .375, .625)),

		// back
		new Quad(new Vector3d(.3125, .375, 1), new Vector3d(.6875, .375, 1),
				new Vector3d(.3125, .625, 1), new Vector4d(.3125, .6875, .375, .625)),
		
		// right
		new Quad(new Vector3d(.3125, .375, .875), new Vector3d(.3125, .375, 1),
				new Vector3d(.3125, .625, .875), new Vector4d(.875, 1, .375, .625)),

		// left
		new Quad(new Vector3d(.6875, .375, 1), new Vector3d(.6875, .375, .875),
				new Vector3d(.6875, .625, 1), new Vector4d(1, .875, .375, .625)),

		// top
		new Quad(new Vector3d(.6875, .625, .875), new Vector3d(.3125, .625, .875),
				new Vector3d(.6875, .625, 1), new Vector4d(.6875, .3125, .875, 1)),
		
		// bottom
		new Quad(new Vector3d(.3125, .375, .875), new Vector3d(.6875, .375, .875),
				new Vector3d(.3125, .375, 1), new Vector4d(.3125, .6875, .875, 1)),
				
	};
	
	private static Quad[][] rot = new Quad[4][];
    
    static {
        rot[0] = quads;
        for (int angle = 1; angle < 4; ++angle) {
            rot[angle] = new Quad[quads.length];
            for (int i = 0; i < quads.length; ++i) {
                rot[angle][i] = rot[angle-1][i].getYRotated();
            }
        }
    }

	public static boolean intersect(Ray ray, Block material) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		Quad[] rotated = null;
		switch (ray.getBlockMetadata() & 3) {
        case 0:
            rotated = rot[0];
            break;
        case 1:
            rotated = rot[1];
            break;
        case 2:
            rotated = rot[3];
            break;
        case 3:
            rotated = rot[2];
            break;
        }
		for (Quad quad : rotated) {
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

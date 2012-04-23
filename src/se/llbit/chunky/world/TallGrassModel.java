package se.llbit.chunky.world;

import se.llbit.chunky.math.Quad;
import se.llbit.chunky.math.Ray;

public class TallGrassModel extends SpriteModel {

	private static final Texture[] tex = {
		Texture.deadBush, Texture.tallGrass, Texture.fern };

	public static boolean intersect(Ray ray, Block material) {
		double tNear[] = new double[] { Double.POSITIVE_INFINITY,
				Double.POSITIVE_INFINITY };
		double uv[] = new double[2];
		boolean hit = false;
		for (Quad quad : quads) {
			if (quad.intersect(ray, tNear, uv)) {
				if (tNear[0] < tNear[1]) {
					int kind = ray.getBlockMetadata() % 3;
					int rgb = tex[kind].getColor(uv[0], uv[1]);
					int alpha = rgb >>> 24;
					if (alpha != 0) {
						ray.color[3] = alpha / 255.0;
						ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
						ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
						ray.color[2] = (0xFF & rgb) / 255.0;
						if (kind != 0) {
							int biomeColor = ray.getBiomeColor();
							ray.color[0] *= (0xFF & (biomeColor >>> 16)) / 255.0;
							ray.color[1] *= (0xFF & (biomeColor >>> 8)) / 255.0;
							ray.color[2] *= (0xFF & biomeColor) / 255.0;
						}
						ray.intersectionNormal.set(quad.n);
	                    ray.intersectionNormal.scale(-Math.signum(ray.d.dot(quad.n)));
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

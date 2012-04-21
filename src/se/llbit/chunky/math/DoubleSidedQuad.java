package se.llbit.chunky.math;

import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;

public class DoubleSidedQuad extends Quad {
	
	public DoubleSidedQuad(Quad other, Transform t) {
		super(other, t);
	}

	public DoubleSidedQuad(Vector3d p1, Vector3d p2, Vector3d p3, Vector4d uv) {
		super(p1, p2, p3, uv);
	}

	@Override
	public boolean intersect(Ray ray, double[] tNear, double[] uv) {
		int x = (int) Math.floor(ray.intersection.x + ray.d.x * Ray.OFFSET);
        int y = (int) Math.floor(ray.intersection.y + ray.d.y * Ray.OFFSET);
        int z = (int) Math.floor(ray.intersection.z + ray.d.z * Ray.OFFSET);
        double ix = ray.intersection.x - x;
        double iy = ray.intersection.y - y;
        double iz = ray.intersection.z - z;
        double denom = ray.d.dot(n);
        double u, v;
        if (Math.abs(denom) > Ray.EPSILON) {
            double t = - (ix*n.x + iy*n.y + iz*n.z + d) / denom;
            if (t > -Ray.EPSILON && t < tNear[1]) {
                ix = ix + ray.d.x * t - o.x;
                iy = iy + ray.d.y * t - o.y;
                iz = iz + ray.d.z * t - o.z;
                u = ix*xv.x + iy*xv.y + iz*xv.z;
                u /= xvl;
                v = ix*yv.x + iy*yv.y + iz*yv.z;
                v /= yvl;
                if (u >= 0 && u <= 1 && v >= 0 && v <= 1) {
                    uv[0] = uv0.x + u*uv0.y;
                    uv[1] = uv0.z + v*uv0.w;
                    tNear[0] = t;
                    return true;
                }
            }
        }
        return false;
	}

}

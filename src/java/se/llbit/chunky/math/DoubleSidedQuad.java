/* Copyright (c) 2012 Jesper Öqvist <jesper@llbit.se>
 *
 * This file is part of Chunky.
 *
 * Chunky is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Chunky is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with Chunky.  If not, see <http://www.gnu.org/licenses/>.
 */
package se.llbit.chunky.math;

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

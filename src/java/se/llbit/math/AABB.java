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
package se.llbit.math;

public class AABB {
	
	double xmin, xmax;
	double ymin, ymax;
	double zmin, zmax;
	
	public AABB(double xmin, double xmax, double ymin, double ymax,
			double zmin, double zmax) {

		this.xmin = xmin;
		this.xmax = xmax;
		this.ymin = ymin;
		this.ymax = ymax;
		this.zmin = zmin;
		this.zmax = zmax;
	}
	
	public boolean intersect(Ray ray, double[] tNear, double[] uv) {
        int x = (int) Math.floor(ray.intersection.x + ray.d.x * Ray.OFFSET);
        int y = (int) Math.floor(ray.intersection.y + ray.d.y * Ray.OFFSET);
        int z = (int) Math.floor(ray.intersection.z + ray.d.z * Ray.OFFSET);
        double ix = ray.intersection.x - x;
        double iy = ray.intersection.y - y;
        double iz = ray.intersection.z - z;
        double t0, t1;
        double u, v;
        boolean hit = false;
        
        tNear[0] = tNear[1];
        
        if (ray.d.x != 0) {
        	t0 = (xmin - ix) / ray.d.x;
        	t1 = (xmax - ix) / ray.d.x;
        	if (t0 > -Ray.EPSILON && t0 < tNear[0]) {
        		u = iz + ray.d.z * t0;
        		v = iy + ray.d.y * t0;
        		if (u >= zmin && u <= zmax &&
        				v >= ymin && v <= ymax) {
        			hit = true;
	        		tNear[0] = t0;
	        		uv[0] = u;
	        		uv[1] = v;
	        		ray.intersectionNormal.set(-1, 0, 0);
        		}
        	}
        	if (t1 > -Ray.EPSILON && t1 < tNear[0]) {
        		u = iz + ray.d.z * t1;
        		v = iy + ray.d.y * t1;
        		if (u >= zmin && u <= zmax &&
        				v >= ymin && v <= ymax) {
        			hit = true;
	        		tNear[0] = t1;
	        		uv[0] = u;
	        		uv[1] = v;
	        		ray.intersectionNormal.set(1, 0, 0);
        		}
        	}
        }
        if (ray.d.y != 0) {
        	t0 = (ymin - iy) / ray.d.y;
        	t1 = (ymax - iy) / ray.d.y;
        	if (t0 > -Ray.EPSILON && t0 < tNear[0]) {
        		u = ix + ray.d.x * t0;
        		v = iz + ray.d.z * t0;
        		if (u >= xmin && u <= xmax &&
        				v >= zmin && v <= zmax) {
        			hit = true;
	        		tNear[0] = t0;
	        		uv[0] = u;
	        		uv[1] = v;
	        		ray.intersectionNormal.set(0, -1, 0);
        		}
        	}
        	if (t1 > -Ray.EPSILON && t1 < tNear[0]) {
        		u = ix + ray.d.x * t1;
        		v = iz + ray.d.z * t1;
        		if (u >= xmin && u <= xmax &&
        				v >= zmin && v <= zmax) {
        			hit = true;
	        		tNear[0] = t1;
	        		uv[0] = u;
	        		uv[1] = v;
	        		ray.intersectionNormal.set(0, 1, 0);
        		}
        	}
        }
        if (ray.d.z != 0) {
        	t0 = (zmin - iz) / ray.d.z;
        	t1 = (zmax - iz) / ray.d.z;
        	if (t0 > -Ray.EPSILON && t0 < tNear[0]) {
        		u = ix + ray.d.x * t0;
        		v = iy + ray.d.y * t0;
        		if (u >= xmin && u <= xmax &&
        				v >= ymin && v <= ymax) {
        			hit = true;
	        		tNear[0] = t0;
	        		uv[0] = u;
	        		uv[1] = v;
	        		ray.intersectionNormal.set(0, 0, -1);
        		}
        	}
        	if (t1 > -Ray.EPSILON && t1 < tNear[0]) {
        		u = ix + ray.d.x * t1;
        		v = iy + ray.d.y * t1;
        		if (u >= xmin && u <= xmax &&
        				v >= ymin && v <= ymax) {
        			hit = true;
	        		tNear[0] = t1;
	        		uv[0] = u;
	        		uv[1] = v;
	        		ray.intersectionNormal.set(0, 0, 1);
        		}
        	}
        }
        return hit;
    }
	
	public AABB getYRotated() {
		return new AABB(
				1 - zmax, 1 - zmin,
				ymin, ymax,
				xmin, xmax);
	}
}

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

public class Quad {

	interface Transform {
		void transform(Vector3d o);
	}
	
	static Transform rotateY = new Transform() {
		@Override
		public void transform(Vector3d o) {
	        double tmp = o.x;
	        o.x = -o.z;
	        o.z = tmp;
	    }
	};
	
	static Transform flipY = new Transform() {
		@Override
		public void transform(Vector3d o) {
	        o.x = -o.x;
	        o.y = -o.y;
	    }
	};
	
	static Transform mirrorX = new Transform() {
		@Override
		public void transform(Vector3d o) {
	        o.x = -o.x;
	        o.z = -o.z;
	    }
	};
	
	protected Vector3d o = new Vector3d();
    protected Vector3d xv = new Vector3d();
    protected Vector3d yv = new Vector3d();
    protected Vector4d uv0 = new Vector4d();
    
    public Vector3d n = new Vector3d();
    protected double d, xvl, yvl;
    
    public Quad(Quad other, Transform t) {
        o.set(other.o);
        o.x -= .5;
        o.y -= .5;
        o.z -= .5;
        t.transform(o);
        o.x += .5;
        o.y += .5;
        o.z += .5;
        xv.set(other.xv);
        yv.set(other.yv);
        n.set(other.n);
        t.transform(xv);
        t.transform(yv);
        t.transform(n);
        xvl = other.xvl;
        yvl = other.yvl;
        d = - n.dot(o);
        uv0.set(other.uv0);
    }
    
    public Quad(Quad other, Matrix3d t) {
        o.set(other.o);
        o.x -= .5;
        o.y -= .5;
        o.z -= .5;
        t.transform(o);
        o.x += .5;
        o.y += .5;
        o.z += .5;
        xv.set(other.xv);
        yv.set(other.yv);
        n.set(other.n);
        t.transform(xv);
        t.transform(yv);
        t.transform(n);
        xvl = other.xvl;
        yvl = other.yvl;
        d = - n.dot(o);
        uv0.set(other.uv0);
    }

    public Quad(Vector3d p1, Vector3d p2, Vector3d p3, Vector4d uv) {
        o.set(p1);
        xv.sub(p2, p1);
        xvl = xv.lengthSquared();
        yv.sub(p3, p1);
        yvl = yv.lengthSquared();
        n.cross(xv, yv);
        n.normalize();
        d = - n.dot(o);
        this.uv0.set(uv);
        this.uv0.y -= uv.x;
        this.uv0.w -= uv.z;
    }
    
    public boolean intersect(Ray ray, double[] tNear, double[] uv) {
        int x = (int) Math.floor(ray.intersection.x + ray.d.x * Ray.OFFSET);
        int y = (int) Math.floor(ray.intersection.y + ray.d.y * Ray.OFFSET);
        int z = (int) Math.floor(ray.intersection.z + ray.d.z * Ray.OFFSET);
        double ix = ray.intersection.x - x;
        double iy = ray.intersection.y - y;
        double iz = ray.intersection.z - z;
        double denom = ray.d.dot(n);
        double u, v;
        if (denom < -Ray.EPSILON) {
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

    public Quad getYRotated() {
        return new Quad(this, rotateY);
    }
    
    public Quad getXRotated(double angle) {
    	Matrix3d transform = new Matrix3d();
    	transform.rotX(angle);
        return new Quad(this, transform);
    }
    
    public Quad getZRotated(double angle) {
    	Matrix3d transform = new Matrix3d();
    	transform.rotZ(angle);
        return new Quad(this, transform);
    }
    
    public Quad getFlipped() {
        return new Quad(this, flipY);
    }
    
    public Quad getMirrored() {
        return new Quad(this, mirrorX);
    }
}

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

/**
 * A quad.
 * @author Jesper Öqvist <jesper@llbit.se>
 */
public class Quad {

	protected Vector3d o = new Vector3d();
	protected Vector3d xv = new Vector3d();
	protected Vector3d yv = new Vector3d();
	protected Vector4d uv = new Vector4d();
	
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
		uv.set(other.uv);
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
		uv.set(other.uv);
	}

	public Quad(Vector3d p1, Vector3d p2, Vector3d p3, Vector4d uv) {
		o.set(p1);
		xv.sub(p2, p1);
		xvl = 1 / xv.lengthSquared();
		yv.sub(p3, p1);
		yvl = 1 / yv.lengthSquared();
		n.cross(xv, yv);
		n.normalize();
		d = - n.dot(o);
		this.uv.set(uv);
		this.uv.y -= uv.x;
		this.uv.w -= uv.z;
	}
	
	public boolean intersect(Ray ray) {
		double ix = ray.x.x - QuickMath.floor(ray.x.x + ray.d.x * Ray.OFFSET);
		double iy = ray.x.y - QuickMath.floor(ray.x.y + ray.d.y * Ray.OFFSET);
		double iz = ray.x.z - QuickMath.floor(ray.x.z + ray.d.z * Ray.OFFSET);
		double denom = ray.d.dot(n);
		double u, v;
		if (denom < -Ray.EPSILON) {
			double t = - (ix*n.x + iy*n.y + iz*n.z + d) / denom;
			if (t > -Ray.EPSILON && t < ray.t) {
				ix = ix + ray.d.x * t - o.x;
				iy = iy + ray.d.y * t - o.y;
				iz = iz + ray.d.z * t - o.z;
				u = ix*xv.x + iy*xv.y + iz*xv.z;
				u *= xvl;
				v = ix*yv.x + iy*yv.y + iz*yv.z;
				v *= yvl;
				if (u >= 0 && u <= 1 && v >= 0 && v <= 1) {
					ray.u = uv.x + u*uv.y;
					ray.v = uv.z + v*uv.w;
					ray.tNear = t;
					return true;
				}
			}
		}
		return false;
	}

	public Quad getYRotated() {
		return new Quad(this, Transform.rotateY);
	}
	
	public Quad getXRotated() {
		return new Quad(this, Transform.rotateX);
	}
	
	public Quad getNegXRotated() {
		return new Quad(this, Transform.rotateNegX);
	}
	
	public Quad getZRotated() {
		return new Quad(this, Transform.rotateZ);
	}
	
	public Quad getNegZRotated() {
		return new Quad(this, Transform.rotateNegZ);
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
		return new Quad(this, Transform.flipY);
	}
	
	public Quad getMirrored() {
		return new Quad(this, Transform.mirrorX);
	}
}

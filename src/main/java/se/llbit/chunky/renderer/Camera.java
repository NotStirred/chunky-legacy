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
package se.llbit.chunky.renderer;

public class Camera {

	public static final double MIN_DOF = .5;
	public static final double MAX_DOF = 500;
	public static final double MIN_FOV = 1;
	public static final double MAX_FOV = 110;
	public static final double MIN_FOCAL_OFFSET = 1;
	public static final double MAX_FOCAL_OFFSET = 1000;

	private final Scene scene;

	private Vector3d pos = new Vector3d(0, 0, 0);
	private Vector3d up = new Vector3d(0, 1, 0);
	private boolean refresh = true;
	private double yaw = - Math.PI / 2;
	private double pitch = 0;
	private Matrix3d cameraTransform = new Matrix3d();
	private Matrix3d tmpTransform = new Matrix3d();

	private double dof = 8;
	private double fov = 70;
	private double focalOffset = 2;
	private boolean infDof = true;

	public Camera(Scene scene) {
		this.scene = scene;
	}
	

	public void set(Camera other) {
		pos.set(other.cameraPos);
		yaw = other.yaw;
		pitch = other.pitch;
		cameraTransform.set(other.cameraTransform);
		dof = other.dof;
		fov = other.fov;
		focalOffset = other.focalOffset;
		infDof = other.infDof;
	}

	public CompoundTag serialize() {
		CompoundTag camera = new CompoundTag();
		camera.addItem("x", new DoubleTag(cameraPos.x));
		camera.addItem("y", new DoubleTag(cameraPos.y));
		camera.addItem("z", new DoubleTag(cameraPos.z));
		camera.addItem("pitch", new DoubleTag(pitch));
		camera.addItem("yaw", new DoubleTag(yaw));
		camera.addItem("fov", new DoubleTag(fov));
		camera.addItem("dof", new DoubleTag(dof));
		camera.addItem("infDof", new ByteTag(infDof ? 1 : 0));
		camera.addItem("focalOffset", new DoubleTag(focalOffset));
		return camera;
	}

	public void setPosition(Vector3d v) {
		pos.set(v);
		scene.refresh();
	}

	/**
	 * Set depth of field.
	 * 
	 * @param value
	 */
	public synchronized void setDof(double value) {
		dof = value;
		scene.refresh();
	}
	
	public double getDof() {
		return dof;
	}
	
	/**
	 * Set field of view in degrees.
	 * 
	 * @param value
	 */
	public synchronized void setFov(double value) {
		fov = value;
		scene.refresh();
	}
	
	public double getFov() {
		return fov;
	}
	
	public synchronized void setFocalOffset(double value) {
		focalOffset = value;
		scene.refresh();
	}
	
	public double getFocalOffset() {
		return focalOffset;
	}

	public synchronized void moveForward(double v) {
		Vector3d d = vectorPool[numThreads].get(0, -1, 0);
		cameraTransform.transform(d);
		cameraPos.scaleAdd(v, d, cameraPos);
		vectorPool[numThreads].dispose(d);
		
		scene.refresh();
	}
	
	public synchronized void moveBackward(double v) {
		Vector3d d = vectorPool[numThreads].get(0, -1, 0);
		cameraTransform.transform(d);
		cameraPos.scaleAdd(-v, d, cameraPos);
		vectorPool[numThreads].dispose(d);
		
		scene.refresh();
	}
	
	public synchronized void moveUp(double v) {
		cameraPos.scaleAdd(v, up, cameraPos);
		
		scene.refresh();
	}
	
	public synchronized void moveDown(double v) {
		cameraPos.scaleAdd(-v, up, cameraPos);
		
		scene.refresh();
	}
	
	public synchronized void strafeLeft(double v) {
		Vector3d d = vectorPool[numThreads].get(1, 0, 0);
		tmpTransform.rotY(yaw);
		tmpTransform.transform(d);
		Vector3d right = vectorPool[numThreads].get();
		right.cross(up, d);
		cameraPos.scaleAdd(-v, right, cameraPos);
		vectorPool[numThreads].dispose(right);
		vectorPool[numThreads].dispose(d);
		
		scene.refresh();
	}
	
	public synchronized void strafeRight(double v) {
		Vector3d d = vectorPool[numThreads].get(1, 0, 0);
		tmpTransform.rotY(yaw);
		tmpTransform.transform(d);
		Vector3d right = vectorPool[numThreads].get();
		right.cross(up, d);
		cameraPos.scaleAdd(v, right, cameraPos);
		vectorPool[numThreads].dispose(right);
		vectorPool[numThreads].dispose(d);
		
		scene.refresh();
	}
	
	public synchronized void rotateView(double yaw, double pitch) {
		double fovRad = (fov / 360) * Math.PI;
		this.yaw += yaw * fovRad;
		this.pitch += pitch * fovRad;
		
		this.pitch = Math.min(0, this.pitch);
		this.pitch = Math.max(-Math.PI, this.pitch);
		
		if (this.yaw > Math.PI * 2)
			this.yaw -= Math.PI * 2;
		else if (this.yaw < -Math.PI * 2)
			this.yaw += Math.PI * 2;
		
		scene.updateTransforms();
	}
	
}

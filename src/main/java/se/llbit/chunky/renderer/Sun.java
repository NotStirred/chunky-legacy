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

import se.llbit.math.Ray;
import se.llbit.math.Vector3d;
import se.llbit.nbt.CompoundTag;
import se.llbit.nbt.DoubleTag;

public class Sun {

	private final Scene scene;
	
	public static final double RADIUS = .03;
	public static final double HALO_COS = Math.cos(RADIUS+.02);
	public static final double ANGLE_COS = Math.cos(RADIUS);
	public static final double ANGLE_SIN = Math.sin(RADIUS);
	public static final double ANGLE_COS_SQ = ANGLE_COS * ANGLE_COS;
	public static final double SUN_WEIGHT =
		1 - Math.sqrt(1 - ANGLE_SIN*ANGLE_SIN);

	private static final double AMBIENT = .3;
	
	private static double INTENSITY = 1500;
	private static double SPEC_INTENSITY = 30.0 / INTENSITY;
	
	private double sunYaw = 0;
	private double sunPitch = Math.PI / 2.5;
	
	Vector3d su = new Vector3d();
	Vector3d sv = new Vector3d();
	Vector3d sw = new Vector3d();
	
	final Vector3d emittance;
	
	public Sun(Scene scene) {
		this.scene = scene;
		emittance = new Vector3d(INTENSITY, INTENSITY, INTENSITY);
		initSun();
	}
	
	public void set(Sun other) {
		sunYaw = other.sunYaw;
		sunPitch = other.sunPitch;
		emittance.set(other.emittance);
		initSun();
	}
	
	private void initSun() {
		double theta = sunYaw;
		double phi = sunPitch;
		sw.x = Math.cos(theta);
		sw.z = Math.sin(theta);
		double r = Math.sqrt(sw.x*sw.x + sw.z*sw.z);
		r = Math.abs(Math.cos(phi) / r);
		sw.x *= r;
		sw.z *= r;
		sw.y = Math.sin(phi);

		if (Math.abs(sw.x) > .1)
			su.set(0, 1, 0);
		else
			su.set(1, 0, 0);
		sv.cross(sw, su);
	}
	
	public CompoundTag store() {
		CompoundTag sunTag = new CompoundTag();
		sunTag.addItem("pitch", new DoubleTag(sunPitch));
		sunTag.addItem("yaw", new DoubleTag(sunYaw));
		CompoundTag sunEmittanceTag = new CompoundTag();
		sunEmittanceTag.addItem("red", new DoubleTag(emittance.x));
		sunEmittanceTag.addItem("green", new DoubleTag(emittance.y));
		sunEmittanceTag.addItem("blue", new DoubleTag(emittance.z));
		sunTag.addItem("emittance", sunEmittanceTag);
		return sunTag;
	}
	
	public void load(CompoundTag tag) {
		sunPitch = tag.get("pitch").doubleValue();
		sunYaw = tag.get("yaw").doubleValue();

		if (tag.get("emittance").isCompoundTag()) {
			CompoundTag emittanceTag = (CompoundTag) tag.get("emittance");
			emittance.x = emittanceTag.get("red").doubleValue();
			emittance.y = emittanceTag.get("green").doubleValue();
			emittance.z = emittanceTag.get("blue").doubleValue();
		}
	}

	public void setSunYaw(double value) {
		sunYaw = value;
		initSun();
		scene.refresh();
	}

	public void setSunPitch(double value) {
		sunPitch = value;
		initSun();
		scene.refresh();
	}

	public double getSunPitch() {
		return sunPitch;
	}

	public double getSunYaw() {
		return sunYaw;
	}

	public boolean intersect(Ray ray) {
		double dot = ray.d.x * sw.x + ray.d.y * sw.y + ray.d.z * sw.z;
		if (dot >= ANGLE_COS) {
			ray.color.x = emittance.x * SPEC_INTENSITY;
			ray.color.y = emittance.y * SPEC_INTENSITY;
			ray.color.z = emittance.z * SPEC_INTENSITY;
			ray.hit = true;
			return true;
		}
		return false;
	}
	
	public void flatShading(Ray ray) {
		double dot = ray.n.x * sw.x + ray.n.y * sw.y + ray.n.z * sw.z;
		dot = Math.max(AMBIENT, dot);
		ray.color.scale(dot);
	}
	
	public void setColor(java.awt.Color color) {
		emittance.x = INTENSITY * color.getRed() / 255.;
		emittance.y = INTENSITY * color.getGreen() / 255.;
		emittance.z = INTENSITY * color.getBlue() / 255.;
		scene.refresh();
	}
}

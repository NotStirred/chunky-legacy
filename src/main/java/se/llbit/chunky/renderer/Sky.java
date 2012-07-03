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

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import se.llbit.chunky.main.Chunky;
import se.llbit.math.Color;
import se.llbit.math.QuickMath;
import se.llbit.math.Ray;
import se.llbit.nbt.AnyTag;
import se.llbit.nbt.CompoundTag;
import se.llbit.nbt.DoubleTag;
import se.llbit.nbt.StringTag;
import se.llbit.util.ProgramProperties;

public class Sky {
	private BufferedImage skymap = null;
	private String skymapFileName = "";
	private Scene scene;
	private double rotation = 0;
	
	public Sky(Scene scene) {
		this.scene = scene;
	}
	
	public void loadSkyMap(String fileName) {
		skymapFileName = fileName;
		File sky = new File(skymapFileName);
		if (sky.exists()) {
			try {
				skymap = ImageIO.read(sky);
				ProgramProperties.setProperty("skymap", fileName);
			} catch (IOException e) {
				Chunky.logger.warning("Could not load skymap: " + fileName);
			}
		}
		scene.refresh();
	}
	
	public void set(Sky other) {
		skymapFileName = other.skymapFileName;
		skymap = other.skymap;
		rotation = other.rotation;
	}
	
	public synchronized void unsetSkymap() {
		skymapFileName = "";
		skymap = null;
		scene.refresh();
	}
	
	@SuppressWarnings("unused")
	private static final int SKYBOX = 1;
	private static BufferedImage top = null;//ImageLoader.get("top"+SKYBOX+".jpg");
	private static BufferedImage left = null;//ImageLoader.get("left"+SKYBOX+".jpg");
	private static BufferedImage right = null;//ImageLoader.get("right"+SKYBOX+".jpg");
	private static BufferedImage front = null;//ImageLoader.get("front"+SKYBOX+".jpg");
	private static BufferedImage back = null;//ImageLoader.get("back"+SKYBOX+".jpg");
	
	public void getSkyboxColor(Ray ray) {
		int face = 0;
		double tNear = Double.POSITIVE_INFINITY;
		double t1;
		double t2;
		if (ray.d.x != 0) {
			t1 = 1 / ray.d.x;
			t2 = Math.abs(t1);
			if (t2 < tNear) {
				tNear = t1;
				if (t1 > 0) {
					tNear = t1;
					face = 0;
				} else {
					tNear = t2;
					face = 1;
				}
			}
		}
		if (ray.d.y != 0) {
			t1 = Math.abs(1 / ray.d.y);
			if (t1 < tNear) {
				tNear = t1;
				face = 2;
			}
		}
		if (ray.d.z != 0) {
			t1 = 1 / ray.d.z;
			t2 = Math.abs(t1);
			if (t2 < tNear) {
				if (t1 > 0) {
					tNear = t1;
					face = 3;
				} else {
					tNear = t2;
					face = 4;
				}
			}
		}

		double x = ray.d.x * tNear;
		double y = ray.d.y * tNear;
		double z = ray.d.z * tNear;

		double u = 0, v = 0;
		BufferedImage texture = left;
		switch (face) {
			case 0:
				texture = right;
				v = 1 - (y / 2 + .5f);
				u = 1 - (z / 2 + .5f);
				break;
			case 1:
				texture = left;
				v = 1 - (y / 2 + .5f);
				u = z / 2 + .5f;
				break;
			case 2:
				texture = top;
				u = x / 2 + .5f;
				v = z / 2 + .5f;
				break;
			case 3:
				texture = front;
				u = x / 2 + .5f;
				v = 1 - (y / 2 + .5f);
				break;
			case 4:
				texture = back;
				u = 1 - (x / 2 + .5f);
				v = 1 - (y / 2 + .5f);
				break;
		}
		int rgb = texture.getRGB((int) (u * (texture.getWidth() - 1) + .5f),
				(int) (v * (texture.getHeight() - 1) + .5f));
		Color.getRGBComponents(rgb, ray.color);
		ray.hit = true;
	}

	/**
	 * Panormaic skymap color
	 * @param ray
	 * @param blackBelowHorizon
	 */
	public void getSkyPanoramaColor(Ray ray, boolean blackBelowHorizon) {
		if (blackBelowHorizon && ray.d.y < 0) {
			ray.color.set(0, 0, 0, 1);
			ray.hit = true;
			return;
		} else if (skymap == null) {
			scene.sun().skylight(ray);
			ray.hit = true;
			return;
		}
		double r = ray.d.z * ray.d.z + ray.d.x * ray.d.x;
		double theta = 0;
		if (r > Ray.EPSILON)
			theta = Math.asin(ray.d.z / Math.sqrt(r));
		if (ray.d.x < 0)
			theta = Math.PI - theta;
		theta += rotation;
		if (theta > 2 * Math.PI || theta < 0) {
			theta = theta % (2 * Math.PI);
			if (theta < 0)
				theta += 2 * Math.PI;
		}
		double phi = Math.abs(Math.asin(ray.d.y));
		int x = (int) ((theta / (2*Math.PI)) * (skymap.getWidth() - 1) + .5f);
		int y = (int) ((1 - (2 * phi / Math.PI)) * (skymap.getHeight() - 1) + .5f);
		int rgb = skymap.getRGB(x, y);
		Color.getRGBComponents(rgb, ray.color);
		ray.hit = true;
		
		double b = phi - scene.sun().getSunPitch() + Sun.RADIUS*4; 
		if (b >= 0 && b < Sun.RADIUS*8) {
			double sunTheta = scene.sun().getSunYaw();
			double wx = Math.cos(sunTheta);
			double wz = Math.sin(sunTheta);
			r = Math.sqrt(wx*wx + wz*wz);
			r = Math.abs(Math.cos(phi) / r);
			wx *= r;
			wz *= r;
			double wy = ray.d.y;
			double a = Math.acos(wx * ray.d.x + wy * ray.d.y + wz * ray.d.z) + Sun.RADIUS*4; 
			if (a >= 0 && a < Sun.RADIUS*8) {
				theta = a / (Sun.RADIUS*8);
				phi = b / (Sun.RADIUS*8);
				x = (int) (theta * (Sun.texture.getWidth() - 1) + .5f);
				y = (int) (phi * (Sun.texture.getHeight() - 1) + .5f);
				rgb = Sun.texture.getRGB(x, y);
				Color.getRGBComponents(rgb, ray.color);
			}
		}
	}
	
	/**
	 * Bilinear interpolated panoramic skymap color
	 * @param ray
	 * @param blackBelowHorizon
	 */
	public void getSkyPanoramaColorInterpolated(Ray ray, boolean blackBelowHorizon) {
		if (blackBelowHorizon && ray.d.y < 0) {
			ray.color.set(0, 0, 0, 1);
			ray.hit = true;
			return;
		} else if (scene.sun().intersect(ray)) {
			return;
		} else if (skymap == null) {
			scene.sun().skylight(ray);
			ray.hit = true;
			return;
		}
		double r = ray.d.z * ray.d.z + ray.d.x * ray.d.x;
		double theta = 0;
		if (r > Ray.EPSILON)
			theta = Math.asin(ray.d.z / Math.sqrt(r));
		if (ray.d.x < 0)
			theta = Math.PI - theta;
		theta += rotation;
		if (theta > 2 * Math.PI || theta < 0) {
			theta = theta % (2 * Math.PI);
			if (theta < 0)
				theta += 2 * Math.PI;
		}
		double phi = Math.abs(Math.asin(ray.d.y));
		theta /= 2 * Math.PI;
		phi /= Math.PI / 2;
		phi = 1 - phi;
		int w = skymap.getWidth();
		int h = skymap.getHeight()-1;
		double x = theta * w;
		double y = phi * h;
		double weight;
		int rgb;
		int fx = QuickMath.floor(x);
		int cx = QuickMath.ceil(x);
		int fy = QuickMath.floor(y);
		int cy = QuickMath.ceil(y);
		
		rgb = skymap.getRGB(fx % w, fy);
		weight = (1 - (y-fy)) * (1 - (x-fx));
		ray.color.x = weight * (0xFF & (rgb >> 16)) / 255.0;
		ray.color.y = weight * (0xFF & (rgb >> 8)) / 255.0;
		ray.color.z = weight * (0xFF & rgb) / 255.0;
		rgb = skymap.getRGB(cx % w, fy);
		weight = (1 - (y-fy)) * (1 - (cx-x));
		ray.color.x += weight * (0xFF & (rgb >> 16)) / 255.0;
		ray.color.y += weight * (0xFF & (rgb >> 8)) / 255.0;
		ray.color.z += weight * (0xFF & rgb) / 255.0;
		rgb = skymap.getRGB(fx % w, cy);
		weight = (1 - (cy-y)) * (1 - (x-fx));
		ray.color.x += weight * (0xFF & (rgb >> 16)) / 255.0;
		ray.color.y += weight * (0xFF & (rgb >> 8)) / 255.0;
		ray.color.z += weight * (0xFF & rgb) / 255.0;
		rgb = skymap.getRGB(cx % w, cy);
		weight = (1 - (cy-y)) * (1 - (cx-x));
		ray.color.x += weight * (0xFF & (rgb >> 16)) / 255.0;
		ray.color.y += weight * (0xFF & (rgb >> 8)) / 255.0;
		ray.color.z += weight * (0xFF & rgb) / 255.0;
		ray.hit = true;
	}

	public void getSkyColor4(Ray ray, boolean blackBelowHorizon) {
		if (scene.sun().intersect(ray))
			return;
		else
			getSkyPanoramaColor(ray, blackBelowHorizon);
	}

	public void setRotation(double value) {
		rotation = value;
		scene.refresh();
	}
	
	public double getRotation() {
		return rotation;
	}

	/**
	 * Load sky description from world tag
	 * @param worldTag
	 */
	public void load(CompoundTag worldTag) {
		loadSkyMap(worldTag.get("skymapFileName").stringValue());
		AnyTag rotationTag = worldTag.get("skyYaw");
		if (!rotationTag.isError()) {
			rotation = rotationTag.doubleValue();;
		}
	}

	/**
	 * Save sky description to world tag
	 * @param worldTag
	 */
	public void save(CompoundTag worldTag) {
		worldTag.addItem("skymapFileName", new StringTag(skymapFileName));
		worldTag.addItem("skyYaw", new DoubleTag(rotation));
	}
}

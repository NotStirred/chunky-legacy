/* Copyright (c) 2010-2012 Jesper Öqvist <jesper@llbit.se>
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
package se.llbit.chunky.octree;

import java.awt.image.BufferedImage;
import java.util.Random;
import java.util.Stack;

import javax.vecmath.Vector3f;

import se.llbit.chunky.meta.Color;
import se.llbit.chunky.meta.Ray;
import se.llbit.chunky.meta.Ray.RayPool;
import se.llbit.chunky.meta.VectorPool;
import se.llbit.chunky.world.Block;
import se.llbit.chunky.world.BlockType;
import se.llbit.chunky.world.Wool;
import se.llbit.resources.ImageLoader;

/**
 * Octree. Only thread safe if you finish twiddling with it before
 * you start tracing rays in it!
 * 
 * @author Jesper Öqvist (jesper@llbit.se)
 */
public class Octree {

	private class OctNode {
		public int type;
		public OctNode[] children;

		public OctNode(int type) {
			this.type = type;
		}

		public void subdivide() {
			children = new OctNode[8];
			children[0] = new OctNode(type);
			children[1] = new OctNode(type);
			children[2] = new OctNode(type);
			children[3] = new OctNode(type);
			children[4] = new OctNode(type);
			children[5] = new OctNode(type);
			children[6] = new OctNode(type);
			children[7] = new OctNode(type);
			type = -1;
		}

		public void merge(int newType) {
			type = newType;
			children = null;

		}
	}

	private int levels;
	private OctNode root;
	private OctNode cache;
	private int cx = 0;
	private int cy = 0;
	private int cz = 0;
	private int cacheLevel;

	/**
	 * Create a new Octree. The dimensions of the Octree
	 * are 2^levels.
	 * @param levels The number of levels in the Octree.
	 */
	public Octree(int levels) {
		this.levels = levels;
		root = new OctNode(0);
		flushCache();
	}

	private Stack<OctNode> parents = new Stack<OctNode>();

	/**
	 * Set the voxel type at the given coordinates.
	 * 
	 * @param type The new voxel type to be set
	 * @param x
	 * @param y
	 * @param z
	 */
	public synchronized void set(int type, int x, int y, int z) {
		parents.clear();
		OctNode node = root;
		for (int i = levels-1; i >= 0; --i) {
			parents.add(node);

			if (node.type == type) {
				return;
			} else if (node.type != -1) {
				node.subdivide();
				parents.clear();
			}

			int xbit = 0x01 & (x >> i);
			int ybit = 0x01 & (y >> i);
			int zbit = 0x01 & (z >> i);
			node = node.children[(xbit<<2) | (ybit<<1) | zbit];

		}
		node.type = type;

		// apply changes
		int parentLevel = 0;
		for (int i = parents.size()-1; i >= 0; --i, ++parentLevel) {
			OctNode parent = parents.pop();

			boolean allSame = true;
			for (OctNode child: parent.children) {
				if (child.type != node.type) {
					allSame = false;
					break;
				}
			}

			if (allSame) {
				parent.merge(node.type);
				if (parentLevel > cacheLevel)
					flushCache();
			} else {
				break;
			}
		}

	}

	/**
	 * @param x
	 * @param y
	 * @param z
	 * @return The voxel type at the given coordinates
	 */
	public synchronized int get(int x, int y, int z) {
		if (cache != root && ((x >>> cacheLevel) != cx ||
					(y >>> cacheLevel) != cy ||
					(z >>> cacheLevel) != cz))
			flushCache();

		int level = cacheLevel;
		for (; level >= 0; --level) {
			if (cache.type != -1)
				break;

			int xbit = 0x01 & (x >> level);
			int ybit = 0x01 & (y >> level);
			int zbit = 0x01 & (z >> level);
			cache = cache.children[(xbit<<2) | (ybit<<1) | zbit];
			cacheLevel = level;
		}
		cx = x >>> cacheLevel;
		cy = y >>> cacheLevel;
		cz = z >>> cacheLevel;
		return cache.type;
	}

	private synchronized void flushCache() {
		cache = root;
		cacheLevel = levels-1;
		cx = 0;
		cy = 0;
		cz = 0;
	}

	private static final float EPSILON = 0.000005f;
	private static final float RAY_OFFSET = 0.0001f;

	/**
	 * Test whether the ray intersects any voxel before exiting the Octree.
	 * @param ray the ray
	 * @return <code>true</code> if the ray intersects a voxel
	 */
	public boolean intersect(Ray ray) {

		while (true) {
			Vector3f d = ray.d;

			int x = (int) Math.floor(ray.o.x);
			int y = (int) Math.floor(ray.o.y);
			int z = (int) Math.floor(ray.o.z);

			if (Math.abs(x) >= (1<<levels-1)
					|| Math.abs(y) >= (1<<levels-1)
					|| Math.abs(z) >= (1<<levels-1) ) {
				ray.currentMaterial = Block.AIR.id;
				return false;// outside of octree!
			}

			OctNode node = root;
			int level = levels-1;
			for (int i = level; node.type == -1 && i >= 0; --i) {
				level = i;
				int xbit = 0x01 & (x >> level);
				int ybit = 0x01 & (y >> level);
				int zbit = 0x01 & (z >> level);
				node = node.children[(xbit<<2) | (ybit<<1) | zbit];
			}

			if (ray.currentMaterial == -1) {
				ray.prevMaterial = 0;
				ray.currentMaterial = node.type;
			}

			if (BlockType.internalIntersect.contains(node.type & 0xFF)) {

				ray.prevMaterial = ray.currentMaterial;
				ray.currentMaterial = node.type;

				if (getInternalIntersection(ray)) {
					return true;
				} else {
					float tNear = Float.POSITIVE_INFINITY;
					float t1, t2;
					if (d.x != 0) {
						t1 = (x - ray.intersection.x) / d.x;
						t2 = ((x+1) - ray.intersection.x) / d.x;
						if (t1 > EPSILON && t1 < tNear) {
							tNear = t1;
							ray.intersectionNormal.x = 1;
							ray.intersectionNormal.y = 0;
							ray.intersectionNormal.z = 0;
						}
						if (t2 > EPSILON && t2 < tNear) {
							tNear = t2;
							ray.intersectionNormal.x = -1;
							ray.intersectionNormal.y = 0;
							ray.intersectionNormal.z = 0;
						}
					}
					if (d.y != 0) {
						t1 = (y - ray.intersection.y) / d.y;
						t2 = ((y+1) - ray.intersection.y) / d.y;
						if (t1 > EPSILON && t1 < tNear) {
							tNear = t1;
							ray.intersectionNormal.x = 0;
							ray.intersectionNormal.y = 1;
							ray.intersectionNormal.z = 0;
						}
						if (t2 > EPSILON && t2 < tNear) {
							tNear = t2;
							ray.intersectionNormal.x = 0;
							ray.intersectionNormal.y = -1;
							ray.intersectionNormal.z = 0;
						}
					}
					if (d.z != 0) {
						t1 = (z - ray.intersection.z) / d.z;
						t2 = ((z+1) - ray.intersection.z) / d.z;
						if (t1 > EPSILON && t1 < tNear) {
							tNear = t1;
							ray.intersectionNormal.x = 0;
							ray.intersectionNormal.y = 0;
							ray.intersectionNormal.z = 1;
						}
						if (t2 > EPSILON && t2 < tNear) {
							tNear = t2;
							ray.intersectionNormal.x = 0;
							ray.intersectionNormal.y = 0;
							ray.intersectionNormal.z = -1;
						}
					}

					ray.o.x = ray.intersection.x + d.x * (tNear + RAY_OFFSET);
					ray.o.y = ray.intersection.y + d.y * (tNear + RAY_OFFSET);
					ray.o.z = ray.intersection.z + d.z * (tNear + RAY_OFFSET);

					ray.intersection.x = ray.intersection.x + d.x * tNear;
					ray.intersection.y = ray.intersection.y + d.y * tNear;
					ray.intersection.z = ray.intersection.z + d.z * tNear;
					continue;
				}
			}

			if (node.type != ray.currentMaterial) {
				ray.prevMaterial = ray.currentMaterial;
				ray.currentMaterial = node.type;
				getIntersectionColor(ray);
				return true;
			}

			int nx = x >>> level;
			int ny = y >>> level;
			int nz = z >>> level;

			float tNear = Float.POSITIVE_INFINITY;
			float t1, t2;
			if (d.x != 0) {
				t1 = ((nx<<level) - ray.intersection.x) / d.x;
				t2 = (((nx+1)<<level) - ray.intersection.x) / d.x;
				if (t1 > EPSILON && t1 < tNear) {
					tNear = t1;
					ray.intersectionNormal.x = 1;
					ray.intersectionNormal.y = 0;
					ray.intersectionNormal.z = 0;
				}
				if (t2 > EPSILON && t2 < tNear) {
					tNear = t2;
					ray.intersectionNormal.x = -1;
					ray.intersectionNormal.y = 0;
					ray.intersectionNormal.z = 0;
				}
			}
			if (d.y != 0) {
				t1 = ((ny<<level) - ray.intersection.y) / d.y;
				t2 = (((ny+1)<<level) - ray.intersection.y) / d.y;
				if (t1 > EPSILON && t1 < tNear) {
					tNear = t1;
					ray.intersectionNormal.x = 0;
					ray.intersectionNormal.y = 1;
					ray.intersectionNormal.z = 0;
				}
				if (t2 > EPSILON && t2 < tNear) {
					tNear = t2;
					ray.intersectionNormal.x = 0;
					ray.intersectionNormal.y = -1;
					ray.intersectionNormal.z = 0;
				}
			}
			if (d.z != 0) {
				t1 = ((nz<<level) - ray.intersection.z) / d.z;
				t2 = (((nz+1)<<level) - ray.intersection.z) / d.z;
				if (t1 > EPSILON && t1 < tNear) {
					tNear = t1;
					ray.intersectionNormal.x = 0;
					ray.intersectionNormal.y = 0;
					ray.intersectionNormal.z = 1;
				}
				if (t2 > EPSILON && t2 < tNear) {
					tNear = t2;
					ray.intersectionNormal.x = 0;
					ray.intersectionNormal.y = 0;
					ray.intersectionNormal.z = -1;
				}
			}

			// add small offset past the intersection to avoid
		// recursion to the same octree node!
			ray.o.x = ray.intersection.x + d.x * (tNear + RAY_OFFSET);
			ray.o.y = ray.intersection.y + d.y * (tNear + RAY_OFFSET);
			ray.o.z = ray.intersection.z + d.z * (tNear + RAY_OFFSET);

			ray.intersection.x = ray.intersection.x + d.x * tNear;
			ray.intersection.y = ray.intersection.y + d.y * tNear;
			ray.intersection.z = ray.intersection.z + d.z * tNear;
		}
	}

	/**
	 * @param d
	 * @param o
	 * @return color
	 */
	public void quickTrace(Vector3f d, Vector3f o, float[] color,
			RayPool queue) {

		Ray ray = queue.get();
		ray.d.set(d);
		ray.o.set(o);
		ray.intersection.set(o);

		while (intersect(ray)) {
			if (ray.currentMaterial != 0)
				break;
		}

		if (ray.currentMaterial == 0) {

			getSkyColor4(ray);

		}

		color[0] = ray.color[0];
		color[1] = ray.color[1];
		color[2] = ray.color[2];

		queue.dispose(ray);
	}

	public void pathTrace(Vector3f d, Vector3f o,
			Vector3f light, float lightIntensity, float ambientIntensity,
			float[] color, float[] buf1, float[] buf2, RayPool pool,
			VectorPool vectorPool, Random random) {

		Ray ray = pool.get();
		ray.d.set(d);
		ray.o.set(o);
		ray.intersection.set(o);

		pathTrace(ray, pool, vectorPool, random, 1);

		if (ray.hit) {
			color[0] = ray.color[0];
			color[1] = ray.color[1];
			color[2] = ray.color[2];
		} else {
			color[0] = color[1] = color[2] = 0;
		}
		pool.dispose(ray);
	}

	private void getIntersectionColor(Ray ray) {

		if (ray.currentMaterial == 0) {
			ray.color[0] = 1;
			ray.color[1] = 1;
			ray.color[2] = 1;
			ray.color[3] = 0;
			return;
		}

		int x = (int) Math.floor(ray.intersection.x);
		int y = (int) Math.floor(ray.intersection.y);
		int z = (int) Math.floor(ray.intersection.z);

		float u, v;
		Block block = ray.getCurrentBlock();
		int rgb;
		if (ray.intersectionNormal.y != 0) {
			u = ray.intersection.x - x;
			v = ray.intersection.z - z;
			if (ray.intersectionNormal.y > 0)
				rgb = block.getTopColor(u, v);
			else
				rgb = block.getBottomColor(u, v);
		} else if (ray.intersectionNormal.x != 0) {
			v = 1 - (ray.intersection.y - y);
			u = (ray.intersection.z - z);
			rgb = block.getSideColor(u, v);
		} else {
			u = ray.intersection.x - x;
			v = 1 - (ray.intersection.y - y);
			if (ray.intersectionNormal.z > 0)
				rgb = block.getFrontColor(u, v);
			else
				rgb = block.getSideColor(u, v);
		}

		switch (block) {
			case WOOL:
				Color.getRGBAComponents(rgb, ray.color);
				int woolColor = Wool.woolColor[ray.getBlockMetadata()];
				ray.color[0] *= (0xFF & (woolColor >> 16)) / 255.f;
				ray.color[1] *= (0xFF & (woolColor >> 8)) / 255.f;
				ray.color[2] *= (0xFF & woolColor) / 255.f;
				break;
			case WOODENDOOR:
			case IRONDOOR:
				int data = ray.getBlockMetadata();
				if ((data & 8) == 0) {
					rgb = block.getBottomColor(u, v);
				}
				Color.getRGBAComponents(rgb, ray.color);
				break;
			default:
				Color.getRGBAComponents(rgb, ray.color);
		}
	}
	
	public void pathTrace(Ray ray, RayPool pool,
			VectorPool vectorPool, Random random, int direct) {
		while (true) {

			if (!intersect(ray))
				break;

			Ray reflected = pool.get();

			float pSpecular = 0;

			if (BlockType.shiny.contains(ray.getCurrentBlockType()))
				pSpecular = 0.31f;

			float pDiffuse = ray.color[3];

			float weight;

			if (BlockType.shiny.contains(ray.getCurrentBlockType()) &&
					random.nextFloat() < pSpecular) {

				getReflectedRay(ray, reflected);

				if (!kill(reflected, random)) {
					pathTrace(reflected, pool, vectorPool, random, 1);
					if (reflected.hit) {
						ray.color[0] *= reflected.color[0];
						ray.color[1] *= reflected.color[1];
						ray.color[2] *= reflected.color[2];
						ray.hit = true;
					}
				}

			} else {

				if (random.nextFloat() < pDiffuse) {

					reflected.set(ray);
					if (!kill(reflected, random)) {

						float[] color = new float[3];
						float[] emittance = new float[3];
						float[] e = new float[3];

						/*if (BlockType.emitter.contains(
									ray.getCurrentBlockType())) {

							emittance[0] = ray.color[0] * 14;
							emittance[1] = ray.color[1] * 14;
							emittance[2] = ray.color[2] * 14;
						} else */{
							color[0] = ray.color[0];
							color[1] = ray.color[1];
							color[2] = ray.color[2];
						}


						float eps1 = random.nextFloat();
						float eps2 = random.nextFloat();
						float cos_a = 1-eps1 + eps1*sun_angle_cos;
						float sin_a = (float) Math.sqrt(1 - sun_angle_cos*sun_angle_cos);
						float phi = (float) (2 * Math.PI * eps2);

						Vector3f u = vectorPool.get(su);
						Vector3f v = vectorPool.get(sv);
						Vector3f w = vectorPool.get(sw);

						u.scale((float) Math.cos(phi)*sin_a);
						v.scale((float) Math.sin(phi)*sin_a);
						w.scale(cos_a);

						reflected.d.add(u, v);
						reflected.d.add(w);
						reflected.d.normalize();
						
						if (reflected.d.dot(ray.intersectionNormal) > 0) {
						
							reflected.o.scaleAdd(RAY_OFFSET, reflected.d, reflected.intersection);
							reflected.intersection.set(reflected.o);
							reflected.prevMaterial = ray.prevMaterial;
							reflected.currentMaterial = ray.prevMaterial;
	
							boolean intersected = true;
							while (BlockType.internalIntersect.contains(reflected.getCurrentBlockType())) {
								if (!intersect(reflected))
									intersected = false;
								if ((reflected.prevMaterial & 0xFF) == (reflected.getCurrentBlockType()))
									break;
							}
							while (reflected.currentMaterial == 0) {
								if (!intersect(reflected)) {
									intersected = false;
									break;
								}
							}
							
							if (!intersected) {
								weight = 2 * (1-sun_angle_cos) * sun_emittance
										* reflected.d.dot(ray.intersectionNormal);
								e[0] = color[0] * weight;
								e[1] = color[1] * weight;
								e[2] = color[2] * weight;
								ray.hit = true;
							}
						}

						getDiffuseReflectedRay(ray, reflected, random);

						pathTrace(reflected, pool, vectorPool, random, 0);
						if (reflected.hit) {
							ray.color[0] = emittance[0] * direct + e[0]
								+ color[0] * reflected.color[0];
							ray.color[1] = emittance[1] * direct + e[1]
								+ color[1] * reflected.color[1];
							ray.color[2] = emittance[2] * direct + e[2]
								+ color[2] * reflected.color[2];
							ray.hit = true;
						}
					}

				} else {

					float n1 = ray.getPrevBlock().refractionIndex;
					float n2 = ray.getCurrentBlock().refractionIndex;
					if (n1 != n2) {
						// refraction
						float n1n2 = n1 / n2;
						float t1 = - ray.intersectionNormal.dot(ray.d);
						float radicand = 1 - n1n2*n1n2 * (1 - t1*t1);
						if (radicand < EPSILON) {
							// total internal reflection
							getReflectedRay(ray, reflected);
							if (!kill(reflected, random)) {
								pathTrace(reflected, pool, vectorPool, random, 1);
								if (reflected.hit) {
									ray.color[0] = reflected.color[0];
									ray.color[1] = reflected.color[1];
									ray.color[2] = reflected.color[2];
									ray.hit = true;
								}
							}
						} else {
							Ray refracted = pool.get(ray);
							if (!kill(refracted, random)) {
								float t2 = (float) Math.sqrt(radicand);
								if (t1 > 0) {
									refracted.d.x = n1n2*ray.d.x + (n1n2*t1 - t2)*ray.intersectionNormal.x;
									refracted.d.y = n1n2*ray.d.y + (n1n2*t1 - t2)*ray.intersectionNormal.y;
									refracted.d.z = n1n2*ray.d.z + (n1n2*t1 - t2)*ray.intersectionNormal.z;
								} else {
									refracted.d.x = n1n2*ray.d.x - (n1n2*t1 - t2)*ray.intersectionNormal.x;
									refracted.d.y = n1n2*ray.d.y - (n1n2*t1 - t2)*ray.intersectionNormal.y;
									refracted.d.z = n1n2*ray.d.z - (n1n2*t1 - t2)*ray.intersectionNormal.z;
								}
								
								refracted.d.normalize();
								
								refracted.o.x = refracted.intersection.x + refracted.d.x * RAY_OFFSET;
								refracted.o.y = refracted.intersection.y + refracted.d.y * RAY_OFFSET;
								refracted.o.z = refracted.intersection.z + refracted.d.z * RAY_OFFSET;
								refracted.intersection.set(refracted.o);
								
								float a = (n1n2 - 1);
								float b = (n1n2 + 1);
								float R0 = a*a/(b*b);
								float c = 1 + ray.d.dot(ray.intersectionNormal);
								float Re = R0 + (1-R0)*c*c*c*c*c;
								float tr = 1-Re;
								float p =.25f +.5f*Re;
								float RP=Re/p;
								float TP=tr/(1-p);
		
								if (ray.rayDepth < 3) {
									if (random.nextFloat() < p) {
										getReflectedRay(ray, reflected);
										pathTrace(reflected, pool, vectorPool, random, 1);
										if (reflected.hit) {
											ray.color[0] = reflected.color[0] * RP;
											ray.color[1] = reflected.color[1] * RP;
											ray.color[2] = reflected.color[2] * RP;
											ray.hit = true;
										}
									} else {
										pathTrace(refracted, pool, vectorPool, random, 1);
										if (refracted.hit) {
											ray.color[0] = refracted.color[0] * TP;
											ray.color[1] = refracted.color[1] * TP;
											ray.color[2] = refracted.color[2] * TP;
											ray.hit = true;
										}
									}
								} else {
									getReflectedRay(ray, reflected);
									pathTrace(reflected, pool, vectorPool, random, 1);
									pathTrace(refracted, pool, vectorPool, random, 1);
									ray.color[0] = reflected.color[0] * Re + refracted.color[0] * tr;
									ray.color[1] = reflected.color[1] * RP + refracted.color[1] * tr;
									ray.color[2] = reflected.color[2] * RP + refracted.color[2] * tr;
									ray.hit = reflected.hit || refracted.hit;
								}
	//								pathTrace(refracted, pool, vectorPool, random, 1);
	//								ray.color[0] = refracted.color[0];
	//								ray.color[1] = refracted.color[1];
	//								ray.color[2] = refracted.color[2];
	//								ray.attenuation = refracted.attenuation;
								
							}
							pool.dispose(refracted);
						}
					} else {
						Ray transmitted = pool.get(ray);
						transmitted.o.x = transmitted.intersection.x + transmitted.d.x * RAY_OFFSET;
						transmitted.o.y = transmitted.intersection.y + transmitted.d.y * RAY_OFFSET;
						transmitted.o.z = transmitted.intersection.z + transmitted.d.z * RAY_OFFSET;
						transmitted.intersection.set(transmitted.o);

						pathTrace(transmitted, pool, vectorPool, random, 1);
						if (transmitted.hit) {
							ray.color[0] = transmitted.color[0];
							ray.color[1] = transmitted.color[1];
							ray.color[2] = transmitted.color[2];
							ray.hit = true;
						}
						
						pool.dispose(transmitted);
					}
				}
			}

			pool.dispose(reflected);
			return;

		}

		// sky color
		getSkyColorPanoramic(ray);
	}

	private boolean getInternalIntersection(Ray ray) {
		boolean miss = true;
		float t1, t2, t3, t4;
		float u,v;
		float tNear = Float.POSITIVE_INFINITY;

		int x = (int) Math.floor(ray.o.x);
		int y = (int) Math.floor(ray.o.y);
		int z = (int) Math.floor(ray.o.z);

		int data;

		Block texture = ray.getCurrentBlock();
		switch (texture) {
			case LILYPAD:
			case MINECARTTRACKS:

				if (ray.d.y != 0) {

					t1 =  (y - ray.intersection.y) / ray.d.y;
					if (t1 >= 0) {

						u = (ray.intersection.x - x) + ray.d.x * t1;
						v = (ray.intersection.z - z) + ray.d.z * t1;

						if (u >= 0 && u <= 1 && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = 1;
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t1;
							}
						}
					}
				}

				break;

			case LADDER:

				data = ray.getBlockMetadata();
				if (data == 0x4 || data == 0x5) {
					if (ray.d.x != 0) {
						if (data == 0x4) {
							t1 =  (x + 1 - ray.intersection.x) / ray.d.x;
						} else {
							t1 =  (x - ray.intersection.x) / ray.d.x;
						}
						if (t1 >= 0 && t1 < tNear) {
							u = (ray.intersection.z - z) + ray.d.z * t1;
							v = (ray.intersection.y - y) + ray.d.y * t1;

							if (u >= 0 && u <= 1 && v > 0 && v <= 1) {
								int rgb = texture.getFrontColor(u, 1-v);
								if ((rgb >>> 24) / 255.f > 0) {
									Color.getRGBAComponents(rgb, ray.color);
									ray.intersectionNormal.x = -Math.signum(ray.d.x);
									ray.intersectionNormal.y = 0;
									ray.intersectionNormal.z = 0;
									miss = false;
									tNear = t1;
								}
							}
						}
					}
				} else {

					if (ray.d.z != 0) {
						if (data == 0x2) {
							t1 =  (z + 1 - ray.intersection.z) / ray.d.z;
						} else {
							t1 =  (z - ray.intersection.z) / ray.d.z;
						}
						if (t1 >= 0 && t1 < tNear) {
							u = (ray.intersection.x - x) + ray.d.x * t1;
							v = (ray.intersection.y - y) + ray.d.y * t1;

							if (u >= 0 && u <= 1 && v > 0 && v <= 1) {
								int rgb = texture.getFrontColor(u, 1-v);
								if ((rgb >>> 24) / 255.f > 0) {
									Color.getRGBAComponents(rgb, ray.color);
									ray.intersectionNormal.x = 0;
									ray.intersectionNormal.y = 0;
									ray.intersectionNormal.z = -Math.signum(ray.d.z);
									miss = false;
									tNear = t1;
								}
							}
						}
					}
				}

				break;

			case VINES:

				data = ray.getBlockMetadata();
				if ((data & 2) != 0) {
					if (ray.d.x != 0) {
						t1 =  (x - ray.intersection.x) / ray.d.x;
						if (t1 >= 0 && t1 < tNear) {
							u = (ray.intersection.z - z) + ray.d.z * t1;
							v = (ray.intersection.y - y) + ray.d.y * t1;

							if (u >= 0 && u <= 1 && v > 0 && v <= 1) {
								int rgb = texture.getFrontColor(u, 1-v);
								if ((rgb >>> 24) / 255.f > 0) {
									Color.getRGBAComponents(rgb, ray.color);
									ray.intersectionNormal.x = -Math.signum(ray.d.x);
									ray.intersectionNormal.y = 0;
									ray.intersectionNormal.z = 0;
									miss = false;
									tNear = t1;
								}
							}
						}
					}
				}
				if ((data & 8) != 0) {
					if (ray.d.x != 0) {
						t1 =  (x + 1 - ray.intersection.x) / ray.d.x;
						if (t1 >= 0 && t1 < tNear) {
							u = (ray.intersection.z - z) + ray.d.z * t1;
							v = (ray.intersection.y - y) + ray.d.y * t1;

							if (u >= 0 && u <= 1 && v > 0 && v <= 1) {
								int rgb = texture.getFrontColor(u, 1-v);
								if ((rgb >>> 24) / 255.f > 0) {
									Color.getRGBAComponents(rgb, ray.color);
									ray.intersectionNormal.x = -Math.signum(ray.d.x);
									ray.intersectionNormal.y = 0;
									ray.intersectionNormal.z = 0;
									miss = false;
									tNear = t1;
								}
							}
						}
					}
				}
				if ((data & 1) != 0){
					if (ray.d.z != 0) {
						t1 =  (z + 1 - ray.intersection.z) / ray.d.z;
						if (t1 >= 0 && t1 < tNear) {
							u = (ray.intersection.x - x) + ray.d.x * t1;
							v = (ray.intersection.y - y) + ray.d.y * t1;

							if (u >= 0 && u <= 1 && v > 0 && v <= 1) {
								int rgb = texture.getFrontColor(u, 1-v);
								if ((rgb >>> 24) / 255.f > 0) {
									Color.getRGBAComponents(rgb, ray.color);
									ray.intersectionNormal.x = 0;
									ray.intersectionNormal.y = 0;
									ray.intersectionNormal.z = -Math.signum(ray.d.z);
									miss = false;
									tNear = t1;
								}
							}
						}
					}
				}
				if ((data & 4) != 0){
					if (ray.d.z != 0) {
						t1 =  (z - ray.intersection.z) / ray.d.z;
						if (t1 >= 0 && t1 < tNear) {
							u = (ray.intersection.x - x) + ray.d.x * t1;
							v = (ray.intersection.y - y) + ray.d.y * t1;

							if (u >= 0 && u <= 1 && v > 0 && v <= 1) {
								int rgb = texture.getFrontColor(u, 1-v);
								if ((rgb >>> 24) / 255.f > 0) {
									Color.getRGBAComponents(rgb, ray.color);
									ray.intersectionNormal.x = 0;
									ray.intersectionNormal.y = 0;
									ray.intersectionNormal.z = -Math.signum(ray.d.z);
									miss = false;
									tNear = t1;
								}
							}
						}
					}
				}

				break;

			case WALLSIGN:

				texture = Block.WOODENPLANKS;

				data = ray.getBlockMetadata();
				if (data == 0x4 || data == 0x5) {
					if (ray.d.x != 0) {
						if (data == 0x4) {
							t1 =  (x + 1 - ray.intersection.x) / ray.d.x;
						} else {
							t1 =  (x - ray.intersection.x) / ray.d.x;
						}
						if (t1 >= 0 && t1 < tNear) {
							u = (ray.intersection.z - z) + ray.d.z * t1;
							v = (ray.intersection.y - y) + ray.d.y * t1;

							if (u >= 0 && u <= 1 && v > .2f && v <= .8f) {
								int rgb = texture.getFrontColor(u, 1-v);
								if ((rgb >>> 24) / 255.f > 0) {
									Color.getRGBAComponents(rgb, ray.color);
									ray.intersectionNormal.x = -Math.signum(ray.d.x);
									ray.intersectionNormal.y = 0;
									ray.intersectionNormal.z = 0;
									miss = false;
									tNear = t1;
								}
							}
						}
					}
				} else {

					if (ray.d.z != 0) {
						if (data == 0x2) {
							t1 =  (z + 1 - ray.intersection.z) / ray.d.z;
						} else {
							t1 =  (z - ray.intersection.z) / ray.d.z;
						}
						if (t1 >= 0 && t1 < tNear) {
							u = (ray.intersection.x - x) + ray.d.x * t1;
							v = (ray.intersection.y - y) + ray.d.y * t1;

							if (u >= 0 && u <= 1 && v > .2f && v <= .8f) {
								int rgb = texture.getFrontColor(u, 1-v);
								if ((rgb >>> 24) / 255.f > 0) {
									Color.getRGBAComponents(rgb, ray.color);
									ray.intersectionNormal.x = 0;
									ray.intersectionNormal.y = 0;
									ray.intersectionNormal.z = -Math.signum(ray.d.z);
									miss = false;
									tNear = t1;
								}
							}
						}
					}
				}

				break;

			case SLAB:

				if (ray.d.y != 0) {
					t1 = (y - ray.intersection.y) / ray.d.y;
					t2 =  (y + .5f - ray.intersection.y) / ray.d.y;
					if (t1 >= 0) {
						u = (ray.intersection.x - x) + ray.d.x * t1;
						v = (ray.intersection.z - z) + ray.d.z * t1;

						if (u >= 0 && u <= 1 && v >= 0 && v <= 1) {
							int rgb = texture.getTopColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = - Math.signum(ray.d.y);
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t1;
							}
						}
					}
					if (t2 >= 0 && t2 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t2;
						v = (ray.intersection.z - z) + ray.d.z * t2;

						if (u >= 0 && u <= 1 && v >= 0 && v <= 1) {
							int rgb = texture.getTopColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = - Math.signum(ray.d.y);
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t2;
							}
						}
					}
				}

				if (ray.d.x != 0) {
					t1 =  (x - ray.intersection.x) / ray.d.x;
					t2 =  (x + 1 - ray.intersection.x) / ray.d.x;
					if (t1 >= 0 && t1 < tNear) {
						u = (ray.intersection.z - z) + ray.d.z * t1;
						v = (ray.intersection.y - y) + ray.d.y * t1;

						if (u >= 0 && u <= 1 && v >= 0 && v <= .5f) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = -Math.signum(ray.d.x);
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t1;
							}
						}
					}
					if (t2 >= 0 && t2 < tNear) {
						u = (ray.intersection.z - z) + ray.d.z * t2;
						v = (ray.intersection.y - y) + ray.d.y * t2;

						if (u >= 0 && u <= 1 && v >= 0 && v <= .5f) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = -Math.signum(ray.d.x);
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t2;
							}
						}
					}
				}

				if (ray.d.z != 0) {
					t1 =  (z - ray.intersection.z) / ray.d.z;
					t2 =  (z + 1 - ray.intersection.z) / ray.d.z;
					if (t1 >= 0 && t1 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t1;
						v = (ray.intersection.y - y) + ray.d.y * t1;

						if (u >= 0 && u <= 1 && v >= 0 && v <= .5f) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = -Math.signum(ray.d.z);
								miss = false;
								tNear = t1;
							}
						}
					}
					if (t2 >= 0 && t2 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t2;
						v = (ray.intersection.y - y) + ray.d.y * t2;

						if (u >= 0 && u <= 1 && v >= 0 && v <= .5f) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = -Math.signum(ray.d.z);
								miss = false;
								tNear = t2;
							}
						}
					}
				}

				break;

			case FENCE:
				texture = Block.WOODENPLANKS;

				if (ray.d.y != 0) {
					t1 = (y - ray.intersection.y) / ray.d.y;
					t2 =  (y + 1 - ray.intersection.y) / ray.d.y;
					if (t1 >= 0) {
						u = (ray.intersection.x - x) + ray.d.x * t1;
						v = (ray.intersection.z - z) + ray.d.z * t1;

						if (u >= .4f && u <= .6f && v >= .4f && v <= .6f) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = - Math.signum(ray.d.y);
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t1;
							}
						}
					}
					if (t2 >= 0 && t2 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t2;
						v = (ray.intersection.z - z) + ray.d.z * t2;

						if (u >= .4f && u <= .6f && v >= .4f && v <= .6f) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = - Math.signum(ray.d.y);
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t2;
							}
						}
					}
				}

				if (ray.d.x != 0) {
					t1 =  (x + .4f - ray.intersection.x) / ray.d.x;
					t2 =  (x + .6f - ray.intersection.x) / ray.d.x;
					if (t1 >= 0 && t1 < tNear) {
						u = (ray.intersection.z - z) + ray.d.z * t1;
						v = (ray.intersection.y - y) + ray.d.y * t1;

						if (u >= .4f && u <= .6f && v > 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = -Math.signum(ray.d.x);
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t1;
							}
						}
					}
					if (t2 >= 0 && t2 < tNear) {
						u = (ray.intersection.z - z) + ray.d.z * t2;
						v = (ray.intersection.y - y) + ray.d.y * t2;

						if (u >= .4f && u <= .6f && v > 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = -Math.signum(ray.d.x);
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t2;
							}
						}
					}
				}

				if (ray.d.z != 0) {
					t1 =  (z + .4f - ray.intersection.z) / ray.d.z;
					t2 =  (z + .6f - ray.intersection.z) / ray.d.z;
					if (t1 >= 0 && t1 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t1;
						v = (ray.intersection.y - y) + ray.d.y * t1;

						if (u >= .4f && u <= .6f && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = -Math.signum(ray.d.z);
								miss = false;
								tNear = t1;
							}
						}
					}
					if (t2 >= 0 && t2 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t2;
						v = (ray.intersection.y - y) + ray.d.y * t2;

						if (u >= .4f && u <= .6f && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = -Math.signum(ray.d.z);
								miss = false;
								tNear = t2;
							}
						}
					}
				}

				break;

			case WOODENSTAIRS:
			case STONESTAIRS:

				if (texture == Block.WOODENSTAIRS)
					texture = Block.WOODENPLANKS;
				else
					texture = Block.STONE;

				if (ray.d.z != 0) {
					t1 = (z - ray.intersection.z) / ray.d.z;
					t2 =  (z + 1 - ray.intersection.z) / ray.d.z;
					if (t1 >= 0) {
						u = (ray.intersection.x - x) + ray.d.x * t1;
						v = (ray.intersection.y - y) + ray.d.y * t1;

						if (u >= 0 && v >= 0.f &&
								((u <= .33f && v <= 1.f) || (u <= .66f && v <= .66f) || (u <= 1.f && v <= .33f))) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = - Math.signum(ray.d.z);
								miss = false;
								tNear = t1;
							}
								}
					}
					if (t2 >= 0 && t2 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t2;
						v = (ray.intersection.y - y) + ray.d.y * t2;

						if (u >= 0 && v >= 0.f &&
								((u <= .33f && v <= 1.f) || (u <= .66f && v <= .66f) || (u <= 1.f && v <= .33f))) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = - Math.signum(ray.d.z);
								miss = false;
								tNear = t2;
							}
								}
					}
				}

				if (ray.d.y != 0) {
					t1 = (y + 1 - ray.intersection.y) / ray.d.y;
					t2 = (y + .66f - ray.intersection.y) / ray.d.y;
					t3 = (y + .33f - ray.intersection.y) / ray.d.y;
					t4 = (y - ray.intersection.y) / ray.d.y;
					if (t1 >= 0 && t1 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t1;
						v = (ray.intersection.z - z) + ray.d.z * t1;

						if (u >= 0 && u <= .33f && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = - Math.signum(ray.d.y);
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t1;
							}
						}
					}
					if (t2 >= 0 && t2 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t2;
						v = (ray.intersection.z - z) + ray.d.z * t2;

						if (u >= .33f && u <= .66f && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = - Math.signum(ray.d.y);
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t2;
							}
						}
					}
					if (t3 >= 0 && t3 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t3;
						v = (ray.intersection.z - z) + ray.d.z * t3;

						if (u >= .66f && u <= 1 && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = - Math.signum(ray.d.y);
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t3;
							}
						}
					}
					if (t4 >= 0 && t4 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t4;
						v = (ray.intersection.z - z) + ray.d.z * t4;

						if (u >= 0 && u <= 1 && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = - Math.signum(ray.d.y);
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t4;
							}
						}
					}
				}

				if (ray.d.x != 0) {
					t1 = (x + 1 - ray.intersection.x) / ray.d.x;
					t2 = (x + .66f - ray.intersection.x) / ray.d.x;
					t3 = (x + .33f - ray.intersection.x) / ray.d.x;
					t4 = (x - ray.intersection.x) / ray.d.x;
					if (t1 >= 0 && t1 < tNear) {
						u = (ray.intersection.y - y) + ray.d.y * t1;
						v = (ray.intersection.z - z) + ray.d.z * t1;

						if (u >= 0 && u <= .33f && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = - Math.signum(ray.d.x);
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t1;
							}
						}
					}
					if (t2 >= 0 && t2 < tNear) {
						u = (ray.intersection.y - y) + ray.d.y * t2;
						v = (ray.intersection.z - z) + ray.d.z * t2;

						if (u >= .33f && u <= .66f && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = - Math.signum(ray.d.x);
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t2;
							}
						}
					}
					if (t3 >= 0 && t3 < tNear) {
						u = (ray.intersection.y - y) + ray.d.y * t3;
						v = (ray.intersection.z - z) + ray.d.z * t3;

						if (u >= .66f && u <= 1 && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = - Math.signum(ray.d.x);
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t3;
							}
						}
					}
					if (t4 >= 0 && t4 < tNear) {
						u = (ray.intersection.y - y) + ray.d.y * t4;
						v = (ray.intersection.z - z) + ray.d.z * t4;

						if (u >= 0 && u <= 1 && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = - Math.signum(ray.d.x);
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t4;
							}
						}
					}
				}

				break;

			case REDROSE:
			case YELLOWFLOWER:
			case TORCH:
			case TALLGRASS:
			case REDSTONETORCHOFF:
			case REDSTONETORCHON:
			case REDMUSHROOM:
			case BROWNMUSHROOM:
			case SAPLING:
			case DEADBUSH:
			case FIRE:
			case COBWEB:
			case SUGARCANE:

				if (ray.d.x != 0) {
					t1 =  (x + .5f - ray.intersection.x) / ray.d.x;
					if (t1 >= 0) {
						u = (ray.intersection.z - z) + ray.d.z * t1;
						v = (ray.intersection.y - y) + ray.d.y * t1;

						if (u >= 0 && u <= 1 && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = -Math.signum(ray.d.x);
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = 0;
								miss = false;
								tNear = t1;
							}
						}
					}
				}

				if (ray.d.z != 0) {
					t1 =  (z + .5f - ray.intersection.z) / ray.d.z;
					if (t1 >= 0 && t1 < tNear) {
						u = (ray.intersection.x - x) + ray.d.x * t1;
						v = (ray.intersection.y - y) + ray.d.y * t1;

						if (u >= 0 && u <= 1 && v >= 0 && v <= 1) {
							int rgb = texture.getFrontColor(u, 1-v);
							if ((rgb >>> 24) / 255.f > 0) {
								Color.getRGBAComponents(rgb, ray.color);
								ray.intersectionNormal.x = 0;
								ray.intersectionNormal.y = 0;
								ray.intersectionNormal.z = -Math.signum(ray.d.z);
								miss = false;
								tNear = t1;
							}
						}
					}
				}

				break;

			default:
				getIntersectionColor(ray);
				return ray.color[3] > EPSILON;
		}

		if (!miss) {
			ray.o.x = ray.intersection.x + ray.d.x * (tNear + RAY_OFFSET);
			ray.o.y = ray.intersection.y + ray.d.y * (tNear + RAY_OFFSET);
			ray.o.z = ray.intersection.z + ray.d.z * (tNear + RAY_OFFSET);
			ray.intersection.x = ray.intersection.x + ray.d.x * tNear;
			ray.intersection.y = ray.intersection.y + ray.d.y * tNear;
			ray.intersection.z = ray.intersection.z + ray.d.z * tNear;
		}

		return !miss;
	}

	private static final int SKYBOX = 1;
	private static BufferedImage top = ImageLoader.get("top"+SKYBOX+".jpg");
	private static BufferedImage left = ImageLoader.get("left"+SKYBOX+".jpg");
	private static BufferedImage right = ImageLoader.get("right"+SKYBOX+".jpg");
	private static BufferedImage front = ImageLoader.get("front"+SKYBOX+".jpg");
	private static BufferedImage back = ImageLoader.get("back"+SKYBOX+".jpg");
	private void getSkyColor(Ray ray) {
		int face = 0;
		float tNear = Float.POSITIVE_INFINITY;
		float t1, t2;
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

		float x = ray.d.x * tNear;
		float y = ray.d.y * tNear;
		float z = ray.d.z * tNear;

		float u = 0, v = 0;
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
				u = (z / 2 + .5f);
				break;
			case 2:
				texture = top;
				u = x / 2 + .5f;
				v = z / 2 + .5f;
				break;
			case 3:
				texture = front;
				u = (x / 2 + .5f);
				v = 1 - (y / 2 + .5f);
				break;
			case 4:
				texture = back;
				u = 1 - (x / 2 + .5f);
				v = 1 - (y / 2 + .5f);
				break;
		}
		int rgb = texture.getRGB((int) (u * (texture.getWidth() - 1)),
				(int) (v * (texture.getHeight() - 1)));
		Color.getRGBComponents(rgb, ray.color);
		//ray.attenuation = (ray.color[0] + ray.color[1] + ray.color[2]) * 7;
		ray.hit = true;
	}

	private static BufferedImage sky = ImageLoader.get("sky.jpg");
	private static BufferedImage skylight = ImageLoader.get("skylight.jpg");
	private void getSkyColor2(Ray ray) {
		float r = ray.d.z * ray.d.z + ray.d.x * ray.d.x;
		float theta = 0;
		if (r > EPSILON)
			theta = (float) Math.asin(ray.d.z / Math.sqrt(r));
		if (ray.d.x < 0)
			theta = (float) (Math.PI - theta);
		theta += Math.PI / 2;
		float phi = (float) Math.abs(Math.asin(ray.d.y));
		theta /= 2 * Math.PI;
		phi /= Math.PI / 2;
		phi = 1 - phi;
		int x = (int) (theta * (sky.getWidth() - 1));
		int y = (int) (phi * (sky.getHeight() - 1));
		int rgb = sky.getRGB(x, y);
		Color.getRGBComponents(rgb, ray.color);
		int light = skylight.getRGB(x, y);
		float light_f = ((0xFF & light) / 15.f);
		light_f *= light_f;
		//ray.attenuation = light_f;
		ray.hit = true;
	}

	private void getSkyColorPanoramic(Ray ray) {
		float r = ray.d.z * ray.d.z + ray.d.x * ray.d.x;
		float theta = 0;
		if (r > EPSILON)
			theta = (float) Math.asin(ray.d.z / Math.sqrt(r));
		if (ray.d.x < 0)
			theta = (float) (Math.PI - theta);
		theta += Math.PI / 2;
		float phi = (float) Math.abs(Math.asin(ray.d.y));
		theta /= 2 * Math.PI;
		phi /= Math.PI / 2;
		phi = 1 - phi;
		int x = (int) (theta * (sky.getWidth() - 1));
		int y = (int) (phi * (sky.getHeight() - 1));
		int rgb = sky.getRGB(x, y);
		Color.getRGBComponents(rgb, ray.color);
		ray.hit = true;
	}

	private void getSkyColor3(Ray ray) {
		float r = ray.d.z * ray.d.z + ray.d.x * ray.d.x;
		float theta = 0;
		if (r > EPSILON)
			theta = (float) Math.asin(ray.d.z / Math.sqrt(r));
		if (ray.d.x < 0)
			theta = (float) (Math.PI - theta);
		theta += Math.PI / 2;
		float phi = (float) Math.abs(Math.asin(ray.d.y));
		final float sun_angle = 0.1f;
		final float ang_t = (float) (Math.PI * 2 - 1.4);
		if (theta >= ang_t && theta <= (ang_t + sun_angle) && (phi >= 0.5f && phi <= (.5f + sun_angle))) { 
			ray.color[0] = ray.color[1] = ray.color[2] = sun_emittance;
		} else {
			ray.color[0] = ray.color[1] = 0.76f * 3;
			ray.color[2] = 3;
		}
		ray.hit = true;
	}

	private static Vector3f su = new Vector3f();
	private static Vector3f sv = new Vector3f();
	private static Vector3f sw = new Vector3f();

	static {
		//float phi = 3.76f;
		//float theta = 0.13f;
		float phi = 3.4f;
		float theta = 0.4f;
		sw.x = (float) Math.cos(phi);
		sw.z = (float) Math.sin(phi);
		float r = (float) Math.sqrt(sw.x*sw.x + sw.z*sw.z);
		r = (float) Math.abs(Math.cos(theta) / r);
		sw.x *= r;
		sw.z *= r;
		sw.y = (float) Math.sin(theta);

		if (Math.abs(sw.x) > 0)
			su.set(0, 1, 0);
		else
			su.set(1, 0, 0);
		sv.cross(sw, su);
	}

	private static final float sun_radius = 0.009f;
	private static final float sun_emittance = 12000;
	private static final float sun_angle_cos = (float) Math.cos(sun_radius);

	private void getSkyColor4(Ray ray) {
		float dot = ray.d.x * sw.x + ray.d.y * sw.y + ray.d.z * sw.z;
		if (dot >= sun_angle_cos) {
			ray.color[0] = ray.color[1] = ray.color[2] = sun_emittance;
			ray.hit = true;
		} else {
			getSkyColorPanoramic(ray);
		}
	}

	private void getDiffuseReflectedRay(Ray ray, Ray reflected, Random random) {
		reflected.set(ray);

		Vector3f rd = reflected.d;
		while (true) {
			float x = 2 * random.nextFloat() - 1;
			float y = 2 * random.nextFloat() - 1;
			float s = x*x + y*y;
			if (s < 1 - EPSILON) {
				rd.x = (float) (2 * x * Math.sqrt(1 - s));
				rd.y = (float) (2 * y * Math.sqrt(1 - s));
				rd.z = 1 - 2 * s;
				if (rd.dot(ray.intersectionNormal) < 0) {
					rd.x = -rd.x;
					rd.y = -rd.y;
					rd.z = -rd.z;
				}
				break;
			}
		}

		reflected.o.scaleAdd(RAY_OFFSET, rd, ray.intersection);
		reflected.intersection.set(reflected.o);
		reflected.prevMaterial = ray.prevMaterial;
		reflected.currentMaterial = ray.prevMaterial;
	}

	private void getReflectedRay(Ray ray, Ray reflected) {
		reflected.set(ray);
		reflected.d.scaleAdd(
				- 2 * ray.d.dot(ray.intersectionNormal),
				ray.intersectionNormal, ray.d);
		reflected.o.scaleAdd(RAY_OFFSET, reflected.d, ray.intersection);
		reflected.intersection.set(reflected.o);
		reflected.prevMaterial = ray.prevMaterial;
		reflected.currentMaterial = ray.prevMaterial;
	}
	
	private final boolean kill(Ray ray, Random random) {
		return ray.rayDepth >= 5 && random.nextFloat() < .5f;
	}

}

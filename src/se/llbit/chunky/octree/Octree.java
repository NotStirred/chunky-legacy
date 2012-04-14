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
	 * Create a new Octree. The maximum voxel dimensions of the Octree are 2^levels.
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
        	Vector3f o = ray.o;
        	Vector3f d = ray.d;
        	
            int x = (int) Math.floor(o.x);
            int y = (int) Math.floor(o.y);
            int z = (int) Math.floor(o.z);
            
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
            	ray.currentMaterial = node.type;
            	
            } else if (node.type != ray.currentMaterial) {
            	ray.currentMaterial = node.type;
                return true;
            }
            
            int nx = x >>> level;
            int ny = y >>> level;
            int nz = z >>> level;
            
            float tNear = Float.POSITIVE_INFINITY;
            float t1, t2;
            if (d.x != 0) {
                t1 = ((nx<<level) - o.x) / d.x;
                t2 = (((nx+1)<<level) - o.x) / d.x;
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
                t1 = ((ny<<level) - o.y) / d.y;
                t2 = (((ny+1)<<level) - o.y) / d.y;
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
                t1 = ((nz<<level) - o.z) / d.z;
                t2 = (((nz+1)<<level) - o.z) / d.z;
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
            
            ray.intersection.x = o.x + d.x * tNear;
            ray.intersection.y = o.y + d.y * tNear;
            ray.intersection.z = o.z + d.z * tNear;
            
            // add small offset past the intersection to avoid
            // recursion to the same octree node!
            tNear += RAY_OFFSET;
            o.x = o.x + d.x * tNear;
            o.y = o.y + d.y * tNear;
            o.z = o.z + d.z * tNear;
        }
    }
    
    /**
     * @param d
     * @param o
     * @return color
     */
    public void quickTrace(Vector3f d, Vector3f o, float[] color, RayPool queue) {
    	
        Ray ray = queue.get();
    	ray.d = d;
    	ray.o = o;
    	
    	intersect(ray);
    	
    	if (ray.currentMaterial != 0) {
    	    //getBorderColor(ray, color);
    	    Block block = Block.values[ray.currentMaterial];
    	    Color.getRGBAComponents(block.getAvgRGB(), color);
    	} else {
    	
    	    color[0] = color[1] = color[2] = .5f;
    	}
    	
    	queue.dispose(ray);
    }
    
    /**
     * Whitted ray tracing.
     * @param d ray direction
     * @param o origin (previous hit location)
     * @param light light position
     * @param lightIntensity 
     * @param ambientIntensity 
     * @param random 
     */
    public void trace2(Vector3f d, Vector3f o,
            Vector3f light, float lightIntensity, float ambientIntensity,
            float[] color, float[] buf1, float[] buf2, RayPool pool,
            VectorPool vectorPool, Random random) {
    	
    	Ray ray = pool.get();
    	ray.d = d;
    	ray.o = o;
    	
    	rayTrace(ray, light, lightIntensity, ambientIntensity, buf1, buf2, pool,
    	        vectorPool, random);
    	
    	color[0] = ray.color[0];
        color[1] = ray.color[1];
        color[2] = ray.color[2];
        pool.dispose(ray);
    }
    
    public void trace3(Vector3f d, Vector3f o,
            Vector3f light, float lightIntensity, float ambientIntensity,
            float[] color, float[] buf1, float[] buf2, RayPool pool,
            VectorPool vectorPool, Random random) {
        
        Ray ray = pool.get();
        ray.d = d;
        ray.o = o;
        ray.rayDepth = 7;
        ray.color[0] = ray.color[1] = ray.color[2] = 0;
        
        pathTrace(ray, pool, vectorPool, random);
        
        color[0] = ray.color[0];
        color[1] = ray.color[1];
        color[2] = ray.color[2];
        pool.dispose(ray);
    }
    
    /**
     * @param ray
     * @param light
     * @param lightIntensity
     * @param ambientIntensity
     * @param random 
     */
    public void rayTrace(Ray ray, Vector3f light,
            float lightIntensity, float ambientIntensity,
            float[] color, float[] shadowColor, RayPool pool,
            VectorPool vectorPool, Random random) {
    	int m1 = Block.AIR.id;
    	
    	float tNear;
        float t1, t2;
    	Ray transmittedRay;
    	
    	while (intersect(ray)) {
    		
    	    switch (Block.values[ray.currentMaterial]) {
    	    case AIR:
    	        break;
    	    case LILYPAD:
    	        
                int x = (int) Math.floor(ray.o.x);
                int y = (int) Math.floor(ray.o.y);
                int z = (int) Math.floor(ray.o.z);
                
                tNear = Float.POSITIVE_INFINITY;
                Vector3f d = ray.d;
                if (d.x != 0) {
                    t1 = (x - ray.o.x) / d.x;
                    t2 = ((x+1) - ray.o.x) / d.x;
                    if (t1 > EPSILON && t1 < tNear) {
                        tNear = t1;
                        ray.intersectionNormal.x = -1;
                        ray.intersectionNormal.y = 0;
                        ray.intersectionNormal.z = 0;
                    }
                    if (t2 > EPSILON && t2 < tNear) {
                        tNear = t2;
                        ray.intersectionNormal.x = 1;
                        ray.intersectionNormal.y = 0;
                        ray.intersectionNormal.z = 0;
                    }
                }
                if (d.z != 0) {
                    t1 = (z - ray.o.z) / d.z;
                    t2 = ((z+1) - ray.o.z) / d.z;
                    if (t1 > EPSILON && t1 < tNear) {
                        tNear = t1;
                        ray.intersectionNormal.x = 0;
                        ray.intersectionNormal.y = 0;
                        ray.intersectionNormal.z = -1;
                    }
                    if (t2 > EPSILON && t2 < tNear) {
                        tNear = t2;
                        ray.intersectionNormal.x = 0;
                        ray.intersectionNormal.y = 0;
                        ray.intersectionNormal.z = 1;
                    }
                }
                boolean hit = false;
                if (d.y != 0) {
                    t1 = (y - ray.o.y) / d.y;
                    if (t1 > EPSILON && t1 < tNear) {
                        hit = true;
                        tNear = t1;
                        ray.intersectionNormal.x = 0;
                        ray.intersectionNormal.y = -1;
                        ray.intersectionNormal.z = 0;
                    }
                }
                
                transmittedRay = pool.get(ray);
                transmittedRay.o.set(ray.o);
                transmittedRay.d.set(ray.d);
                
                ray.intersection.x = ray.o.x + d.x * tNear;
                ray.intersection.y = ray.o.y + d.y * tNear;
                ray.intersection.z = ray.o.z + d.z * tNear;
                
                // add small offset past the intersection to avoid
                // recursion to the same octree node!
                tNear += RAY_OFFSET;
                ray.o.x = ray.o.x + d.x * tNear;
                ray.o.y = ray.o.y + d.y * tNear;
                ray.o.z = ray.o.z + d.z * tNear;
                    
                if (hit) {
                    getIntersectionColor(ray, color);
                    
                    transmittedRay.attenuation = ray.attenuation * (1 - color[3]);
                    ray.attenuation *= color[3];
                    
                    if (ray.attenuation > EPSILON) {
                        Vector3f lightDir = vectorPool.get(light);
                        lightDir.sub(ray.intersection);
                        lightDir.normalize();
                        
                        Ray shadowRay = pool.get(ray);
                        shadowRay.o.set(lightDir);
                        shadowRay.o.scaleAdd(0.01f, ray.intersection);
                        shadowRay.d.set(lightDir);
                        shadowRay.currentMaterial = m1;
                        
                        float intensity = 0.f;
                        while (intersect(shadowRay)) {
                            getIntersectionColor(shadowRay, shadowColor);
                            shadowRay.attenuation *= (1 - shadowColor[3]);
                        }
                        if (shadowRay.attenuation > EPSILON) {
                            lightDir.scale(-1);
                            intensity = shadowRay.attenuation * lightIntensity * ray.intersectionNormal.dot(lightDir);
                            intensity = Math.max(0.f, intensity);
                        }
                        vectorPool.dispose(lightDir);
                        pool.dispose(shadowRay);
                        intensity += ambientIntensity;
                        ray.attenuation *= intensity;
                        
                        ray.color[0] = color[0] * ray.attenuation;
                        ray.color[1] = color[1] * ray.attenuation;
                        ray.color[2] = color[2] * ray.attenuation;
                    }
                    
                    if (transmittedRay.attenuation > EPSILON && transmittedRay.rayDepth > 0) {
                        
                        // water refraction
                        if (BlockType.water.contains(m1) || BlockType.water.contains(ray.currentMaterial)) {
                            float n1 = Block.values[m1].refractionIndex;
                            float n2 = Block.values[ray.currentMaterial].refractionIndex;
                            float n1n2 = n1 / n2;
                            Vector3f minusd = vectorPool.get(-ray.d.x, -ray.d.y, -ray.d.z);
                            t1 = ray.intersectionNormal.dot(minusd);
                            vectorPool.dispose(minusd);
                            t2 = (float) Math.sqrt(1 - n1n2*n1n2 * (1 - t1*t1));
                            if (t1 > 0) {
                                transmittedRay.d.x = n1n2*ray.d.x + (n1n2*t1 - t2)*ray.intersectionNormal.x;
                                transmittedRay.d.y = n1n2*ray.d.y + (n1n2*t1 - t2)*ray.intersectionNormal.y;
                                transmittedRay.d.z = n1n2*ray.d.z + (n1n2*t1 - t2)*ray.intersectionNormal.z;
                            } else {
                                transmittedRay.d.x = n1n2*ray.d.x - (n1n2*t1 - t2)*ray.intersectionNormal.x;
                                transmittedRay.d.y = n1n2*ray.d.y - (n1n2*t1 - t2)*ray.intersectionNormal.y;
                                transmittedRay.d.z = n1n2*ray.d.z - (n1n2*t1 - t2)*ray.intersectionNormal.z;
                            }
                            transmittedRay.o.x = ray.intersection.x + transmittedRay.d.x * RAY_OFFSET;
                            transmittedRay.o.y = ray.intersection.y + transmittedRay.d.y * RAY_OFFSET;
                            transmittedRay.o.z = ray.intersection.z + transmittedRay.d.z * RAY_OFFSET;
                        }
                        
                        transmittedRay.color[0] = 0;
                        transmittedRay.color[1] = 0;
                        transmittedRay.color[2] = 0;
                        rayTrace(transmittedRay, light, lightIntensity, ambientIntensity, color, shadowColor, pool, vectorPool, random);
                        if (ray.currentMaterial != 0) {
                            ray.color[0] += transmittedRay.color[0];
                            ray.color[1] += transmittedRay.color[1];
                            ray.color[2] += transmittedRay.color[2];
                        }
                    }
                    pool.dispose(transmittedRay);
                    return;
                }
                
    	        break;
    	        
    	    default:
    			getIntersectionColor(ray, color);

    			transmittedRay = pool.get(ray);
    			transmittedRay.o.set(ray.o);
    			transmittedRay.d.set(ray.d);
    			
    			Ray reflectedRay = null;
    			
    			if (ray.currentMaterial == Block.WATER.id) {
    				final float reflectance = 0.4f;
	    			reflectedRay = pool.get(ray);
	    			getReflectedRay(ray, reflectedRay, m1);
	    			reflectedRay.attenuation = ray.attenuation * reflectance;
	    			ray.attenuation *= (1 - reflectance);
    			}
    			
    			transmittedRay.attenuation = ray.attenuation * (1 - color[3]);
    			ray.attenuation *= color[3];
    			
    			if (ray.attenuation > EPSILON) {
    			    Ray shadowRay = pool.get(ray);
    			    shadowRay.d.set(light);
    			    shadowRay.d.sub(ray.intersection);
    			    shadowRay.d.normalize();
    				shadowRay.o.set(shadowRay.d);
    				shadowRay.o.scaleAdd(0.01f, ray.intersection);
    				
    				shadowRay.currentMaterial = m1;
    				
    				float intensity = 0.f;
    				while (intersect(shadowRay)) {
    					getIntersectionColor(shadowRay, shadowColor);
    					shadowRay.attenuation *= (1 - shadowColor[3]);
    				}
    				if (shadowRay.attenuation > EPSILON) {
    					intensity = shadowRay.attenuation * lightIntensity *
    					        (- ray.intersectionNormal.dot(shadowRay.d));
    					intensity = Math.max(0.f, intensity);
    				}
    				pool.dispose(shadowRay);
    				intensity += ambientIntensity;
    				ray.attenuation *= intensity;
    				
    				ray.color[0] = color[0] * ray.attenuation;
                    ray.color[1] = color[1] * ray.attenuation;
                    ray.color[2] = color[2] * ray.attenuation;
                    
    				if (ray.currentMaterial == Block.WATER.id && reflectedRay.rayDepth > 0) {
    				    reflectedRay.color[0] = 0;
                        reflectedRay.color[1] = 0;
                        reflectedRay.color[2] = 0;
    					rayTrace(reflectedRay, light, lightIntensity, ambientIntensity, color, shadowColor, pool, vectorPool, random);
    					ray.color[0] += reflectedRay.color[0];
                        ray.color[1] += reflectedRay.color[1];
                        ray.color[2] += reflectedRay.color[2];
                        pool.dispose(reflectedRay);
    				}
    			}
    			
    			if (transmittedRay.attenuation > EPSILON && transmittedRay.rayDepth > 0) {
    				
    				// water refraction
    			    float n1 = Block.values[m1].refractionIndex;
    			    float n2 = Block.values[ray.currentMaterial].refractionIndex;
    	            if (n1 != n2) {
    	                float n1n2 = n1 / n2;
    	                Vector3f minusd = vectorPool.get(-ray.d.x, -ray.d.y, -ray.d.z);
    	                t1 = ray.intersectionNormal.dot(minusd);
    	                vectorPool.dispose(minusd);
    	                t2 = (float) Math.sqrt(1 - n1n2*n1n2 * (1 - t1*t1));
    	                if (t1 > 0) {
	    	                transmittedRay.d.x = n1n2*ray.d.x + (n1n2*t1 - t2)*ray.intersectionNormal.x;
	    	                transmittedRay.d.y = n1n2*ray.d.y + (n1n2*t1 - t2)*ray.intersectionNormal.y;
	    	                transmittedRay.d.z = n1n2*ray.d.z + (n1n2*t1 - t2)*ray.intersectionNormal.z;
    	                } else {
    	                	transmittedRay.d.x = n1n2*ray.d.x - (n1n2*t1 - t2)*ray.intersectionNormal.x;
	    	                transmittedRay.d.y = n1n2*ray.d.y - (n1n2*t1 - t2)*ray.intersectionNormal.y;
	    	                transmittedRay.d.z = n1n2*ray.d.z - (n1n2*t1 - t2)*ray.intersectionNormal.z;
    	                }
    	                transmittedRay.o.x = ray.intersection.x + transmittedRay.d.x * RAY_OFFSET;
    	                transmittedRay.o.y = ray.intersection.y + transmittedRay.d.y * RAY_OFFSET;
    	                transmittedRay.o.z = ray.intersection.z + transmittedRay.d.z * RAY_OFFSET;
    	            }
    				
    	            transmittedRay.color[0] = 0;
                    transmittedRay.color[1] = 0;
                    transmittedRay.color[2] = 0;
    	    		rayTrace(transmittedRay, light, lightIntensity, ambientIntensity, color, shadowColor, pool, vectorPool, random);
    	    		ray.color[0] += transmittedRay.color[0];
                    ray.color[1] += transmittedRay.color[1];
                    ray.color[2] += transmittedRay.color[2];
    	    	}
    			pool.dispose(transmittedRay);
    			return;
        	}
    		
    		m1 = ray.currentMaterial;
    		
    	}

    	// sky color
    	ray.color[0] = ray.color[1] = ray.color[2] = ray.attenuation * .5f;
    }
    
    private void getBorderColor(Ray ray, float[] color) {
        int x = (int) Math.floor(ray.intersection.x);
        int y = (int) Math.floor(ray.intersection.y);
        int z = (int) Math.floor(ray.intersection.z);
        
        float u, v;
        if (ray.intersectionNormal.y != 0) {
            u = ray.intersection.x - x;
            v = ray.intersection.z - z;
        } else if (ray.intersectionNormal.x != 0) {
            v = 1 - (ray.intersection.y - y);
            u = (ray.intersection.z - z);
        } else {
            u = ray.intersection.x - x;
            v = 1 - (ray.intersection.y - y);
        }
        float m = Math.max(Math.abs(.5f - u), Math.abs(.5f - v));
        color[0] = color[1] = color[2] = m;
    }

	private float[] getIntersectionColor(Ray ray, float[] color) {
		int x = (int) Math.floor(ray.intersection.x);
        int y = (int) Math.floor(ray.intersection.y);
        int z = (int) Math.floor(ray.intersection.z);
        
		float u, v;
		if (ray.intersectionNormal.y != 0) {
			u = ray.intersection.x - x;
			v = ray.intersection.z - z;
		} else if (ray.intersectionNormal.x != 0) {
			v = 1 - (ray.intersection.y - y);
			u = (ray.intersection.z - z);
		} else {
			u = ray.intersection.x - x;
			v = 1 - (ray.intersection.y - y);
		}
		Block block = Block.values[ray.currentMaterial];
		int rgb = block.getColor(u, v);
		Color.getRGBAComponents(rgb, color);
		return color;
	}
	
	public void pathTrace(Ray ray, RayPool pool,
            VectorPool vectorPool, Random random) {
        while (true) {
        	
        	int m1 = ray.currentMaterial == -1 ? Block.AIR.id : ray.currentMaterial;
            
            if (ray.rayDepth == 0)
                return;
            
            if (!intersect(ray))
                break;
            
            if (ray.currentMaterial == 0)
            	continue;
            
            float[] objectColor = new float[4];
            getIntersectionColor(ray, objectColor);
            
            Ray reflected = pool.get();
            
            float pSpecular = 0.3f;
            
            if (BlockType.shiny.contains(ray.currentMaterial) &&
                    random.nextFloat() < pSpecular) {
            
                getReflectedRay(ray, reflected, m1);
                
                //float cos_omega = rd.dot(ray.intersectionNormal);
                //float weight = reflectance * cos_omega * cos_omega;
                float cos_omega = reflected.d.dot(ray.intersectionNormal);
                float weight = pSpecular * cos_omega * cos_omega;
    
                if (reflected.rayDepth > 0 && weight > EPSILON) {
                    pathTrace(reflected, pool, vectorPool, random);
                    weight *= reflected.attenuation;
                    ray.color[0] = weight * reflected.color[0];
                    ray.color[1] = weight * reflected.color[1];
                    ray.color[2] = weight * reflected.color[2];
                }
                
            } else {
                
                if (objectColor[3] <= EPSILON)
                    continue;
                
                float pDiffuse = objectColor[3];
                
                if (ray.currentMaterial == Block.WATER.id)
                    pDiffuse = 0.3f;
                
                if (random.nextFloat() <= pDiffuse+EPSILON) {
                	
                	getDiffuseReflectedRay(ray, reflected, random, m1);
    	        	
                	if (BlockType.emitter.contains(ray.currentMaterial)) {
                		float weight = pDiffuse;
                		ray.color[0] = weight * objectColor[0];
    		            ray.color[1] = weight * objectColor[1];
    		            ray.color[2] = weight * objectColor[2];
    		            ray.attenuation = 90.f;
    	            } else {
                	
    	            	float cos_omega = reflected.d.dot(ray.intersectionNormal);
    		            float weight = pDiffuse * cos_omega * cos_omega;
    		            
    		            if (reflected.rayDepth > 0 && weight > EPSILON) {
    		            	pathTrace(reflected, pool, vectorPool, random);
    		            	weight *= reflected.attenuation;
    			            ray.color[0] = weight * objectColor[0] * reflected.color[0];
    			            ray.color[1] = weight * objectColor[1] * reflected.color[1];
    			            ray.color[2] = weight * objectColor[2] * reflected.color[2];
    		            }
    	            }
    	                
                } else {
            	
	            	Ray transmitted = pool.get(ray);
	            	
	            	float weight = (1 - pDiffuse);
	                if (transmitted.rayDepth > 0 && weight > EPSILON) {
	                    
	                    // water refraction
	                    float n1 = Block.values[m1].refractionIndex;
	                    float n2 = Block.values[ray.currentMaterial].refractionIndex;
	                    if (n1 != n2) {
	                        float n1n2 = n1 / n2;
	                        float t1 = - ray.intersectionNormal.dot(ray.d);
	                        float radicand = 1 - n1n2*n1n2 * (1 - t1*t1);
	                        if (radicand < EPSILON) {
	                            // total internal reflection
	                            getReflectedRay(ray, transmitted, m1);
	                            ray.color[0] = transmitted.color[0];
	                            ray.color[1] = transmitted.color[1];
	                            ray.color[2] = transmitted.color[2];
	                            pool.dispose(transmitted);
	                            pool.dispose(reflected);
	                            return;
	                        } else {
    	                        float t2 = (float) Math.sqrt(radicand);
    	                        if (t1 > 0) {
    	                            transmitted.d.x = n1n2*ray.d.x + (n1n2*t1 - t2)*ray.intersectionNormal.x;
    	                            transmitted.d.y = n1n2*ray.d.y + (n1n2*t1 - t2)*ray.intersectionNormal.y;
    	                            transmitted.d.z = n1n2*ray.d.z + (n1n2*t1 - t2)*ray.intersectionNormal.z;
    	                        } else {
    	                            transmitted.d.x = n1n2*ray.d.x - (n1n2*t1 - t2)*ray.intersectionNormal.x;
    	                            transmitted.d.y = n1n2*ray.d.y - (n1n2*t1 - t2)*ray.intersectionNormal.y;
    	                            transmitted.d.z = n1n2*ray.d.z - (n1n2*t1 - t2)*ray.intersectionNormal.z;
    	                        }
    	                        transmitted.o.x = ray.intersection.x + transmitted.d.x * RAY_OFFSET;
    	                        transmitted.o.y = ray.intersection.y + transmitted.d.y * RAY_OFFSET;
    	                        transmitted.o.z = ray.intersection.z + transmitted.d.z * RAY_OFFSET;
	                        }
	                    }
	                    
	                    pathTrace(transmitted, pool, vectorPool, random);
	                    ray.color[0] = weight * objectColor[0] * transmitted.color[0];
	                    ray.color[1] = weight * objectColor[1] * transmitted.color[1];
	                    ray.color[2] = weight * objectColor[2] * transmitted.color[2];
	                    ray.attenuation *= transmitted.attenuation;
	                }
	                pool.dispose(transmitted);
            	}
            }
            
            pool.dispose(reflected);
            return;
            
        }

        // sky color
        getSkyColor2(ray);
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
        ray.attenuation = (ray.color[0] + ray.color[1] + ray.color[2]) * 7;
    }
	
    private static BufferedImage sky = ImageLoader.get("sky.jpg");
	private void getSkyColor2(Ray ray) {
	    float r = ray.d.z * ray.d.z + ray.d.x * ray.d.x;
        float theta = 0;
        if (r > EPSILON)
            theta = (float) Math.asin(ray.d.x / Math.sqrt(r));
        if (ray.d.z < 0)
            theta = (float) (Math.PI - theta);
        theta += Math.PI / 2;
        float phi = (float) Math.abs(Math.asin(ray.d.y));
        theta /= 2 * Math.PI;
        phi /= Math.PI / 2;
        phi = 1 - phi;
        int rgb = sky.getRGB((int) (theta * (sky.getWidth() - 1)),
                (int) (phi * (sky.getHeight() - 1)));
        Color.getRGBComponents(rgb, ray.color);
        ray.attenuation = (ray.color[0] + ray.color[1] + ray.color[2]) * 5;
    }

    private void getDiffuseReflectedRay(Ray ray, Ray reflected, Random random, int m1) {
		reflected.set(ray);
		
		if (reflected.rayDepth > 0) {
            
			Vector3f rd = reflected.d;
            while (true) {
            	float x = 2 * random.nextFloat() - 1;
            	float y = 2 * random.nextFloat() - 1;
            	float s = x*x + y*y;
            	if (s < 1 - EPSILON) {
            		rd.x = (float) (2 * x * Math.sqrt(1 - s));
            		rd.y = (float) (2 * y * Math.sqrt(1 - s));
            		rd.z = 1 - 2 * s;
            		if (rd.dot(ray.intersectionNormal) > EPSILON)
            			break;
            	}
            }
            
            reflected.o.scaleAdd(RAY_OFFSET, rd, ray.intersection);
            reflected.currentMaterial = m1;
        }
	}
	
	private void getReflectedRay(Ray ray, Ray reflected, int m1) {
		if (reflected.rayDepth > 0) {
			reflected.set(ray);
			reflected.d.scaleAdd(
			        - 2 * ray.d.dot(ray.intersectionNormal),
			        ray.intersectionNormal, ray.d);
			reflected.o.scaleAdd(RAY_OFFSET, reflected.d, ray.intersection);
			reflected.currentMaterial = m1;
		}
	}

}

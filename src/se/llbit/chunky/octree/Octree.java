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

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import javax.vecmath.Matrix3f;
import javax.vecmath.Vector3f;

import se.llbit.chunky.world.Block;

/**
 * Not thread safe.
 * 
 * @author Jesper &Ouml;qvist (jesper@llbit.se)
 *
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
	
	public int levels;
	private OctNode root;
	private OctNode cache;
	private int cx = 0;
	private int cy = 0;
	private int cz = 0;
	private int cacheLevel;
	
	public Octree(int levels) {
		this.levels = levels;
		root = new OctNode(0);
		flushCache();
	}
	
	/**
	 * Set the voxel at the given coordinates to a specific type.
	 * 
	 * @param newType
	 * @param x
	 * @param y
	 * @param z
	 * @return
	 */
	public void set(int type, int x, int y, int z) {
		List<OctNode> parents = new ArrayList<OctNode>();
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
			OctNode parent = parents.get(i);
			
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
	
	public int get(int x, int y, int z) {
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
	
	private void flushCache() {
		cache = root;
		cacheLevel = levels-1;
		cx = 0;
		cy = 0;
		cz = 0;
	}

	private static final float epsilon = 0.000005f;
	
	/**
	 * 
	 * @param d direction of the ray
	 * @param o origin of the ray
	 * @return
	 */
    public float[] trace(Vector3f d, Vector3f o, Vector3f n,
    		Matrix3f worldTransform, Vector3f light, float[] mix,
    		int prev, float dist) {
        // TODO Unit test this!
        int x = (int) Math.floor(o.x);
        int y = (int) Math.floor(o.y);
        int z = (int) Math.floor(o.z);
        
        if (Math.abs(x) >= (1<<levels-1)
                || Math.abs(y) >= (1<<levels-1)
                || Math.abs(z) >= (1<<levels-1) ) {

        	// outside of octree!
        	if (prev != 0) {
        		float[] color = new float[4];
            	float[] out = new float[4];
            	
            	Block.values()[prev].getAvgColor().getComponents(color);
	        	color[3] = Math.min(1.f, color[3] * dist);
	        	
	    		out[3] = mix[3] + color[3] * (1-mix[3]);
	    		out[0] = ( mix[0] * mix[3] + color[0] * color[3] * (1-mix[3]) ) / out[3];
	    		out[1] = ( mix[1] * mix[3] + color[1] * color[3] * (1-mix[3]) ) / out[3];
	    		out[2] = ( mix[2] * mix[3] + color[2] * color[3] * (1-mix[3]) ) / out[3];
        	}
        	return mix;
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
        
        Block block = Block.values()[node.type];
        
        if (prev != node.type) {
        	
        	float[] color = new float[4];
        	float[] out = new float[4];
        	
        	if (prev != 0) {
	        	Block.values()[prev].getAvgColor().getComponents(color);
	        	color[3] = Math.min(1.f, color[3] * dist);
	        	
	    		out[3] = mix[3] + color[3] * (1-mix[3]);
	    		out[0] = ( mix[0] * mix[3] + color[0] * color[3] * (1-mix[3]) ) / out[3];
	    		out[1] = ( mix[1] * mix[3] + color[1] * color[3] * (1-mix[3]) ) / out[3];
	    		out[2] = ( mix[2] * mix[3] + color[2] * color[3] * (1-mix[3]) ) / out[3];
	    		
	    		if (out[3] >= 1 - epsilon)
	    			return out;
	    		
	    		System.arraycopy(out, 0, mix, 0, 4);
        	}
        	
        	if (block.isSolid()) {
	        	block.getAvgColor().getComponents(color);
	        	color[3] = Math.min(1.f, color[3] * dist);
	        	
	    		out[3] = mix[3] + color[3] * (1-mix[3]);
	    		out[0] = ( mix[0] * mix[3] + color[0] * color[3] * (1-mix[3]) ) / out[3];
	    		out[1] = ( mix[1] * mix[3] + color[1] * color[3] * (1-mix[3]) ) / out[3];
	    		out[2] = ( mix[2] * mix[3] + color[2] * color[3] * (1-mix[3]) ) / out[3];
	    		
	    		return out;
        	} else {
        		dist = 0;
        	}
        }
        
        int nx = x >>> level;
        int ny = y >>> level;
        int nz = z >>> level;
        
        float tNear = Float.POSITIVE_INFINITY;
        float t1, t2;
        if (d.x != 0) {
            t1 = ((nx<<level) - o.x) / d.x;
            t2 = (((nx+1)<<level) - o.x) / d.x;
            if (t1 > epsilon && t1 < tNear) {
                tNear = t1;
                n.x = -1;
                n.y = 0;
                n.z = 0;
            }
            if (t2 > epsilon && t2 < tNear) {
                tNear = t2;
                n.x = 1;
                n.y = 0;
                n.z = 0;
            }
        }
        if (d.y != 0) {
            t1 = ((ny<<level) - o.y) / d.y;
            t2 = (((ny+1)<<level) - o.y) / d.y;
            if (t1 > epsilon && t1 < tNear) {
                tNear = t1;
                n.x = 0;
                n.y = -1;
                n.z = 0;
            }
            if (t2 > epsilon && t2 < tNear) {
                tNear = t2;
                n.x = 0;
                n.y = 1;
                n.z = 0;
            }
        }
        if (d.z != 0) {
            t1 = ((nz<<level) - o.z) / d.z;
            t2 = (((nz+1)<<level) - o.z) / d.z;
            if (t1 > epsilon && t1 < tNear) {
                tNear = t1;
                n.x = 0;
                n.y = 0;
                n.z = -1;
            }
            if (t2 > epsilon && t2 < tNear) {
                tNear = t2;
                n.x = 0;
                n.y = 0;
                n.z = 1;
            }
        }
        o.x = o.x + d.x * (tNear + 0.0001f);
        o.y = o.y + d.y * (tNear + 0.0001f);
        o.z = o.z + d.z * (tNear + 0.0001f);
        return trace(d, o, n, worldTransform, light, mix, node.type, dist + tNear);
    }

}

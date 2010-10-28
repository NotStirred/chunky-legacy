package se.llbit.chunky.octree;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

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
		
		cache = root;
		cacheLevel = levels;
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
		for (int i = levels; i > 0; --i) {
			if (node.type == type) {
				return;
			} else if (node.type != -1) {
				node.subdivide();
				for (int j = parents.size()-1; j >= 0; --j) {
					OctNode parent = parents.get(j);
					if (parent.type == -1)
						break;
					parent.type = -1;
				}
			}
			
			int xbit = 0x01 & (x >> i);
			int ybit = 0x01 & (y >> i);
			int zbit = 0x01 & (z >> i);
			parents.add(node);
			node = node.children[(xbit<<2) | (ybit<<1) | zbit];
			
		}
		node.type = type;
		
		// apply changes
		int newType = node.type;
		for (int i = parents.size()-1; i >= 0; --i) {
			OctNode parent = parents.get(i);
			
			if (newType == -1) {
				parent.type = -1;
				
			} else if (parent.type == -1) {
				boolean allSame = true;
				for (OctNode child: parent.children) {
					if (child.type != newType) {
						allSame = false;
						break;
					}
				}
				if (allSame) {
					// merge
					parent.type = newType;
					
					children[0] = null;
					children[1] = null;
					children[2] = null;
					children[3] = null;
					children[4] = null;
					children[5] = null;
					children[6] = null;
					children[7] = null;
					if (parent != null)
						parent.childModified(type);
				} else {
					type = -1;
				}
			}
			break;
		}
		
	}
	
	public int get(int x, int y, int z) {
		if ((x >>> cacheLevel) != cx ||
				(y >>> cacheLevel) != cy ||
				(z >>> cacheLevel) != cz)
			flushCache();
		
		OctNode node = cache;
		for (int i = cacheLevel; i >= 0; --i) {
			if (node.type != -1)
				break;
			
			int xbit = 0x01 & (x >> i);
			int ybit = 0x01 & (y >> i);
			int zbit = 0x01 & (z >> i);
			node = node.children[(xbit<<2) | (ybit<<1) | zbit];
			
		}
		return node.type;
	}
	
	private void flushCache() {
		cache = root;
		cacheLevel = levels;
	}

	private void childModified(int newType) {
		if (newType == -1) {
			type = -1;
			if (parent != null)
				parent.childModified(type);
		} else if (type == -1) {
			boolean allSame = true;
			for (Octree child: children) {
				if (child.type != newType) {
					allSame = false;
					break;
				}
			}
			if (allSame) {
				// merge
				type = newType;
				children[0] = null;
				children[1] = null;
				children[2] = null;
				children[3] = null;
				children[4] = null;
				children[5] = null;
				children[6] = null;
				children[7] = null;
				if (parent != null)
					parent.childModified(type);
			} else {
				type = -1;
			}
		} else {
			type = -1;
			if (parent != null)
				parent.childModified(type);
		}
	}

	/**
	 * Subdivide this node.
	 * 
	 */
	private void subdivide() {
		int xm = x0 + (1<<level-1);
		int ym = y0 + (1<<level-1);
		int zm = z0 + (1<<level-1);
		
		children = new Octree[8];
		children[0] = new Octree(this, x0, y0, z0);
		children[1] = new Octree(this, x0, y0, zm);
		children[2] = new Octree(this, x0, ym, z0);
		children[3] = new Octree(this, x0, ym, zm);
		children[4] = new Octree(this, xm, y0, z0);
		children[5] = new Octree(this, xm, y0, zm);
		children[6] = new Octree(this, xm, ym, z0);
		children[7] = new Octree(this, xm, ym, zm);
	}

}

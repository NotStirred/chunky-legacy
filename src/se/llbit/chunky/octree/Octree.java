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
		
		public void merge(int newType) {
			type = newType;
			children[0] = null;
			children[1] = null;
			children[2] = null;
			children[3] = null;
			children[4] = null;
			children[5] = null;
			children[6] = null;
			children[7] = null;
			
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
		int parentLevel = 1;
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
		if ((x >>> cacheLevel) != cx ||
				(y >>> cacheLevel) != cy ||
				(z >>> cacheLevel) != cz)
			flushCache();
		
		OctNode node = cache;
		int level = cacheLevel;
		for (; level >= 0; --level) {
			if (node.type != -1)
				break;
			
			int xbit = 0x01 & (x >> level);
			int ybit = 0x01 & (y >> level);
			int zbit = 0x01 & (z >> level);
			node = node.children[(xbit<<2) | (ybit<<1) | zbit];
			
		}
		cache = node;
		cacheLevel = level;
		return node.type;
	}
	
	private void flushCache() {
		cache = root;
		cacheLevel = levels;
	}

}

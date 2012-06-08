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
package se.llbit.math;

/**
 * A simple voxel Octree.
 * 
 * @author Jesper Öqvist (jesper@llbit.se)
 */
public class Octree {

	public final class OctNode {
		public int type;
		public OctNode[] children;

		public OctNode(int type) {
			this.type = type;
		}

		public final void subdivide() {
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

		public final void merge(int newType) {
			type = newType;
			children = null;
		}
		
		private final void copy(OctNode other) {
			if (other.children == null) {
				merge(other.type);
			} else {
				subdivide();
				for (int i = 0; i < 8; ++i) {
					children[i].copy(other);
				}
			}
		}
	}

	public final int depth;
	public final OctNode root;
	private final OctNode[] parents;
	private OctNode cache;
	private int cx = 0;
	private int cy = 0;
	private int cz = 0;
	private int cacheLevel;

	/**
	 * Create a new Octree. The dimensions of the Octree
	 * are 2^levels.
	 * @param octreeDepth The number of levels in the Octree.
	 */
	public Octree(int octreeDepth) {
		depth = octreeDepth;
		parents = new OctNode[depth];
		root = new OctNode(0);
		flushCache();
	}

	/**
	 * Set the voxel type at the given coordinates.
	 * 
	 * @param type The new voxel type to be set
	 * @param x
	 * @param y
	 * @param z
	 */
	public synchronized void set(int type, int x, int y, int z) {
		OctNode node = root;
		int parentLvl = depth-1;
		int level = parentLvl;
		for (int i = depth-1; i >= 0; --i) {
			level = i;
			parents[i] = node;

			if (node.type == type) {
				return;
			} else if (node.children == null) {
				node.subdivide();
				parentLvl = i;
			}

			int xbit = 1 & (x >> i);
			int ybit = 1 & (y >> i);
			int zbit = 1 & (z >> i);
			node = node.children[(xbit<<2) | (ybit<<1) | zbit];

		}
		node.type = type;

		// apply changes
		for (int i = level; i <= parentLvl; ++i) {
			OctNode parent = parents[i];

			boolean allSame = true;
			for (OctNode child: parent.children) {
				if (child.type != node.type) {
					allSame = false;
					break;
				}
			}

			if (allSame) {
				parent.merge(node.type);
				if (i > cacheLevel)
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
		cacheLevel = depth-1;
		cx = 0;
		cy = 0;
		cz = 0;
	}

	public synchronized void copy(Octree other) {
		root.copy(other.root);
	}

}

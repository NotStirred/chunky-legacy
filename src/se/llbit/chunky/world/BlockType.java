/**
 * Copyright (c) 2010 Jesper Öqvist <jesper@llbit.se>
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
package se.llbit.chunky.world;

/**
 * @author Jesper
 *
 */
public abstract class BlockType {
	
	public abstract int blockID();

	public static class Cobblestone extends BlockType {
		
		public String toString() {
			return "cobblestone";
		}

		@Override
		public int blockID() {
			return Blocks.BLOCK_COBBLESTONE;
		}

	}
	
	public static class Dirt extends BlockType {
		
		public String toString() {
			return "dirt";
		}

		@Override
		public int blockID() {
			return Blocks.BLOCK_DIRT;
		}

	}

}

/* Copyright (c) 2010 Jesper Öqvist <jesper@llbit.se>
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

import java.util.HashSet;
import java.util.Set;

/**
 * Block types. Would be nice to have block classes too.
 * 
 * @author Jesper
 * 
 */
public abstract class BlockType {

	public abstract boolean contains(byte id);
	
	/**
	 * Any block a mob can spawn on. 
	 */
	public static final BlockType unoccupiedBlock = new BlockType() {
		Set<Integer> set = new HashSet<Integer>();
		{
			set.add(Block.AIR.getBlockID());
			set.add(Block.SAPLING.getBlockID());
			set.add(Block.YELLOWFLOWER.getBlockID());
			set.add(Block.REDROSE.getBlockID());
			set.add(Block.BROWNMUSHROOM.getBlockID());
			set.add(Block.REDMUSHROOM.getBlockID());
			set.add(Block.TORCH.getBlockID());
			set.add(Block.FIRE.getBlockID());
			set.add(Block.REDSTONEWIRE.getBlockID());
			set.add(Block.CROPS.getBlockID());
			set.add(Block.SIGNPOST.getBlockID());
			set.add(Block.WOODENDOOR.getBlockID());
			set.add(Block.LADDER.getBlockID());
			set.add(Block.MINECARTTRACKS.getBlockID());
			set.add(Block.WALLSIGN.getBlockID());
			set.add(Block.STONEBUTTON.getBlockID());
			set.add(Block.LEVER.getBlockID());
			set.add(Block.STONEPRESSUREPLATE.getBlockID());
			set.add(Block.IRONDOOR.getBlockID());
			set.add(Block.WOODENPRESSUREPLATE.getBlockID());
			set.add(Block.WOODENDOOR.getBlockID());
			set.add(Block.REDSTONETORCHOFF.getBlockID());
			set.add(Block.REDSTONETORCHON.getBlockID());
			set.add(Block.SNOW.getBlockID());
			set.add(Block.SUGARCANE.getBlockID());
		}
		@Override
		public boolean contains(byte id) {
			return set.contains(id);
		}
	};
	
	public static final BlockType surfaceBlock = new BlockType() {
		@Override
		public boolean contains(byte id) {
			return id != Block.AIR.getBlockID();
		}
	};
	
	/**
	 * Blocks which are considered part of the terrain (for heightmap
	 * purposes). This is most of the solid blocks except tree, cacti,
	 * pumpkins among other decorational blocks.
	 */
	public static final BlockType terrainBlock = new BlockType() {
		Set<Integer> set = new HashSet<Integer>();
		{
			set.add(Block.STONE.getBlockID());
			set.add(Block.GRASS.getBlockID());
			set.add(Block.DIRT.getBlockID());
			set.add(Block.COBBLESTONE.getBlockID());
			set.add(Block.WOODENPLANKS.getBlockID());
			set.add(Block.BEDROCK.getBlockID());
			set.add(Block.SAND.getBlockID());
			set.add(Block.GRAVEL.getBlockID());
			set.add(Block.GOLDORE.getBlockID());
			set.add(Block.GOLDBLOCK.getBlockID());
			set.add(Block.IRONORE.getBlockID());
			set.add(Block.IRONBLOCK.getBlockID());
			set.add(Block.COALORE.getBlockID());
			set.add(Block.SANDSTONE.getBlockID());
			set.add(Block.WOOL.getBlockID());
			set.add(Block.DOUBLESTONESLAB.getBlockID());
			set.add(Block.STONESLAB.getBlockID());
			set.add(Block.BRICKS.getBlockID());
			set.add(Block.BOOKSHELF.getBlockID());
			set.add(Block.GRASS.getBlockID());
			set.add(Block.MOSSSTONE.getBlockID());
			set.add(Block.OBSIDIAN.getBlockID());
			set.add(Block.WOODENSTAIRS.getBlockID());
			set.add(Block.CHEST.getBlockID());
			set.add(Block.DIAMONDORE.getBlockID());
			set.add(Block.DIAMONDBLOCK.getBlockID());
			set.add(Block.WORKBENCH.getBlockID());
			set.add(Block.SOIL.getBlockID());
			set.add(Block.FURNACE.getBlockID());
			set.add(Block.BURNINGFURNACE.getBlockID());
			set.add(Block.STONESTAIRS.getBlockID());
			set.add(Block.REDSTONEORE.getBlockID());
			set.add(Block.GLOWINGREDSTONEORE.getBlockID());
			set.add(Block.CLAY.getBlockID());
			set.add(Block.JUKEBOX.getBlockID());
			set.add(Block.NETHERRACK.getBlockID());
			set.add(Block.SOULSAND.getBlockID());
			set.add(Block.GLOWSTONE.getBlockID());
		}
		@Override
		public boolean contains(byte id) {
			return set.contains(id);
		}
	};
	
	/**
 	 * Solid blocks are blocks which do not let any light pass through
 	 * (top-to-bottom).
 	 */
	public static final BlockType solidBlock = new BlockType() {
		Set<Integer> set = new HashSet<Integer>();
		{
			set.add(Block.STONE.getBlockID());
			set.add(Block.GRASS.getBlockID());
			set.add(Block.DIRT.getBlockID());
			set.add(Block.COBBLESTONE.getBlockID());
			set.add(Block.WOODENPLANKS.getBlockID());
			set.add(Block.WOOD.getBlockID());
			set.add(Block.BEDROCK.getBlockID());
			set.add(Block.SAND.getBlockID());
			set.add(Block.SANDSTONE.getBlockID());
			set.add(Block.GRAVEL.getBlockID());
			set.add(Block.GOLDORE.getBlockID());
			set.add(Block.GOLDBLOCK.getBlockID());
			set.add(Block.IRONORE.getBlockID());
			set.add(Block.IRONBLOCK.getBlockID());
			set.add(Block.COALORE.getBlockID());
			set.add(Block.WOOL.getBlockID());
			set.add(Block.DOUBLESTONESLAB.getBlockID());
			set.add(Block.STONESLAB.getBlockID());
			set.add(Block.BRICKS.getBlockID());
			set.add(Block.TNT.getBlockID());
			set.add(Block.BOOKSHELF.getBlockID());
			set.add(Block.MOSSSTONE.getBlockID());
			set.add(Block.OBSIDIAN.getBlockID());
			set.add(Block.WOODENSTAIRS.getBlockID());
			set.add(Block.CHEST.getBlockID());
			set.add(Block.DIAMONDORE.getBlockID());
			set.add(Block.DIAMONDBLOCK.getBlockID());
			set.add(Block.WORKBENCH.getBlockID());
			set.add(Block.SOIL.getBlockID());
			set.add(Block.FURNACE.getBlockID());
			set.add(Block.BURNINGFURNACE.getBlockID());
			set.add(Block.STONESTAIRS.getBlockID());
			set.add(Block.REDSTONEORE.getBlockID());
			set.add(Block.GLOWINGREDSTONEORE.getBlockID());
			set.add(Block.SNOW.getBlockID());
			set.add(Block.SNOWBLOCK.getBlockID());
			set.add(Block.CACTUS.getBlockID());
			set.add(Block.CLAY.getBlockID());
			set.add(Block.JUKEBOX.getBlockID());
			set.add(Block.PUMPKIN.getBlockID());
			set.add(Block.NETHERRACK.getBlockID());
			set.add(Block.SOULSAND.getBlockID());
			set.add(Block.GLOWSTONE.getBlockID());
			set.add(Block.JACKOLANTERN.getBlockID());
		}
		@Override
		public boolean contains(byte id) {
			return set.contains(id);
		}
	};
	
	public static final BlockType water = new BlockType() {
		@Override
		public boolean contains(byte id) {
			return id == Block.WATER.getBlockID()
				|| id == Block.STATIONARYWATER.getBlockID();
		}
	};
}

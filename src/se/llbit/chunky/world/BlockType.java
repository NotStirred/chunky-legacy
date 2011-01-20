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
		@Override
		public boolean contains(byte id) {
			return id == Block.air.getBlockID()
				|| id == Block.sapling.getBlockID()
				|| id == Block.yellowFlower.getBlockID()
				|| id == Block.redRose.getBlockID()
				|| id == Block.brownMushroom.getBlockID()
				|| id == Block.redMushroom.getBlockID()
				|| id == Block.torch.getBlockID()
				|| id == Block.fire.getBlockID()
				|| id == Block.redstoneWire.getBlockID()
				|| id == Block.crops.getBlockID()
				|| id == Block.signPost.getBlockID()
				|| id == Block.woodenDoor.getBlockID()
				|| id == Block.ladder.getBlockID()
				|| id == Block.minecartTracks.getBlockID()
				|| id == Block.wallSign.getBlockID()
				|| id == Block.stoneButton.getBlockID()
				|| id == Block.lever.getBlockID()
				|| id == Block.stonePressurePlate.getBlockID()
				|| id == Block.ironDoor.getBlockID()
				|| id == Block.woodenPressurePlate.getBlockID()
				|| id == Block.woodenDoor.getBlockID()
				|| id == Block.redstoneTorchOff.getBlockID()
				|| id == Block.redstoneTorchOn.getBlockID()
				|| id == Block.snow.getBlockID()
				|| id == Block.sugarCane.getBlockID();
		}
	};
	
	public static final BlockType surfaceBlock = new BlockType() {
		@Override
		public boolean contains(byte id) {
			// TODO: make complete
			return id != Block.air.getBlockID()
				&& id != Block.sapling.getBlockID()
				&& id != Block.signPost.getBlockID()
				&& id != Block.wallSign.getBlockID()
				&& id != Block.ladder.getBlockID()
				&& id != Block.stoneButton.getBlockID();
		}
	};
	
	/**
	 * Blocks which are considered part of the terrain (for heightmap
	 * purposes). This is most of the solid blocks except tree, cacti,
	 * pumpkins among other decorational blocks.
	 */
	public static final BlockType terrainBlock = new BlockType() {
		@Override
		public boolean contains(byte id) {
			return id == Block.stone.getBlockID()
				|| id == Block.grass.getBlockID()
				|| id == Block.dirt.getBlockID()
				|| id == Block.cobblestone.getBlockID()
				|| id == Block.woodenPlanks.getBlockID()
				|| id == Block.bedrock.getBlockID()
				|| id == Block.sand.getBlockID()
				|| id == Block.gravel.getBlockID()
				|| id == Block.goldOre.getBlockID()
				|| id == Block.goldBlock.getBlockID()
				|| id == Block.ironOre.getBlockID()
				|| id == Block.ironBlock.getBlockID()
				|| id == Block.coalOre.getBlockID()
				|| id == Block.sandstone.getBlockID()
				|| id == Block.wool.getBlockID()
				|| id == Block.doubleStoneSlab.getBlockID()
				|| id == Block.stoneSlab.getBlockID()
				|| id == Block.bricks.getBlockID()
				|| id == Block.bookshelf.getBlockID()
				|| id == Block.grass.getBlockID()
				|| id == Block.mossStone.getBlockID()
				|| id == Block.obsidian.getBlockID()
				|| id == Block.woodenStairs.getBlockID()
				|| id == Block.chest.getBlockID()
				|| id == Block.diamondOre.getBlockID()
				|| id == Block.diamondBlock.getBlockID()
				|| id == Block.workbench.getBlockID()
				|| id == Block.soil.getBlockID()
				|| id == Block.furnace.getBlockID()
				|| id == Block.burningFurnace.getBlockID()
				|| id == Block.stoneStairs.getBlockID()
				|| id == Block.redstoneOre.getBlockID()
				|| id == Block.glowingRedstoneOre.getBlockID()
				|| id == Block.clay.getBlockID()
				|| id == Block.jukebox.getBlockID()
				|| id == Block.netherrack.getBlockID()
				|| id == Block.soulSand.getBlockID()
				|| id == Block.glowstone.getBlockID();
		}
	};
	
	/**
 	 * Solid blocks are blocks which do not let any light pass through
 	 * (top-to-bottom).
 	 */
	public static final BlockType solidBlock = new BlockType() {
		@Override
		public boolean contains(byte id) {
			return id == Block.stone.getBlockID()
				|| id == Block.grass.getBlockID()
				|| id == Block.dirt.getBlockID()
				|| id == Block.cobblestone.getBlockID()
				|| id == Block.woodenPlanks.getBlockID()
				|| id == Block.wood.getBlockID()
				|| id == Block.bedrock.getBlockID()
				|| id == Block.sand.getBlockID()
				|| id == Block.sandstone.getBlockID()
				|| id == Block.gravel.getBlockID()
				|| id == Block.goldOre.getBlockID()
				|| id == Block.goldBlock.getBlockID()
				|| id == Block.ironOre.getBlockID()
				|| id == Block.ironBlock.getBlockID()
				|| id == Block.coalOre.getBlockID()
				|| id == Block.wool.getBlockID()
				|| id == Block.doubleStoneSlab.getBlockID()
				|| id == Block.stoneSlab.getBlockID()
				|| id == Block.bricks.getBlockID()
				|| id == Block.tnt.getBlockID()
				|| id == Block.bookshelf.getBlockID()
				|| id == Block.mossStone.getBlockID()
				|| id == Block.obsidian.getBlockID()
				|| id == Block.woodenStairs.getBlockID()
				|| id == Block.chest.getBlockID()
				|| id == Block.diamondOre.getBlockID()
				|| id == Block.diamondBlock.getBlockID()
				|| id == Block.workbench.getBlockID()
				|| id == Block.soil.getBlockID()
				|| id == Block.furnace.getBlockID()
				|| id == Block.burningFurnace.getBlockID()
				|| id == Block.stoneStairs.getBlockID()
				|| id == Block.redstoneOre.getBlockID()
				|| id == Block.glowingRedstoneOre.getBlockID()
				|| id == Block.snow.getBlockID()
				|| id == Block.snowBlock.getBlockID()
				|| id == Block.cactus.getBlockID()
				|| id == Block.clay.getBlockID()
				|| id == Block.jukebox.getBlockID()
				|| id == Block.pumpkin.getBlockID()
				|| id == Block.netherrack.getBlockID()
				|| id == Block.soulSand.getBlockID()
				|| id == Block.glowstone.getBlockID()
				|| id == Block.jackOLantern.getBlockID();
		}
	};
	
	public static final BlockType water = new BlockType() {
		@Override
		public boolean contains(byte id) {
			return id == Block.water.getBlockID()
				|| id == Block.stationaryWater.getBlockID();
		}
	};
}

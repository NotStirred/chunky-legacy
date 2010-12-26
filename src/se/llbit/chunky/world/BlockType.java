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
	
	// TODO: change to icon index
	public abstract int getTileIndex();

	/**
	 * Any block a mob can spawn on. 
	 */
	public static final BlockType unoccupiedBlock = new BlockType() {
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_AIR
				|| id == Blocks.BLOCK_SAPLING
				|| id == Blocks.BLOCK_YELLOW_FLOWER
				|| id == Blocks.BLOCK_RED_FLOWER
				|| id == Blocks.BLOCK_BROWN_SHROOM
				|| id == Blocks.BLOCK_RED_SHROOM
				|| id == Blocks.BLOCK_TORCH
				|| id == Blocks.BLOCK_FIRE
				|| id == Blocks.BLOCK_REDSTONE_WIRE
				|| id == Blocks.BLOCK_CROPS
				|| id == Blocks.BLOCK_SIGN_POST
				|| id == Blocks.BLOCK_WOODEN_DOOR
				|| id == Blocks.BLOCK_LADDER
				|| id == Blocks.BLOCK_MINECART_TRACK
				|| id == Blocks.BLOCK_WALL_SIGN
				|| id == Blocks.BLOCK_BUTTON
				|| id == Blocks.BLOCK_LEVER
				|| id == Blocks.BLOCK_STONE_PRESSURE_PLATE
				|| id == Blocks.BLOCK_IRON_DOOR
				|| id == Blocks.BLOCK_WOODEN_PRESSURE_PLATE
				|| id == Blocks.BLOCK_WOODEN_DOOR
				|| id == Blocks.BLOCK_REDSTONE_TORCH_OFF
				|| id == Blocks.BLOCK_REDSTONE_TORCH
				|| id == Blocks.BLOCK_SNOW
				|| id == Blocks.BLOCK_REED;
		}
		@Override
		public int getTileIndex() {
			// FIXME
			return Blocks.BLOCK_AIR;
		}
	};
	
	public static final BlockType surfaceBlock = new BlockType() {
		@Override
		public boolean contains(byte id) {
			// TODO: make complete
			return id != Blocks.BLOCK_AIR
				&& id != Blocks.BLOCK_SAPLING
				&& id != Blocks.BLOCK_SIGN_POST
				&& id != Blocks.BLOCK_WALL_SIGN
				&& id != Blocks.BLOCK_LADDER
				&& id != Blocks.BLOCK_BUTTON;
		}
		@Override
		public int getTileIndex() {
			// FIXME
			return Blocks.BLOCK_AIR;
		}
	};
	
	/**
	 * Blocks which are considered part of the terrain (for heightmap
	 * purposes). This is most of the solid blocks except tree, cacti,
	 * pumpkins etc.
	 */
	public static final BlockType terrainBlock = new BlockType() {
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_STONE
			|| id == Blocks.BLOCK_GRASS
			|| id == Blocks.BLOCK_DIRT
			|| id == Blocks.BLOCK_COBBLESTONE
			|| id == Blocks.BLOCK_WOOD
			|| id == Blocks.BLOCK_BEDROCK
			|| id == Blocks.BLOCK_SAND
			|| id == Blocks.BLOCK_GRAVEL
			|| id == Blocks.BLOCK_GOLD_ORE
			|| id == Blocks.BLOCK_IRON_ORE
			|| id == Blocks.BLOCK_COAL_ORE
			|| id == Blocks.BLOCK_WOOL
			|| id == Blocks.BLOCK_DOUBLE_STEP
			|| id == Blocks.BLOCK_BRICK
			|| id == Blocks.BLOCK_BOOKSHELF 
			|| id == Blocks.BLOCK_MOSSY_COBBLESTONE
			|| id == Blocks.BLOCK_OBSIDIAN
			|| id == Blocks.BLOCK_WOODEN_STAIRS
			|| id == Blocks.BLOCK_CHEST
			|| id == Blocks.BLOCK_DIAMOND_ORE
			|| id == Blocks.BLOCK_DIAMOND_BLOCK
			|| id == Blocks.BLOCK_WORKBENCH
			|| id == Blocks.BLOCK_SOIL
			|| id == Blocks.BLOCK_FURNACE
			|| id == Blocks.BLOCK_FURNACE_BURNING
			|| id == Blocks.BLOCK_COBBLESTONE_STAIRS
			|| id == Blocks.BLOCK_REDSTONE_ORE
			|| id == Blocks.BLOCK_GLOWING_REDSTONE_ORE
			|| id == Blocks.BLOCK_CLAY
			|| id == Blocks.BLOCK_JUKEBOX
			|| id == Blocks.BLOCK_NETHERSTONE
			|| id == Blocks.BLOCK_SLOW_SAND
			|| id == Blocks.BLOCK_LIGHTSTONE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_AIR;
		}
	};
	
	/**
 	 * Solid blocks are blocks which do not let any light pass through
 	 * (top-to-bottom).
 	 */
	public static final BlockType solidBlock = new BlockType() {
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_STONE
				|| id == Blocks.BLOCK_GRASS
				|| id == Blocks.BLOCK_DIRT
				|| id == Blocks.BLOCK_COBBLESTONE
				|| id == Blocks.BLOCK_WOOD
				|| id == Blocks.BLOCK_BEDROCK
				|| id == Blocks.BLOCK_SAND
				|| id == Blocks.BLOCK_GRAVEL
				|| id == Blocks.BLOCK_GOLD_ORE
				|| id == Blocks.BLOCK_IRON_ORE
				|| id == Blocks.BLOCK_COAL_ORE
				|| id == Blocks.BLOCK_LOG
				|| id == Blocks.BLOCK_WOOL
				|| id == Blocks.BLOCK_GOLD_BLOCK
				|| id == Blocks.BLOCK_IRON_BLOCK
				|| id == Blocks.BLOCK_DOUBLE_STEP
				|| id == Blocks.BLOCK_STEP
				|| id == Blocks.BLOCK_BRICK
				|| id == Blocks.BLOCK_TNT
				|| id == Blocks.BLOCK_BOOKSHELF
				|| id == Blocks.BLOCK_MOSSY_COBBLESTONE
				|| id == Blocks.BLOCK_OBSIDIAN
				|| id == Blocks.BLOCK_WOODEN_STAIRS
				|| id == Blocks.BLOCK_CHEST
				|| id == Blocks.BLOCK_DIAMOND_ORE
				|| id == Blocks.BLOCK_DIAMOND_BLOCK
				|| id == Blocks.BLOCK_WORKBENCH
				|| id == Blocks.BLOCK_SOIL
				|| id == Blocks.BLOCK_FURNACE
				|| id == Blocks.BLOCK_FURNACE_BURNING
				|| id == Blocks.BLOCK_COBBLESTONE_STAIRS
				|| id == Blocks.BLOCK_REDSTONE_ORE
				|| id == Blocks.BLOCK_GLOWING_REDSTONE_ORE
				|| id == Blocks.BLOCK_SNOW
				|| id == Blocks.BLOCK_SNOW_BLOCK
				|| id == Blocks.BLOCK_CACTUS
				|| id == Blocks.BLOCK_CLAY
				|| id == Blocks.BLOCK_JUKEBOX
				|| id == Blocks.BLOCK_PUMPKIN
				|| id == Blocks.BLOCK_NETHERSTONE
				|| id == Blocks.BLOCK_SLOW_SAND
				|| id == Blocks.BLOCK_LIGHTSTONE
				|| id == Blocks.BLOCK_JACK_O_LANTERN;
		}
		@Override
		public int getTileIndex() {
			// FIXME
			return Blocks.BLOCK_AIR;
		}
		
	};

	public static final BlockType air = new BlockType() {
		@Override
		public String toString() {
			return "Air";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_AIR;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_AIR;
		}
	};
	
	public static final BlockType stone = new BlockType() {
		@Override
		public String toString() {
			return "Stone";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_STONE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_STONE;
		}
	};

	public static final BlockType grass = new BlockType() {
		@Override
		public String toString() {
			return "Grass";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_GRASS;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_GRASS;
		}
	};

	public static final BlockType dirt = new BlockType() {
		@Override
		public String toString() {
			return "Dirt";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_DIRT;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_DIRT;
		}
	};

	public static final BlockType cobblestone = new BlockType() {
		@Override
		public String toString() {
			return "Cobblestone";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_COBBLESTONE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_COBBLESTONE;
		}
	};

	public static final BlockType wood = new BlockType() {
		@Override
		public String toString() {
			return "Wood";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_WOOD;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_WOOD;
		}
	};

	public static final BlockType sapling = new BlockType() {
		@Override
		public String toString() {
			return "Sapling";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_SAPLING;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_SAPLING;
		}
	};

	public static final BlockType bedrock = new BlockType() {
		@Override
		public String toString() {
			return "Bedrock";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_BEDROCK;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_BEDROCK;
		}
	};

	public static final BlockType water = new BlockType() {
		@Override
		public String toString() {
			return "Water";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_WATER
				|| id == Blocks.BLOCK_WATER_STILL;
		}
		@Override
		public int getTileIndex() {
				return Blocks.BLOCK_WATER_STILL;
		}
	};

	public static final BlockType lava = new BlockType() {
		@Override
		public String toString() {
			return "Lava";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_LAVA
				|| id == Blocks.BLOCK_LAVA_STILL;
		}
		@Override
		public int getTileIndex() {
				return Blocks.BLOCK_LAVA_STILL;
		}
	};
	
	public static final BlockType sand = new BlockType() {
		@Override
		public String toString() {
			return "Sand";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_SAND;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_SAND;
		}
	};
	
	public static final BlockType gravel = new BlockType() {
		@Override
		public String toString() {
			return "Gravel";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_GRAVEL;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_GRAVEL;
		}
	};

	public static final BlockType goldOre = new BlockType() {
		@Override
		public String toString() {
			return "Gold Ore";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_GOLD_ORE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_GOLD_ORE;
		}
	};

	public static final BlockType ironOre = new BlockType() {
		@Override
		public String toString() {
			return "Iron Ore";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_IRON_ORE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_IRON_ORE;
		}
	};

	public static final BlockType coalOre = new BlockType() {
		@Override
		public String toString() {
			return "Coal Ore";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_COAL_ORE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_COAL_ORE;
		}
	};

	public static final BlockType log = new BlockType() {
		@Override
		public String toString() {
			return "Log";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_LOG;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_LOG;
		}
	};

	public static final BlockType leaves = new BlockType() {
		@Override
		public String toString() {
			return "Leaves";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_LEAVES;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_LEAVES;
		}
	};

	public static final BlockType sponge = new BlockType() {
		@Override
		public String toString() {
			return "Sponge";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_SPONGE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_SPONGE;
		}
	};

	public static final BlockType glass = new BlockType() {
		@Override
		public String toString() {
			return "Glass";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_GLASS;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_GLASS;
		}
	};

	public static final BlockType wool = new BlockType() {
		@Override
		public String toString() {
			return "Wool";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_WOOL;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_WOOL;
		}
	};

	public static final BlockType yellowFlower = new BlockType() {
		@Override
		public String toString() {
			return "Yellow Flower";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_YELLOW_FLOWER;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_YELLOW_FLOWER;
		}
	};

	public static final BlockType redFlower = new BlockType() {
		@Override
		public String toString() {
			return "Red Flower";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_RED_FLOWER;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_RED_FLOWER;
		}
	};

	public static final BlockType brownShroom = new BlockType() {
		@Override
		public String toString() {
			return "Brown Shroom";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_BROWN_SHROOM;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_BROWN_SHROOM;
		}
	};

	public static final BlockType redShroom = new BlockType() {
		@Override
		public String toString() {
			return "Red Shroom";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_RED_SHROOM;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_RED_SHROOM;
		}
	};

	public static final BlockType goldBlock = new BlockType() {
		@Override
		public String toString() {
			return "Gold Block";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_GOLD_BLOCK;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_GOLD_BLOCK;
		}
	};

	public static final BlockType ironBlock = new BlockType() {
		@Override
		public String toString() {
			return "Iron Block";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_IRON_BLOCK;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_IRON_BLOCK;
		}
	};

	public static final BlockType doubleStep = new BlockType() {
		@Override
		public String toString() {
			return "Double Step";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_DOUBLE_STEP;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_DOUBLE_STEP;
		}
	};

	public static final BlockType step = new BlockType() {
		@Override
		public String toString() {
			return "Step";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_STEP;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_STEP;
		}
	};

	public static final BlockType brick = new BlockType() {
		@Override
		public String toString() {
			return "Brick";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_BRICK;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_BRICK;
		}
	};

	public static final BlockType tnt = new BlockType() {
		@Override
		public String toString() {
			return "Tnt";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_TNT;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_TNT;
		}
	};

	public static final BlockType bookshelf = new BlockType() {
		@Override
		public String toString() {
			return "Bookshelf";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_BOOKSHELF;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_BOOKSHELF;
		}
	};

	public static final BlockType mossyCobblestone = new BlockType() {
		@Override
		public String toString() {
			return "Mossy Cobblestone";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_MOSSY_COBBLESTONE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_MOSSY_COBBLESTONE;
		}
	};

	public static final BlockType obsidian = new BlockType() {
		@Override
		public String toString() {
			return "Obsidian";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_OBSIDIAN;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_OBSIDIAN;
		}
	};

	public static final BlockType torch = new BlockType() {
		@Override
		public String toString() {
			return "Torch";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_TORCH;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_TORCH;
		}
	};

	public static final BlockType fire = new BlockType() {
		@Override
		public String toString() {
			return "Fire";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_FIRE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_FIRE;
		}
	};

	public static final BlockType mobSpawner = new BlockType() {
		@Override
		public String toString() {
			return "Mob Spawner";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_MOB_SPAWNER;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_MOB_SPAWNER;
		}
	};

	public static final BlockType woodenStairs = new BlockType() {
		@Override
		public String toString() {
			return "Wooden Stairs";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_WOODEN_STAIRS;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_WOODEN_STAIRS;
		}
	};

	public static final BlockType chest = new BlockType() {
		@Override
		public String toString() {
			return "Chest";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_CHEST;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_CHEST;
		}
	};

	public static final BlockType redstoneWire = new BlockType() {
		@Override
		public String toString() {
			return "Redstone Wire";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_REDSTONE_WIRE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_REDSTONE_WIRE;
		}
	};

	public static final BlockType diamondOre = new BlockType() {
		@Override
		public String toString() {
			return "Diamond Ore";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_DIAMOND_ORE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_DIAMOND_ORE;
		}
	};

	public static final BlockType diamondBlock = new BlockType() {
		@Override
		public String toString() {
			return "Diamond Block";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_DIAMOND_BLOCK;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_DIAMOND_BLOCK;
		}
	};

	public static final BlockType workbench = new BlockType() {
		@Override
		public String toString() {
			return "Workbench";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_WORKBENCH;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_WORKBENCH;
		}
	};

	public static final BlockType crops = new BlockType() {
		@Override
		public String toString() {
			return "Crops";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_CROPS;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_CROPS;
		}
	};

	public static final BlockType soil = new BlockType() {
		@Override
		public String toString() {
			return "Soil";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_SOIL;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_SOIL;
		}
	};

	public static final BlockType furnace = new BlockType() {
		@Override
		public String toString() {
			return "Furnace";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_FURNACE
				|| id == Blocks.BLOCK_FURNACE_BURNING;
		}
		@Override
		public int getTileIndex() {
				return Blocks.BLOCK_FURNACE;
		}
	};

	public static final BlockType sign = new BlockType() {
		@Override
		public String toString() {
			return "Sign";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_SIGN_POST
				|| id == Blocks.BLOCK_WALL_SIGN;
		}
		@Override
		public int getTileIndex() {
				return Blocks.BLOCK_WALL_SIGN;
		}
	};

	public static final BlockType lever = new BlockType() {
		@Override
		public String toString() {
			return "Lever";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_LEVER;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_LEVER;
		}
	};

	public static final BlockType pressurePlate = new BlockType() {
		@Override
		public String toString() {
			return "Pressure Plate";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_STONE_PRESSURE_PLATE
				|| id == Blocks.BLOCK_WOODEN_PRESSURE_PLATE;
		}
		@Override
		public int getTileIndex() {
				return Blocks.BLOCK_WOODEN_PRESSURE_PLATE;
		}
	};

	public static final BlockType redstoneOre = new BlockType() {
		@Override
		public String toString() {
			return "Redstone Ore";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_REDSTONE_ORE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_REDSTONE_ORE;
		}
	};

	public static final BlockType redstoneTorch = new BlockType() {
		@Override
		public String toString() {
			return "Redstone Torch";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_REDSTONE_TORCH
				|| id == Blocks.BLOCK_REDSTONE_TORCH_OFF;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_REDSTONE_TORCH;
		}
	};

	public static final BlockType button = new BlockType() {
		@Override
		public String toString() {
			return "Button";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_BUTTON;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_BUTTON;
		}
	};

	public static final BlockType snow = new BlockType() {
		@Override
		public String toString() {
			return "Snow";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_SNOW
				|| id == Blocks.BLOCK_SNOW_BLOCK;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_SNOW_BLOCK;
		}
	};

	public static final BlockType ice = new BlockType() {
		@Override
		public String toString() {
			return "Ice";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_ICE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_ICE;
		}
	};

	public static final BlockType cactus = new BlockType() {
		@Override
		public String toString() {
			return "Cactus";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_CACTUS;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_CACTUS;
		}
	};

	public static final BlockType clay = new BlockType() {
		@Override
		public String toString() {
			return "Clay";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_CLAY;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_CLAY;
		}
	};

	public static final BlockType reed = new BlockType() {
		@Override
		public String toString() {
			return "Reed";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_REED;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_REED;
		}
	};

	public static final BlockType jukebox = new BlockType() {
		@Override
		public String toString() {
			return "Jukebox";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_JUKEBOX;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_JUKEBOX;
		}
	};

	public static final BlockType fence = new BlockType() {
		@Override
		public String toString() {
			return "Fence";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_FENCE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_FENCE;
		}
	};

	public static final BlockType pumpkin = new BlockType() {
		@Override
		public String toString() {
			return "Pumpkin";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_PUMPKIN;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_PUMPKIN;
		}
	};

	public static final BlockType netherstone = new BlockType() {
		@Override
		public String toString() {
			return "Netherstone";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_NETHERSTONE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_NETHERSTONE;
		}
	};

	public static final BlockType slowSand = new BlockType() {
		@Override
		public String toString() {
			return "Slow Sand";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_SLOW_SAND;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_SLOW_SAND;
		}
	};

	public static final BlockType lightstone = new BlockType() {
		@Override
		public String toString() {
			return "Lightstone";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_LIGHTSTONE;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_LIGHTSTONE;
		}
	};

	public static final BlockType portal = new BlockType() {
		@Override
		public String toString() {
			return "Portal";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_PORTAL;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_PORTAL;
		}
	};

	public static final BlockType jackOLantern = new BlockType() {
		@Override
		public String toString() {
			return "Jack-O-Lantern";
		}
		@Override
		public boolean contains(byte id) {
			return id == Blocks.BLOCK_JACK_O_LANTERN;
		}
		@Override
		public int getTileIndex() {
			return Blocks.BLOCK_JACK_O_LANTERN;
		}
	};

}

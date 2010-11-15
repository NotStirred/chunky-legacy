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
 * This class describes all available blocks in Minecraft.
 * 
 * Most of the names are directly taken from the minecraft Wiki.
 * I changed some to make them shorter.
 * 
 * 
 * @author Jesper
 *
 */
public class Blocks {
	
	/*
	 * Block IDs
	 */
	public static final int BLOCK_AIR = 0x00;
	public static final int BLOCK_STONE = 0x01;
	public static final int BLOCK_GRASS = 0x02;
	public static final int BLOCK_DIRT = 0x03;
	public static final int BLOCK_COBBLESTONE = 0x04;
	public static final int BLOCK_WOOD = 0x05;
	public static final int BLOCK_SAPLING = 0x06;
	public static final int BLOCK_BEDROCK = 0x07;
	public static final int BLOCK_WATER = 0x08;
	public static final int BLOCK_WATER_STILL = 0x09;
	public static final int BLOCK_LAVA = 0x0A;
	public static final int BLOCK_LAVA_STILL = 0x0B;
	public static final int BLOCK_SAND = 0x0C;
	public static final int BLOCK_GRAVEL = 0x0D;
	public static final int BLOCK_GOLD_ORE = 0x0E;
	public static final int BLOCK_IRON_ORE = 0x0F;
	public static final int BLOCK_COAL_ORE = 0x10;
	public static final int BLOCK_LOG = 0x11;
	public static final int BLOCK_LEAVES = 0x12;
	public static final int BLOCK_SPONGE = 0x13;
	public static final int BLOCK_GLASS = 0x14;
	public static final int BLOCK_15 = 0x15;
	public static final int BLOCK_16 = 0x16;
	public static final int BLOCK_17 = 0x17;
	public static final int BLOCK_18 = 0x18;
	public static final int BLOCK_19 = 0x19;
	public static final int BLOCK_1A = 0x1A;
	public static final int BLOCK_1B = 0x1B;
	public static final int BLOCK_1C = 0x1C;
	public static final int BLOCK_1D = 0x1D;
	public static final int BLOCK_1E = 0x1E;
	public static final int BLOCK_1F = 0x1F;
	public static final int BLOCK_20 = 0x20;
	public static final int BLOCK_21 = 0x21;
	public static final int BLOCK_22 = 0x22;
	public static final int BLOCK_WOOL = 0x23;
	public static final int BLOCK_24 = 0x24;
	public static final int BLOCK_YELLOW_FLOWER = 0x25;
	public static final int BLOCK_RED_FLOWER = 0x26;
	public static final int BLOCK_BROWN_SHROOM = 0x27;
	public static final int BLOCK_RED_SHROOM = 0x28;
	public static final int BLOCK_GOLD_BLOCK = 0x29;
	public static final int BLOCK_IRON_BLOCK = 0x2A;
	public static final int BLOCK_DOUBLE_STEP = 0x2B;
	public static final int BLOCK_STEP = 0x2C;
	public static final int BLOCK_BRICK = 0x2D;
	public static final int BLOCK_TNT = 0x2E;
	public static final int BLOCK_BOOKSHELF = 0x2F;
	public static final int BLOCK_MOSSY_COBBLESTONE = 0x30;
	public static final int BLOCK_OBSIDIAN = 0x31;
	public static final int BLOCK_TORCH = 0x32;
	public static final int BLOCK_FIRE = 0x33;
	public static final int BLOCK_MOB_SPAWNER = 0x34;
	public static final int BLOCK_WOODEN_STAIRS = 0x35;
	public static final int BLOCK_CHEST = 0x36;
	public static final int BLOCK_REDSTONE_WIRE = 0x37;
	public static final int BLOCK_DIAMOND_ORE = 0x38;
	public static final int BLOCK_DIAMOND_BLOCK = 0x39;
	public static final int BLOCK_WORKBENCH = 0x3A;
	public static final int BLOCK_CROPS = 0x3B;
	public static final int BLOCK_SOIL = 0x3C;
	public static final int BLOCK_FURNACE = 0x3D;
	public static final int BLOCK_FURNACE_BURNING = 0x3E;
	public static final int BLOCK_SIGN_POST = 0x3F;
	public static final int BLOCK_WOODEN_DOOR = 0x40;
	public static final int BLOCK_LADDER = 0x41;
	public static final int BLOCK_MINECART_TRACK = 0x42;
	public static final int BLOCK_COBBLESTONE_STAIRS = 0x43;
	public static final int BLOCK_WALL_SIGN = 0x44;
	public static final int BLOCK_LEVER = 0x45;
	public static final int BLOCK_STONE_PRESSURE_PLATE = 0x46;
	public static final int BLOCK_IRON_DOOR = 0x47;
	public static final int BLOCK_WOODEN_PRESSURE_PLATE = 0x48;
	public static final int BLOCK_REDSTONE_ORE = 0x49;
	public static final int BLOCK_GLOWING_REDSTONE_ORE = 0x4A;
	public static final int BLOCK_REDSTONE_TORCH_OFF = 0x4B;
	public static final int BLOCK_REDSTONE_TORCH = 0x4C;
	public static final int BLOCK_BUTTON = 0x4D;
	public static final int BLOCK_SNOW = 0x4E;
	public static final int BLOCK_ICE = 0x4F;
	public static final int BLOCK_SNOW_BLOCK = 0x50;
	public static final int BLOCK_CACTUS = 0x51;
	public static final int BLOCK_CLAY = 0x52;
	public static final int BLOCK_REED = 0x53;
	public static final int BLOCK_JUKEBOX = 0x54;
	public static final int BLOCK_FENCE = 0x55;
	public static final int BLOCK_PUMPKIN = 0x56;
	public static final int BLOCK_NETHERSTONE = 0x57;
	public static final int BLOCK_SLOW_SAND = 0x58;
	public static final int BLOCK_LIGHTSTONE = 0x59;
	public static final int BLOCK_PORTAL = 0x5A;
	public static final int BLOCK_JACK_O_LANTERN = 0x5B;
	
	/*
	 * this maps the block IDs to coordinates in the terrain.png image
	 */
	public static final int[] terrainmap = new int[] {
		/*	       0     1     2     3     4     5     6     7     8     9     A     B     C     D     E     F   */
		/*0*/	  -1, 0x01, 0x00, 0x02, 0x10, 0x04, 0x0F, 0x11, 0xCD, 0xCD, 0xED, 0xED, 0x12, 0x13, 0x20, 0x21,
		/*1*/	0x22, 0x15, 0x35, 0x30, 0x31,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
		/*2*/	  -1,   -1,   -1, 0x40,   -1, 0x0D, 0x0C, 0x1D, 0x1C, 0x17, 0x16, 0x05, 0x06, 0x07, 0x09, 0x23,
		/*3*/	0x24, 0x25, 0x50, 0x1F, 0x41, 0x04, 0x19, 0x64, 0x32, 0x18, 0x2B, 0x5F, 0x57, 0x2C, 0x3D,   -1,
		/*4*/	0x51, 0x53, 0x80, 0x10,   -1, 0x60,   -1, 0x52,   -1, 0x33, 0x33, 0x73, 0x63,   -1, 0x42, 0x43,
		/*5*/	0x42, 0x45, 0x48, 0x49, 0x4B,   -1, 0x77, 0x67, 0x68, 0x69, 0x1E, 0x78,   -1,   -1,   -1,   -1,
		/*6*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
		/*7*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
		/*8*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
		/*9*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
		/*A*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
		/*B*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
		/*C*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
		/*D*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
		/*F*/	  -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1
	};
	
	/*
	 * map block IDs to block names
	 */
	public static final String[] blocknames = new String[] {
		/*	       0     1     2     3     4     5     6     7     8     9     A     B     C     D     E     F   */
		/*0*/	"air", "stone",   "grass",   "dirt",   "cobblestone",   "wood",   "sapling",   "bedrock", "water", "still water",   "lava",   "still lava",   "sand",   "gravel",   "gold ore",   "iron ore",
		/*1*/ "coal ore",   "log",   "leaves",   "sponge",   "glass",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",
		/*2*/     "",   "",   "",   "",   "",   "yellow flower",   "red flower",   "brown shroom",   "red shroom",   "gold block",   "iron block",   "double step",   "step",   "brick",   "tnt",   "bookshelf",
		/*3*/     "mossy cobblestone",   "obsidian",   "torch",   "fire",   "mob spawner",   "wooden stairs",   "chest",   "redstone wire",   "diamond ore",   "diamond block", "workbench",   "crops",   "soil",   "furnace",   "furnace lit",   "sign post",
		/*4*/     "wooden door",   "ladder",   "minecart track",   "stone stairs",   "wall sign",   "lever",   "stone pressure plate",   "iron door",   "wooden pressure plate",   "redstone ore",   "glowing redstone ore",   "redstone torch (off)",   "redstone torch (on)",   "stone button",   "snow",   "ice",
		/*5*/     "snow block",   "cactus",   "clay",   "reed",   "jukebox",   "fence",   "pumpkin",   "bloodstone",   "slow sand",   "lightstone",   "portal",   "jack-o-lantern",   "",   "",   "",   "",
		/*6*/     "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",
		/*7*/     "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",
		/*8*/     "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",
		/*9*/     "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",
		/*A*/     "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",
		/*B*/     "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",
		/*C*/     "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",
		/*D*/     "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",
		/*F*/     "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   "",   ""
	};

	/**
	 * Solid blocks which occur naturally.
	 * 
	 * @param block
	 * @return true if the block is solid
	 */
	public static boolean isNaturalTerrain(byte block) {
		return block == BLOCK_STONE
			|| block == BLOCK_GRASS
			|| block == BLOCK_DIRT
			|| block == BLOCK_COBBLESTONE
			|| block == BLOCK_BEDROCK
			|| block == BLOCK_SAND
			|| block == BLOCK_GRAVEL
			|| block == BLOCK_GOLD_ORE
			|| block == BLOCK_IRON_ORE
			|| block == BLOCK_COAL_ORE
			|| block == BLOCK_MOSSY_COBBLESTONE
			|| block == BLOCK_OBSIDIAN
			|| block == BLOCK_DIAMOND_ORE
			|| block == BLOCK_SOIL
			|| block == BLOCK_REDSTONE_ORE
			|| block == BLOCK_GLOWING_REDSTONE_ORE
			|| block == BLOCK_CLAY
			|| block == BLOCK_NETHERSTONE
			|| block == BLOCK_SLOW_SAND
			|| block == BLOCK_LIGHTSTONE;
	}
	
	/**
	 * Blocks which are considered part of the terrain (for heightmap
	 * purposes). This is most of the solid blocks except tree, cacti,
	 * pumpkins etc.
	 * 
	 * @param block
	 * @return
	 */
	public static boolean isTerrain(byte block) {
		return block == BLOCK_STONE
			|| block == BLOCK_GRASS
			|| block == BLOCK_DIRT
			|| block == BLOCK_COBBLESTONE
			|| block == BLOCK_WOOD
			|| block == BLOCK_BEDROCK
			|| block == BLOCK_SAND
			|| block == BLOCK_GRAVEL
			|| block == BLOCK_GOLD_ORE
			|| block == BLOCK_IRON_ORE
			|| block == BLOCK_COAL_ORE
			|| block == BLOCK_WOOL
			|| block == BLOCK_DOUBLE_STEP
			|| block == BLOCK_BRICK
			|| block == BLOCK_BOOKSHELF 
			|| block == BLOCK_MOSSY_COBBLESTONE
			|| block == BLOCK_OBSIDIAN
			|| block == BLOCK_WOODEN_STAIRS
			|| block == BLOCK_CHEST
			|| block == BLOCK_DIAMOND_ORE
			|| block == BLOCK_DIAMOND_BLOCK
			|| block == BLOCK_WORKBENCH
			|| block == BLOCK_SOIL
			|| block == BLOCK_FURNACE
			|| block == BLOCK_FURNACE_BURNING
			|| block == BLOCK_COBBLESTONE_STAIRS
			|| block == BLOCK_REDSTONE_ORE
			|| block == BLOCK_GLOWING_REDSTONE_ORE
			|| block == BLOCK_CLAY
			|| block == BLOCK_JUKEBOX
			|| block == BLOCK_NETHERSTONE
			|| block == BLOCK_SLOW_SAND
			|| block == BLOCK_LIGHTSTONE;
	}
	
	/**
	 * Solid blocks are blocks which do not let light pass through.
	 * 
	 * @param block
	 * @return true if the block is solid
	 */
	public static boolean isSolid(byte block) {
		// TODO: make complete
		return block == BLOCK_STONE
			|| block == BLOCK_GRASS
			|| block == BLOCK_DIRT
			|| block == BLOCK_COBBLESTONE
			|| block == BLOCK_BEDROCK
			|| block == BLOCK_SAND
			|| block == BLOCK_GRAVEL
			|| block == BLOCK_GOLD_ORE
			|| block == BLOCK_IRON_ORE
			|| block == BLOCK_COAL_ORE
			|| block == BLOCK_MOSSY_COBBLESTONE
			|| block == BLOCK_OBSIDIAN
			|| block == BLOCK_DIAMOND_ORE
			|| block == BLOCK_SOIL
			|| block == BLOCK_REDSTONE_ORE
			|| block == BLOCK_GLOWING_REDSTONE_ORE
			|| block == BLOCK_CLAY
			|| block == BLOCK_NETHERSTONE
			|| block == BLOCK_SLOW_SAND
			|| block == BLOCK_LIGHTSTONE;
	}

	/**
	 * Any block a mob can spawn on.
	 * 
	 * @param block
	 * @return true if the block is empty
	 */
	public static boolean isUnoccupied(byte block) {
		return block == BLOCK_AIR
			|| block == BLOCK_SAPLING
			|| block == BLOCK_YELLOW_FLOWER
			|| block == BLOCK_RED_FLOWER
			|| block == BLOCK_BROWN_SHROOM
			|| block == BLOCK_RED_SHROOM //flugsvamp
			|| block == BLOCK_TORCH
			|| block == BLOCK_FIRE
			|| block == BLOCK_REDSTONE_WIRE
			|| block == BLOCK_CROPS
			|| block == BLOCK_SIGN_POST
			|| block == BLOCK_WOODEN_DOOR
			|| block == BLOCK_LADDER
			|| block == BLOCK_MINECART_TRACK
			|| block == BLOCK_WALL_SIGN
			|| block == BLOCK_BUTTON
			|| block == BLOCK_LEVER
			|| block == BLOCK_STONE_PRESSURE_PLATE
			|| block == BLOCK_IRON_DOOR
			|| block == BLOCK_WOODEN_PRESSURE_PLATE
			|| block == BLOCK_WOODEN_DOOR
			|| block == BLOCK_REDSTONE_TORCH_OFF
			|| block == BLOCK_REDSTONE_TORCH
			|| block == BLOCK_SNOW
			|| block == BLOCK_REED;
	}

	/**
	 * Does the given block ID represent a water block?
	 * 
	 * @param block the id of potential water block
	 * @return true if it was a water ID
	 */
	public static boolean isWater(byte block) {
		return block == BLOCK_WATER
			|| block == BLOCK_WATER_STILL;
	}

	public static boolean isSnowCovered(byte[] blocks, int x, int y, int z) {
		int offs1 = Math.min(127, y+1) + ( z * 128 + ( x * 128 * 16 ) ); 
		byte block1 = blocks[offs1];
		return block1 == 0x4E;
	}

}

package se.llbit.chunky.world;

public class Blocks {
	
	public static final int[] terrainmap = new int[] {
		/*	       0     1     2     3     4     5     6     7     8     9     A     B     C     D     E     F   */
		/*0*/	  -1, 0x01, 0x00, 0x02, 0x10, 0x04, 0x0F, 0x11, 0xCD, 0xCD, 0xED, 0xED, 0x12, 0x13, 0x20, 0x21,
		/*1*/	0x22, 0x15, 0x35, 0x30, 0x31,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
		/*2*/	  -1,   -1,   -1, 0x40,   -1, 0x0D, 0x0C, 0x1D, 0x1C, 0x17, 0x16, 0x05, 0x06, 0x07, 0x09, 0x23,
		/*3*/	0x24, 0x25, 0x50, 0x1F, 0x41, 0x04, 0x19, 0x64, 0x32, 0x18, 0x2B, 0x5F, 0x57, 0x01, 0x01,   -1,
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
	 * Solid blocks fill let no light pass through.
	 * 
	 * @param block
	 * @return true if the block is solid
	 */
	public static boolean isSolid(byte block) {
		return false;
	}

	/**
	 * Any block a mob can spawn on.
	 * 
	 * @param block
	 * @return true if the block is empty
	 */
	public static boolean isUnoccupied(byte block) {
		return block == 0x00 //air
			|| block == 0x06 //sapling
			|| block == 0x25 //yellow flower
			|| block == 0x26 //red rose
			|| block == 0x27 //brown shroom
			|| block == 0x28 //red shroom
			|| block == 0x32 //torch
			|| block == 0x33 //fire
			|| block == 0x37 //redstone wire
			|| block == 0x3B //wheat
			|| block == 0x3F //signpost
			|| block == 0x40 //wood door
			|| block == 0x41 //ladder
			|| block == 0x42 //cart track
			|| block == 0x44 //wall sign
			|| block == 0x45 //switch
			|| block == 0x46 //stone pressure plate
			|| block == 0x47 //iron door
			|| block == 0x48 //wood pressure plate
			|| block == 0x4B //redstone torch (off)
			|| block == 0x4C //redstone torch (on)
			|| block == 0x4D //stone button
			|| block == 0x4E //snow
			|| block == 0x53; //reed
	}

	public static boolean isWater(byte block) {
		return block == 0x08 //water
			|| block == 0x09; //still water
	}

	public static boolean isSnowCovered(byte[] blocks, int x, int y, int z) {
		int offs = y + ( z * 128 + ( x * 128 * 16 ) );
		int offs1 = Math.min(127, y+1) + ( z * 128 + ( x * 128 * 16 ) ); 
		byte block = blocks[offs];
		byte block1 = blocks[offs1];
		if (block1 == 0x4E && block == 0x02)
			return true;
		return false;
	}

}

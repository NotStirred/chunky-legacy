package se.llbit.chunky.world;

public class Blocks {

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
			|| block == 0x53; //reed
	}

}

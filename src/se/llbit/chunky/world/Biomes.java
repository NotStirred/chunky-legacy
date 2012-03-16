package se.llbit.chunky.world;

import java.awt.Color;

public interface Biomes {
	Color[] grassColor = new Color[] {
			new Color(0x75B646),// ocean
			new Color(0x8DB84A),// plains
			new Color(0x9BA863),// desert
			new Color(0x75B646),// extreme hills
			new Color(0x4A8F3A),// forest
			new Color(0x478852),// taiga
			new Color(0x3e5226),// swampland
			new Color(0x75B646),// river
			new Color(0x75B646),// hell
			new Color(0x75B646),// sky
			new Color(0x7A9C91),// frozen ocean
			new Color(0x7A9C91),// frozen river
			new Color(0x7A9C91),// ice plains
			new Color(0x7A9C91),// ice mountains
			new Color(0x939D88),// mushroom island
			new Color(0x939D88),// mushroom island shore
			new Color(0x75B646),// beach
			new Color(0x9BA863),// desert hills
			new Color(0x4A8F3A),// forest hills
			new Color(0x478852),// taiga hills
			new Color(0x75B646),// extreme hills edge
			new Color(0x3A8B25),// jungle
			new Color(0x3A8B25),// jungle hills
	};

	int NUM_BIOMES = 22;
}

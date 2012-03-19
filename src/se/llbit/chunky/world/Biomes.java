/* Copyright (c) 2012 Jesper Öqvist <jesper@llbit.se>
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
	Color unknown = new Color(0x7E7E7E);
}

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
 * This is not really used right now. Saving it for potential later use.
 * 
 * This class describes an area of blocks in the world. These were
 * used in a previous version of the RenderBuffer.
 * 
 * @author Jesper
 *
 */
public class BlockArea {
	
	public double x0;
	public double z0;
	public double x1;
	public double z1;
	
	public BlockArea(double bx0, double bz0, double bx1, double bz1) {
		x0 = bx0;
		z0 = bz0;
		x1 = bx1;
		z1 = bz1;
	}

	public boolean contains(BlockArea area) {
		return x0 <= area.x0 && x1 >= area.x1 &&
			z0 <= area.z0 && z1 >= area.z1;
	}
	
	public boolean contains(BlockPosition pos) {
		return (x0+1/32.0) < pos.x && (x1-1/32.0) > pos.x &&
			(z0+1/32.0) < pos.z && (z1-1/32.0) > pos.z;
	}
}

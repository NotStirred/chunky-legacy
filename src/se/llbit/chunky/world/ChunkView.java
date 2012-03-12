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

public class ChunkView {

	public double x0;
	public double z0;
	public double x1;
	public double z1;

	public ChunkView(double wx0, double wz0, double wx1, double wz1) {
		x0 = wx0;
		z0 = wz0;
		x1 = wx1;
		z1 = wz1;
	}
	
	public ChunkView() {
		this(0, 0, 0, 0);
	}

	public boolean isVisible(int x, int z) {
		return Math.floor(x0) <= x && Math.ceil(x1) >= x &&
			Math.floor(z0) <= z && Math.ceil(z1) >= z;
	}

	public void set(double x02, double z02, double x12, double z12) {
		x0 = x02;
		z0 = z02;
		x1 = x12;
		z1 = z12;
	}

	public boolean isVisible(ChunkPosition pos) {
		return Math.floor(x0) <= pos.x && Math.ceil(x1) >= pos.x &&
			Math.floor(z0) <= pos.z && Math.ceil(z1) >= pos.z;
	}

}

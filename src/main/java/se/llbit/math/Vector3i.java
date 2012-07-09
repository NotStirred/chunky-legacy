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
package se.llbit.math;

/**
 * A 3D vector of integers.
 * @author Jesper Öqvist <jesper@llbit.se>
 */
public class Vector3i {
	
	@SuppressWarnings("javadoc")
	public int x, y, z;

	public Vector3i() {
		this(0, 0, 0);
	}
	
	public Vector3i(int i, int j, int k) {
		x = i;
		y = j;
		z = k;
	}

	public final void set(Vector3i o) {
		x = o.x;
		y = o.y;
		z = o.z;
	}
	
	public final void set(int d, int e, int f) {
		x = d;
		y = e;
		z = f;
	}

	public void scale(int i) {
		x *= i;
		y *= i;
		z *= i;
	}
}

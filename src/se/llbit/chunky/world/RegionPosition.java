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

public class RegionPosition {
	
	public int x, z;

	public RegionPosition(int x, int z) {
		this.x = x;
		this.z = z;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o.hashCode() != hashCode())
			return false;
		if (o instanceof RegionPosition) {
			RegionPosition other = (RegionPosition) o;
			return other.x == x && other.z == z;
		}
		return false;
	}

	@Override
	public int hashCode() {
		return new Integer(x+z).hashCode();
	}

	@Override
	public String toString() {
		return "["+x+", "+z+"]";
	}

	public String getMcaName() {
		return String.format("r.%d.%d.mca", x, z);
	}
}

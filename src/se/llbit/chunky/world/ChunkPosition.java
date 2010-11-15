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
 * A chunk position consists of two integer coordinates x and z.
 * 
 * The filename of a chunk is uniquely defined by it's position.
 * 
 * @author Jesper
 *
 */
public class ChunkPosition {
	public int x, z;
	
	public ChunkPosition(int x, int z) {
		this.x = x;
		this.z = z;
	}
	
	@Override
	public boolean equals(Object o) {
		if (o.hashCode() != hashCode())
			return false;
		if (o instanceof ChunkPosition) {
			ChunkPosition other = (ChunkPosition) o;
			return other.x == x && other.z == z;
		}
		return false;
	}

	@Override
	public int hashCode() {
		return new Integer(x+z).hashCode();
	}

	/**
	 * Calculate the position-dependent part of a chunk's filename.
	 * 
	 * @return the position part of the filename for a chunk with the
	 * 		same coordinates this chunk position describes
	 */
	public String getPosPathPart() {
		return "/"+base32(mod64(x))+"/"+base32(mod64(z))+"/c."+base32(x)+"."+base32(z)+".dat";
	}
	
	/**
	 * 
	 * @param x
	 * @return x modulo 64 (positive)
	 */
	private static final int mod64(int x) {
		x %= 64;
		x += 64;
		x %= 64;
		return x;
	}

	private static final String base32(int x) {
		String result = "";
		int t = Math.abs(x);
		do {
			int p = t % 36;
			if (p < 10)
				result = ""+p+result;
			else
				result = ""+(char)('a'+(p-10))+result;
			
			t /= 36;
		} while (t > 0);
		if (x < 0)
			result = "-"+result;
		return result;
	}
}

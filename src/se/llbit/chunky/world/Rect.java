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

public class Rect {
	
	public double x0;
	public double z0;
	public double x1;
	public double z1;
	
	public Rect(double i, double j, double k, double l) {
		x0 = i;
		z0 = j;
		x1 = k;
		z1 = l;
	}

	public boolean contains(Rect area) {
		return x0 <= area.x0 && x1 >= area.x1 &&
			z0 <= area.z0 && z1 >= area.z1;
	}

}

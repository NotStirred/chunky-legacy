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
package se.llbit.chunky.renderer.test;

import se.llbit.chunky.model.Model;
import se.llbit.chunky.world.Texture;
import se.llbit.math.AABB;
import se.llbit.math.DoubleSidedQuad;
import se.llbit.math.Quad;
import se.llbit.math.Ray;
import se.llbit.math.Triangle;
import se.llbit.math.Vector3d;
import se.llbit.math.Vector4d;

/**
 * @author Jesper Öqvist <jesper@llbit.se>
 */
@SuppressWarnings("unused")
public class TestModel {
	
	private AABB[] boxes;
	private Quad[] quads;
	private Triangle[] triangles;

	/**
	 * Set up the model
	 */
	public void setUp() {
		boxes = new AABB[] {
				new AABB(5/16., 11/16., 0, 1/16., 5/16., 11/16.),
				new AABB(2/16., 14/16., 1/16., 3/16., 2/16., 14/16.),
				new AABB(1/16., 15/16., 3/16., 8/16., 1/16., 15/16.),
				new AABB(2/16., 14/16., 8/16., 11/16., 2/16., 14/16.),
				new AABB(3/16., 13/16., 11/16., 13/16., 3/16., 13/16.),
				new AABB(4/16., 12/16., 13/16., 14/16., 4/16., 12/16.),
				new AABB(5/16., 11/16., 14/16., 15/16., 5/16., 11/16.),
				new AABB(6/16., 10/16., 15/16., 16/16., 6/16., 10/16.),
		};
	}
	
	/**
	 * Ray-model intersection
	 * @param ray
	 */
	public void intersect(Ray ray) {
		for (AABB box: boxes) {
			if (box.intersect(ray)) {
				ray.t = ray.tNear;
				Texture.dragonEgg.getColor(ray);
			}
		}
	}

}

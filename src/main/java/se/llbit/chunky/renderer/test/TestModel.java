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

import se.llbit.chunky.model.BrewingStandModel;
import se.llbit.chunky.model.Model;
import se.llbit.chunky.model.SpriteModel;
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
		/*boxes = new AABB[] {
				new AABB(7/16., 9/16., 0, 14/16., 7/16., 9/16.),
				new AABB(9/16., 15/16., 0, 2/16., 5/16., 11/16.),
				new AABB(2/16., 8/16., 0, 2/16., 9/16., 15/16.),
				new AABB(2/16., 8/16., 0, 2/16., 1/16., 7/16.),
		};
		quads = new Quad[] {
			// east
			new DoubleSidedQuad(new Vector3d(9/16., 0, .5), new Vector3d(1, 0, .5),
				new Vector3d(.5, 1, .5), new Vector4d(9/16., 1, 0, 1)),
				
			// southwest 210
			new DoubleSidedQuad(new Vector3d(.46, 0, 9/16.), new Vector3d(.25, 0, .933),
				new Vector3d(.46, 1, 9/16.), new Vector4d(9/16., 1, 0, 1)),
				
			// northwest 330
			new DoubleSidedQuad(new Vector3d(.46, 0, 7/16.), new Vector3d(.25, 0, .067),
				new Vector3d(.46, 1, 7/16.), new Vector4d(9/16., 1, 0, 1)),
		};*/
		boxes = new AABB[] {
			new AABB(6/16., 10/16., 1/16., 9/16., 0, 2/16.)
		};
	}
	
	/**
	 * Ray-model intersection
	 * @param ray
	 */
	public void intersect(Ray ray) {
		/*for (AABB box: boxes) {
			if (box.intersect(ray)) {
				ray.t = ray.tNear;
				if (box == boxes[0]) {
					Texture.brewingStandSide.getColor(ray);
				} else {
					Texture.brewingStandBase.getColor(ray);
				}
			}
		}
		for (Quad quad: quads) {
			if (quad.intersect(ray)) {
				float[] color = Texture.brewingStandSide.getColor(ray.u, ray.v);
				if (color[3] > Ray.EPSILON) {
					ray.t = ray.tNear;
					ray.color.set(color);
				}
			}
		}*/
		for (AABB box: boxes) {
			if (box.intersect(ray)) {
				ray.t = ray.tNear;
				Texture.oakPlanks.getColor(ray);
			}
		}
	}

}

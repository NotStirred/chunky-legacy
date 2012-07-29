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
	private DoubleSidedQuad stem;

	/**
	 * Set up the model
	 */
	public void setUp() {
		boxes = new AABB[] { new AABB(7/16., 15/16., 3/16., 12/16., 7/16., 15/16.) };
		// large
		quads = new Quad[] {
			// front
			new Quad(new Vector3d(4/16., 3/16., 9/16.), new Vector3d(12/16., 3/16., 9/16.),
					new Vector3d(4/16., 12/16., 9/16.), new Vector4d(7/16., 15/16., 3/16., 12/16.)),
			
			// back
			new Quad(new Vector3d(12/16., 3/16., 1/16.), new Vector3d(4/16., 3/16., 1/16.),
					new Vector3d(12/16., 12/16., 1/16.), new Vector4d(15/16., 7/16., 3/16., 12/16.)),

			// left
			new Quad(new Vector3d(4/16., 3/16., 1/16.), new Vector3d(4/16., 3/16., 9/16.),
					new Vector3d(4/16., 12/16., 1/16.), new Vector4d(7/16., 15/16., 3/16., 12/16.)),

			// right
			new Quad(new Vector3d(12/16., 3/16., 9/16.), new Vector3d(12/16., 3/16., 1/16.),
					new Vector3d(12/16., 12/16., 9/16.), new Vector4d(15/16., 7/16., 3/16., 12/16.)),

			// top
			new Quad(new Vector3d(12/16., 12/16., 1/16.), new Vector3d(4/16., 12/16., 1/16.),
					new Vector3d(12/16., 12/16., 9/16.), new Vector4d(7/16., 0, 1, 9/16.)),
			
			// bottom
			new Quad(new Vector3d(4/16., 3/16., 1/16.), new Vector3d(12/16., 3/16., 1/16.),
					new Vector3d(4/16., 3/16., 9/16.), new Vector4d(0, 7/16., 1, 9/16.)),
		};
		// medium
		quads = new Quad[] {
			// front
			new Quad(new Vector3d(5/16., 5/16., 7/16.), new Vector3d(11/16., 5/16., 7/16.),
					new Vector3d(5/16., 12/16., 7/16.), new Vector4d(9/16., 15/16., 5/16., 12/16.)),
			
			// back
			new Quad(new Vector3d(11/16., 5/16., 1/16.), new Vector3d(5/16., 5/16., 1/16.),
					new Vector3d(11/16., 12/16., 1/16.), new Vector4d(15/16., 9/16., 5/16., 12/16.)),

			// left
			new Quad(new Vector3d(5/16., 5/16., 1/16.), new Vector3d(5/16., 5/16., 7/16.),
					new Vector3d(5/16., 12/16., 1/16.), new Vector4d(9/16., 15/16., 5/16., 12/16.)),

			// right
			new Quad(new Vector3d(11/16., 5/16., 7/16.), new Vector3d(11/16., 5/16., 1/16.),
					new Vector3d(11/16., 12/16., 7/16.), new Vector4d(15/16., 9/16., 5/16., 12/16.)),

			// top
			new Quad(new Vector3d(11/16., 12/16., 1/16.), new Vector3d(5/16., 12/16., 1/16.),
					new Vector3d(11/16., 12/16., 7/16.), new Vector4d(6/16., 0, 1, 10/16.)),
			
			// bottom
			new Quad(new Vector3d(5/16., 5/16., 1/16.), new Vector3d(11/16., 5/16., 1/16.),
					new Vector3d(5/16., 5/16., 7/16.), new Vector4d(0, 6/16., 1, 10/16.)),
		};
		// small
		quads = new Quad[] {
			// front
			new Quad(new Vector3d(6/16., 7/16., 5/16.), new Vector3d(10/16., 7/16., 5/16.),
					new Vector3d(6/16., 12/16., 5/16.), new Vector4d(11/16., 15/16., 7/16., 12/16.)),
			
			// back
			new Quad(new Vector3d(10/16., 7/16., 1/16.), new Vector3d(6/16., 7/16., 1/16.),
					new Vector3d(10/16., 12/16., 1/16.), new Vector4d(15/16., 11/16., 7/16., 12/16.)),

			// left
			new Quad(new Vector3d(6/16., 7/16., 1/16.), new Vector3d(6/16., 7/16., 5/16.),
					new Vector3d(6/16., 12/16., 1/16.), new Vector4d(11/16., 15/16., 7/16., 12/16.)),

			// right
			new Quad(new Vector3d(10/16., 7/16., 5/16.), new Vector3d(10/16., 7/16., 1/16.),
					new Vector3d(10/16., 12/16., 5/16.), new Vector4d(15/16., 11/16., 7/16., 12/16.)),

			// top
			new Quad(new Vector3d(10/16., 12/16., 1/16.), new Vector3d(6/16., 12/16., 1/16.),
					new Vector3d(10/16., 12/16., 5/16.), new Vector4d(4/16., 0, 1, 12/16.)),
			
			// bottom
			new Quad(new Vector3d(6/16., 7/16., 1/16.), new Vector3d(10/16., 7/16., 1/16.),
					new Vector3d(6/16., 7/16., 5/16.), new Vector4d(0, 4/16., 1, 12/16.)),
		};
		quads = Model.rotateY(quads);
		stem = new DoubleSidedQuad(new Vector3d(.5, 12/16., .5), new Vector3d(.5, 12/16., 0),
				new Vector3d(.5, 1, .5), new Vector4d(.5, 1, 12/16., 1));
	}
	
	/**
	 * Ray-model intersection
	 * @param ray
	 */
	public void intersect(Ray ray) {
		for (int i = 0; i < quads.length; ++i) {
			if (quads[i].intersect(ray)) {
				ray.t = ray.tNear;
				Texture.cocoaPlantSmall.getColor(ray);
			}
		}
		if (stem.intersect(ray)) {
			float[] color = Texture.cocoaPlantSmall.getColor(ray.u, ray.v);
			if (color[3] > Ray.EPSILON) {
				ray.t = ray.tNear;
				Texture.cocoaPlantLarge.getColor(ray);
			}
		}
	}

}

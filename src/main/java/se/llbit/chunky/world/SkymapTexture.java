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

import java.awt.image.BufferedImage;

import se.llbit.chunky.renderer.Scene;
import se.llbit.math.Color;

public class SkymapTexture extends Texture {

	public SkymapTexture(BufferedImage image) {
		super(image);
	}

	@Override
	public void setTexture(BufferedImage image) {
		// gamma correct the texture
		avgColorLinear = new float[] { 0, 0, 0, 0 };
		
		width = image.getWidth();
		height = image.getHeight();
		linear = new float[width*height][4];
		for (int y = 0; y < height; ++y) {
			for (int x = 0; x < width; ++x) {
				int index =  width*y + x;
				Color.getRGBAComponents(image.getRGB(x, y), linear[index]);
				linear[index][0] = (float) Math.pow(linear[index][0], Scene.DEFAULT_GAMMA);
				linear[index][1] = (float) Math.pow(linear[index][1], Scene.DEFAULT_GAMMA);
				linear[index][2] = (float) Math.pow(linear[index][2], Scene.DEFAULT_GAMMA);
				avgColorLinear[0] += linear[index][3] * linear[index][0];
				avgColorLinear[1] += linear[index][3] * linear[index][1];
				avgColorLinear[2] += linear[index][3] * linear[index][2];
				avgColorLinear[3] += linear[index][3];
			}
		}
		
		avgColorLinear[0] /= width*height;
		avgColorLinear[1] /= width*height;
		avgColorLinear[2] /= width*height;
		avgColorLinear[3] /= width*height;
		
		avgColor = Color.getRGBA(Math.pow(avgColorLinear[0], 1/Scene.DEFAULT_GAMMA),
				Math.pow(avgColorLinear[1], 1/Scene.DEFAULT_GAMMA),
				Math.pow(avgColorLinear[2], 1/Scene.DEFAULT_GAMMA), avgColorLinear[3]);
	}

	@Override
	public int getColorWrapped(int u, int v) {
		// TODO Auto-generated method stub
		return super.getColorWrapped(u, v);
	}

	@Override
	public BufferedImage getImage() {
		// TODO Auto-generated method stub
		return super.getImage();
	}
	
	
}

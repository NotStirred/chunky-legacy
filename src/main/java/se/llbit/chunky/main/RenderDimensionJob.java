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
package se.llbit.chunky.main;

import java.io.File;

import se.llbit.chunky.ui.ProgressPanel;
import se.llbit.chunky.world.World;

public class RenderDimensionJob extends Thread {
	
	@SuppressWarnings("unused")
	private World world;
	@SuppressWarnings("unused")
	private File targetFile;
	private ProgressPanel progress;

	public RenderDimensionJob(World world, File file,
			ProgressPanel progress) {
	    super("Render Dimension Job");
		
		this.world = world;
		this.targetFile = file;
		this.progress = progress;
	}

	public void run() {
		if (progress.tryStartJob()) {
			/*try {
	            world.renderPng(targetFile, progress);
	        } catch (InterruptedException e) {
	            // TODO Auto-generated catch block
	            e.printStackTrace();
	        }*/
			progress.finishJob();
		}
	}

}

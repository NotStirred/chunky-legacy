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
package se.llbit.chunky.main;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import se.llbit.chunky.world.World;

public class ZipExportJob extends Thread {
	
	private World world;
	private File targetFile;
	private ProgressPanel progress;

	public ZipExportJob(World world, File target, ProgressPanel progress) {
		this.world = world;
		this.targetFile = target;
		this.progress = progress;
	}

	public void run() {
		try {
			world.exportZip(targetFile, progress);
		} catch (FileNotFoundException e) {
			// FIXME
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}

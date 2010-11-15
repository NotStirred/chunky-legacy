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
 * The World Loader should perhaps be called the Chunk Loader.
 * This class continually listens on the loadQueue of a World class and
 * loads chunks one at a time as they are put on the loadQueue.
 * 
 * TODO: Split loading (filesystem) and parsing of Chunks to different threads!
 * 
 * @author Jesper
 *
 */
public class WorldLoader extends Thread {

	private World world;
	private String worldPath;

	public WorldLoader(World world, String path) {
		this.world = world;
		worldPath = path;
	}
	
	public void run() {
		try {
			while (!isInterrupted()) {
				Chunk next = world.getNextFromLoadQueue();
				next.loadLayer(world.getCurrentLayer(), worldPath, world.quadtree());
				world.setUpdated();
			}
		} catch (InterruptedException e) {
		} finally {
		}
	}

}

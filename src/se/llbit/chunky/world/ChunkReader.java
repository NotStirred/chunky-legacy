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
package se.llbit.chunky.world;

/**
 * This class continually listens on the readQueue of a World class and
 * reads chunks one at a time as they are put on the readQueue.
 * After each chunk has been read in from the filesystem they are placed
 * on the parseQueue in the World class, to be parsed by ChunkParser.
 * 
 * @author Jesper
 *
 */
public class ChunkReader extends Thread {

	private World world;

	public ChunkReader(World world) {
		this.world = world;
	}
	
	public void run() {
		try {
			while (!isInterrupted()) {
				Chunk next = world.getNextFromReadQueue();
				next.readLayer(world.getDataDirectory());
				world.addToParseQueue(next);
				world.addBuffered(next);
			}
		} catch (InterruptedException e) {
		} finally {
		}
	}

}

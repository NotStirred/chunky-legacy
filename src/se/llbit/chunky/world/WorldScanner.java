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

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import se.llbit.util.Base36;

public class WorldScanner extends Thread {

	private String path;
	private World world;
	
	private static Pattern chunkPattern = Pattern.compile("c\\.([^\\.]+)\\.([^\\.]+)\\.dat");

	public WorldScanner(World world, String path) {
		this.world = world;
		this.path = path;
	}
	
	public void run() {
		findExistingChunks();
	}
	
	private void findExistingChunks() {
		File worldDirectory = new File(path);
		for (String child : worldDirectory.list()) {
			File childFile = new File(path, child);
			if (childFile.isDirectory() && isValidChunkDir(childFile)) {
				for (String child2 : childFile.list()) {
					File childFile2 = new File(childFile, child2);
					if (childFile2.isDirectory() && isValidChunkDir(childFile2))
						scanDirectory(childFile2);
				}
			}
		}
	}

	private void scanDirectory(File directory) {
		for (String child : directory.list()) {
			try {
				Matcher matcher = chunkPattern.matcher(child);
				if (matcher.matches()) {
					String group1 = matcher.group(1);
					String group2 = matcher.group(2);
					if (group1 != null && group2 != null &&
							Base36.validate(group1) && Base36.validate(group2)) {
						ChunkPosition pos = new ChunkPosition(Base36.decode(group1), Base36.decode(group2));
						world.addExistingChunk(pos);
					}
				}
			} catch (IllegalStateException e) {
				// no match found - ignore file
			}
		}
	}
	
	private boolean isValidChunkDir(File childFile) {
		String name = childFile.getName();
		if (!Base36.validate(name))
			return false;
		int value = Base36.decode(name);
		return value >= 0 && value < 64;
	}
}

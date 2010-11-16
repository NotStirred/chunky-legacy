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
package se.llbit.resources;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

import javax.imageio.ImageIO;

/**
 * Singleton class to take care of loading images.
 * 
 * @author Jesper
 *
 */
public class ImageLoader {
	
	public static ImageLoader instance = new ImageLoader();
	
	private ImageLoader() {
	}
	
	private HashMap<String, BufferedImage> map = new HashMap<String, BufferedImage>();

	/**
	 * Fetch the image corresponding a the given key. If no image is
	 * associated with the given key, attempt to load the image with the same filename.
	 * 
	 * @param key
	 * @return
	 */
	public synchronized BufferedImage get(String key) {
		if (!map.containsKey(key)) {
			loadImage(key);
		}
		return map.get(key);
	}
	
	/**
	 * Associate an image with a given key value.
	 * 
	 * @param key
	 * @param image
	 */
	public synchronized void set(String key, BufferedImage image) {
		if (!map.containsKey(key)) {
			map.put(key, image);
		}
	}

	/**
	 * Attempt to load an image with filename equal to the given key.
	 * 
	 * @param key
	 */
	private synchronized void loadImage(String key) {
		ClassLoader cl = ImageLoader.class.getClassLoader();
		URL url = cl.getResource(key);
		if (url == null) {
			// TODO: handle errors more gracefully!
			System.err.println("Could not find image file: \""+key+"\"");
			System.exit(1);
		}
		try {
			map.put(key, ImageIO.read(url));
		} catch (IOException e) {
			// TODO: handle errors more gracefully!
			e.printStackTrace();
			System.exit(1);
		}
	}
	
	

}

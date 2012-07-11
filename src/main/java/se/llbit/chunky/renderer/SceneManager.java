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
package se.llbit.chunky.renderer;

import java.io.File;
import java.io.IOException;

import org.apache.log4j.Logger;

import se.llbit.chunky.renderer.ui.RenderControls;

/**
 * Scene manager that loads and saves scenes upon request.
 * @author Jesper Öqvist <jesper@llbit.se>
 */
public class SceneManager extends Thread {
	
	private static final Logger logger =
			Logger.getLogger(SceneManager.class);
	
	private final RenderManager controller;
	private final File sceneDir;
	private String sceneName = "";
	private boolean load;
	private RenderControls controls;
	
	/**
	 * Create new scene manager
	 * @param controls
	 * @param controller
	 * @param sceneDir 
	 */
	public SceneManager(RenderControls controls, RenderManager controller,
			File sceneDir) {
		
		super("Scene Manager");
		
		this.controller = controller;
		this.controls = controls;
		this.sceneDir = sceneDir;
	}
	
	public void run() {
		try {
			while (!isInterrupted()) {
				synchronized (this) {
					while (sceneName.isEmpty())
						wait();
					String scene = sceneName;
					sceneName = "";
					if (load) {
						try {
							controller.loadScene(controls, new File(sceneDir, scene + ".cvf"));
						} catch (IOException e) {
							logger.warn("Could not load scene.\n" +
									"Reason: " + e.getMessage());
						} catch (SceneLoadingError e) {
							logger.warn("Could not open scene description.\n" +
									"Reason: " + e.getMessage());
						} catch (InterruptedException e) {
							logger.warn("Scene loading was interrupted.");
						}
					} else {
						try {
							controller.saveScene(new File(sceneDir, scene + ".cvf"));
							controls.sceneSaved();
						} catch (IOException e1) {
							logger.warn("Could not save scene.\n" +
									"Reason: " + e1.getMessage());
						} catch (InterruptedException e1) {
							logger.warn("Scene saving was interrupted.");
						}
					}
				}
			}
		} catch (InterruptedException e) {
		}
	}
	
	/**
	 * Load the given scene
	 * @param name The name of the scene to load
	 */
	public synchronized void loadScene(String name) {
		sceneName = name;
		load = true;
		notify();
	}
	
	/**
	 * Save the current scene with the given name
	 * @param name The name to save the scene with
	 */
	public synchronized void saveScene(String name) {
		sceneName = name;
		load = false;
		notify();
	}

}

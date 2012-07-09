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
package se.llbit.chunky.renderer.ui;

import se.llbit.chunky.renderer.RenderManager;

/**
 * A listener that listens to changes to the status text of a render
 * manager.
 * @author Jesper Öqvist <jesper@llbit.se>
 */
public class RenderStatusListener extends Thread {

	private RenderManager renderManager;
	private RenderControls renderControls;

	/**
	 * Create new status listener
	 * @param renderController
	 * @param renderTools
	 */
	public RenderStatusListener(RenderManager renderController,
			RenderControls renderTools) {
		
		super("Render Status Listener");
		
		this.renderManager = renderController;
		this.renderControls = renderTools;
	}
	
	public void run() {
		try {
			while (!isInterrupted()) {
				renderControls.setStatusText(renderManager.getStatusText());
			}
		} catch (InterruptedException e) {
			// okay, just terminate
		}
	}

}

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

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import se.llbit.chunky.main.ProgressPanel;
import se.llbit.chunky.main.RenderBuffer;
import se.llbit.resources.ImageLoader;

public class WorldRenderer {

	private static final int DEFAULT_LAYER = 63;

	private Set<ChunkPosition> selected = new HashSet<ChunkPosition>();
	private int currentLayer = DEFAULT_LAYER;
	private Image face;
	private Image clock;
	public static Image load;
	private Image transparentFace;
	private boolean highlightEnabled;
	private Block hlBlock = Block.DIAMONDORE;
	private Color hlColor = Color.red;
	
	private ChunkView view = new ChunkView(0, 0, 0, 0);
	private boolean mapUpdated = false;
	
	public WorldRenderer() {
		loadBitmaps();
	}

	private void renderEmpty(Graphics g, int width, int height) {
		g.setColor(Color.white);
		g.fillRect(0, 0, width, height);
		g.setFont(new Font("Sans serif", Font.BOLD, 11)); //$NON-NLS-1$
		g.setColor(Color.black);
		g.drawString(Messages.getString("World.no_world_selected"), 20, 20); //$NON-NLS-1$
	}

	public void renderMinimap(World world, RenderBuffer rbuff) {
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();
		Graphics g = rbuff.getGraphics();

		if (world.isNullWorld()) {
			renderEmpty(g, width, height);
			return;
		}
		
		g.setColor(Color.white);
		g.fillRect(0, 0, width, height);

		int x0 = (int) Math.floor(rbuff.getX0());
		int cz = (int) Math.floor(rbuff.getZ0()) + width;
		for (int x = 0; x < width; x++, cz--) {
			int cx = x0;
			for (int y = 0; y < height; y++, cx++) {
				if (world.minimap().get(cx, cz) == 1)
					rbuff.setRGB(x, y, 0xFF0000FF);
			}
		}
	}

	public void render(World world, RenderBuffer rbuff, Chunk.Renderer renderer) {
		
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();
		
		Set<ChunkPosition> visible = getVisibleChunks(rbuff.getView());
		Collection<ChunkPosition> updated = world.updated();

		Graphics g = rbuff.getGraphics();
		if (world.isNullWorld()) {
			renderEmpty(g, width, height);
			return;
		}

		List<ChunkPosition> renderedChunks = new LinkedList<ChunkPosition>();
		for (ChunkPosition pos: visible) {
			
			if (updated.contains(pos) || !rbuff.isBuffered(pos)) {
				
				Chunk chunk = world.getChunk(pos);
				renderer.render(chunk, rbuff, pos.x, pos.z);
				if (highlightEnabled && renderer == Chunk.layerRenderer)
					chunk.renderHighlight(rbuff, pos.x, pos.z, hlBlock, hlColor);
				renderedChunks.add(pos);
				rbuff.setBuffered(pos);
			}
		}
	}
	
	public void renderHUD(World world, Graphics g, RenderBuffer rbuff,
			Chunk.Renderer renderer, boolean loadIndicator) {
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();
		int scale = rbuff.getScale()/16;
		double x0 = rbuff.getX0();
		double z0 = rbuff.getZ0();
		
		Set<ChunkPosition> visible = getVisibleChunks(rbuff.getView());
		
		int w = 16 * scale;
		int ix0 = (int) (w * x0);
		int iz0 = (int) (w * z0);
		
		for (ChunkPosition pos: visible) {
			if (selected.contains(pos))
				Layer.renderSelection(g, pos.x * w - ix0, pos.z * w - iz0,
						width, height, scale);
		}
		
		if (loadIndicator && world.loadingChunks()) {
			g.drawImage(clock, width-32, 0, 32, 32, null);
		}
		
		if (world.hasPlayerLoc()) {
			renderPlayer(world, g, w * x0, w * z0, width, height, scale,
					renderer == Chunk.surfaceRenderer || world.playerLocY() == getCurrentLayer());
		}
	}

	private void loadBitmaps() {

		face = ImageLoader.instance.get(Messages.getString("World.9")); //$NON-NLS-1$
		transparentFace = ImageLoader.instance.get(Messages.getString("World.10")); //$NON-NLS-1$
		clock = ImageLoader.instance.get(Messages.getString("World.11")); //$NON-NLS-1$
		load = ImageLoader.instance.get(Messages.getString("World.12")); //$NON-NLS-1$
	}

	public synchronized Set<ChunkPosition> getVisibleChunks(ChunkView cv) {
		Set<ChunkPosition> visible = new HashSet<ChunkPosition>();
		for (int cx = (int) Math.floor(cv.x0); cx <= (int) Math.ceil(cv.x1); cx++) {
			for (int cz = (int) Math.floor(cv.z0); cz <= (int) Math.ceil(cv.z1); cz++) {
				visible.add(new ChunkPosition(cx, cz));
			}
		}
		return visible;
	}
	
	public synchronized void setView(World world, ChunkView cv) {
		view = cv;
		if (world != null) {
			Set<ChunkPosition> visible = getVisibleChunks(view);
			world.updateChunks(visible);
		}
	}

	public synchronized int getCurrentLayer() {
		return currentLayer;
	}

	private void renderPlayer(World world, Graphics g, double x0, double z0, int width,
			int height, int scale, boolean sameLayer) {
		int ppx = (int) (width - ((world.playerPosZ() + 0.5) * scale - z0));
		int ppy = (int) ((world.playerPosX() - 0.5) * scale - x0);
		int pw = Math.max(8, Math.min(16, scale * 2));
		ppx = Math.min(width-pw, Math.max(0, ppx));
		ppy = Math.min(height-pw, Math.max(0, ppy));
		
		if (sameLayer)
			g.drawImage(face, ppx, ppy, ppx + pw, ppy + pw, 0, 0, 8, 8, null);
		else
			g.drawImage(transparentFace, ppx, ppy, ppx + pw, ppy + pw, 0, 0, 8, 8, null);
	}

	/**
	 * Toggle the selected status of the chunk at the given coordinates.
	 * 
	 * @param cx
	 * @param cz
	 */
	public synchronized void selectChunk(World world, int cx, int cz) {
		ChunkPosition pos = new ChunkPosition(cx, cz);
		if (selected.contains(pos)) {
			selected.remove(pos);
			world.setUpdated(pos);
		} else if (!world.getChunk(pos).isNullChunk()) {
			selected.add(pos);
			world.setUpdated(pos);
		}
	}

	/**
	 * Delete the selected chunks and display a progress
	 * dialog which indicates the job progress.
	 * 
	 * @param parentFrame the parent frame for the progress dialog
	 */
	public synchronized void deleteSelected(World world, ProgressPanel progress) {
		if (!selected.isEmpty() && !progress.isBusy()) {
			DeleteChunksJob job = new DeleteChunksJob(world, selected, progress);
			job.start();
		}
	}

	public synchronized int numSelectedChunks() {
		return selected.size();
	}
	
	public synchronized void selectChunks(World world, int cx0, int cz0, int cx1, int cz1) {
		for (int cx = cx0; cx <= cx1; ++cx) {
			for (int cz = cz0; cz <= cz1; ++cz) {
				ChunkPosition pos = new ChunkPosition(cx, cz);
				if (!selected.contains(pos) && !world.getChunk(pos).isNullChunk()) {
					selected.add(pos);
					world.setUpdated(pos);
				}
			}
		}
	}

	public void clearSelected(World world) {
		if (!selected.isEmpty()) {
			for (ChunkPosition pos: selected) {
				world.setUpdated(pos);
			}
			selected.clear();
		}
	}

	/**
	 * @return a copy of the selection set
	 */
	public synchronized Set<ChunkPosition> getSelection() {
		return new HashSet<ChunkPosition>(selected);
	}

	public synchronized void setHighlightEnabled(boolean value) {
		highlightEnabled = value;
	}

	public synchronized void setHighlightID(Block bt) {
		hlBlock = bt;
	}

	public synchronized void setHighlightColor(Color newColor) {
		hlColor = newColor;
	}
	
	public synchronized boolean isHighlightEnabled() {
		return highlightEnabled;
	}

	public synchronized Block getHighlightBlock() {
		return hlBlock;
	}

	public synchronized Color getHighlightColor() {
		return hlColor;
	}

	public synchronized void selectAll(World world) {
		selected.addAll(world.chunkPositions());
	}

	public synchronized void invertSelection(World world) {
		Set<ChunkPosition> prev = selected;
		selected = new HashSet<ChunkPosition>();
		for (ChunkPosition pos : world.chunkPositions()) {
			if (!prev.contains(pos))
				selected.add(pos);
		}
	}
	
	public ChunkView getView() {
		return view;
	}

	public synchronized boolean mapUpdated() {
		boolean res = mapUpdated;
		mapUpdated = false;
		return res;
	}
}

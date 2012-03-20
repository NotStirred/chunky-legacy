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
import java.util.LinkedList;
import java.util.List;

import se.llbit.chunky.main.RenderBuffer;
import se.llbit.resources.ImageLoader;

public class WorldRenderer {

	private static final int DEFAULT_LAYER = 63;

	private int currentLayer = DEFAULT_LAYER;
	private Image face;
	private Image clock;
	public static Image load;
	public static Image emptyLayer;
	private Image transparentFace;
	private boolean highlightEnabled;
	private Block hlBlock = Block.DIAMONDORE;
	private Color hlColor = Color.red;
	
	private boolean mapUpdated = false;

    private ChunkUpdateTracker updateTracker;
	
	public WorldRenderer(ChunkUpdateTracker updateTracker) {
		loadBitmaps();
		this.updateTracker = updateTracker;
	}

	private void renderEmpty(Graphics g, int width, int height) {
		g.setColor(Color.white);
		g.fillRect(0, 0, width, height);
		g.setFont(new Font("Sans serif", Font.BOLD, 11)); //$NON-NLS-1$
	}

	public void renderMinimap(World world, RenderBuffer rbuff) {
		int width = rbuff.getInnerWidth();
		int height = rbuff.getInnerHeight();
		Graphics g = rbuff.getGraphics();

		if (world.isNullWorld()) {
			renderEmpty(g, width, height);
			return;
		}
		
		g.setColor(Color.white);
		g.fillRect(0, 0, width, height);

		int x0 = rbuff.getX0();
		int cz = rbuff.getZ0() + width;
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
		
		Collection<List<ChunkPosition>> visible = rbuff.getView().visibleChunks();
		Collection<ChunkPosition> updated = updateTracker.pollUpdatedChunks();

		Graphics g = rbuff.getGraphics();
		if (world.isNullWorld()) {
			renderEmpty(g, width, height);
			return;
		}

		List<ChunkPosition> renderedChunks = new LinkedList<ChunkPosition>();
		for (List<ChunkPosition> sublist : visible) {

			for (ChunkPosition pos : sublist) {
				
				if (updated.contains(pos) || !rbuff.isBuffered(pos)) {
					
					Chunk chunk = world.getChunk(pos);
					renderer.render(chunk, rbuff, pos.x, pos.z);
					if (highlightEnabled)
						chunk.renderHighlight(rbuff, pos.x, pos.z, hlBlock, hlColor);
					renderedChunks.add(pos);
					rbuff.setBuffered(pos);
				}
			}
		}
	}
	
	public void renderHUD(World world, ChunkSelectionTracker selection, Graphics g, RenderBuffer rbuff,
			Chunk.Renderer renderer, boolean loadIndicator) {
		int width = rbuff.getInnerWidth();
		int height = rbuff.getInnerHeight();
		int scale = rbuff.getScale()/16;
		ChunkView view = rbuff.getView();
		
		Collection<List<ChunkPosition>> visible = rbuff.getView().visibleChunks();
		
		int w = 16 * scale;
		int ix0 = (int) Math.round(w * view.x0);
		int iz0 = (int) Math.round(w * view.z0);
		
		for (List<ChunkPosition> sublist : visible) {
			for (ChunkPosition pos : sublist) {
				
				if (selection.isSelected(pos))
					Layer.renderSelection(g, pos.x * w - ix0, pos.z * w - iz0,
							width, height, scale);
			}
		}
		
		if (loadIndicator && world.loadingChunks()) {
			g.drawImage(clock, width-32, 0, 32, 32, null);
		}
		
		if (world.hasPlayerLoc()) {
			renderPlayer(world, g, view, rbuff.getInnerWidth(), rbuff.getInnerHeight(), scale,
					renderer == Chunk.surfaceRenderer || world.playerLocY() == getCurrentLayer());
		}
	}

	private void loadBitmaps() {

		face = ImageLoader.instance.get(Messages.getString("World.9")); //$NON-NLS-1$
		transparentFace = ImageLoader.instance.get(Messages.getString("World.10")); //$NON-NLS-1$
		clock = ImageLoader.instance.get(Messages.getString("World.11")); //$NON-NLS-1$
		load = ImageLoader.instance.get(Messages.getString("World.12")); //$NON-NLS-1$
		emptyLayer = ImageLoader.instance.get("empty-layer.png");
	}

	public synchronized int getCurrentLayer() {
		return currentLayer;
	}

	private void renderPlayer(World world, Graphics g, ChunkView view, int width,
			int height, int scale, boolean sameLayer) {
		int ppx = (int) Math.round(width - (((world.playerPosZ() + 0.5) - view.z0 * 16) * scale));
		int ppy = (int) Math.round(((world.playerPosX() - 0.5) - view.x0 * 16) * scale);
		int pw = Math.max(8, Math.min(16, scale * 2));
		ppx = Math.min(width-pw, Math.max(0, ppx));
		ppy = Math.min(height-pw, Math.max(0, ppy));
		
		if (sameLayer)
			g.drawImage(face, ppx, ppy, ppx + pw, ppy + pw, 0, 0, 8, 8, null);
		else
			g.drawImage(transparentFace, ppx, ppy, ppx + pw, ppy + pw, 0, 0, 8, 8, null);
		g.setColor(Color.red);
	}

	public synchronized void setHighlightEnabled(boolean value) {
		highlightEnabled = value;
	}

	public synchronized void highlightBlock(Block bt) {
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
	
	public synchronized boolean mapUpdated() {
		boolean res = mapUpdated;
		mapUpdated = false;
		return res;
	}
}

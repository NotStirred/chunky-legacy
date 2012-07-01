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
package se.llbit.chunky.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.io.File;
import java.util.Collection;

import javax.swing.JPanel;

import se.llbit.chunky.main.Chunky;
import se.llbit.chunky.main.RenderBuffer;
import se.llbit.chunky.world.ChunkPosition;
import se.llbit.chunky.world.ChunkView;
import se.llbit.chunky.world.World;
import se.llbit.chunky.world.listeners.ChunkUpdateListener;

/**
 * UI component that draws a 2D Minecraft map.
 * 
 * @author Jesper Öqvist <jesper@llbit.se>
 */
@SuppressWarnings("serial")
public class ChunkMap extends JPanel implements ChunkUpdateListener {

	private static final double ORIGIN_X = 0.5;
	private static final double ORIGIN_Z = 0.5;
	private double x0 = ORIGIN_X;
	private double z0 = ORIGIN_Z;
	
	public static final int BLOCK_SCALE_MIN = 0;
	public static final int BLOCK_SCALE_MAX = 32;
	public static final int DEFAULT_BLOCK_SCALE = 4;
	private int chunkScale = DEFAULT_BLOCK_SCALE*16;
	
	private Chunky chunky;
	private boolean selectRect = false;
	private int rx;
	private int ry;
	private int rw;
	private int rh;
	
	private RenderBuffer renderBuffer;

	public class MapMouseListener implements MouseListener,
			MouseMotionListener, MouseWheelListener {

		private int ox = 0;
		private int oy = 0;
		private boolean dragging = false;

		public MapMouseListener() {
		}

		private void setOrigin(MouseEvent e) {
			ox = e.getX();
			oy = e.getY();
		}

		private void onDrag(MouseEvent e) {
			int dx = ox - e.getX();
			int dy = oy - e.getY();

			if (dx == 0 && dy == 0)
				return;

			if (selectRect || !dragging && chunky.getShiftModifier()) {
				setSelectionRect(ox, oy, -dx, -dy);
				chunky.setView(getView());
				repaint();
			} else {
				if (!dragging && Math.abs(dx) < 5 && Math.abs(dy) < 5)
					return;
				dragging = true;
				setOrigin(e);
				moveView(dx / (double) chunkScale,
						dy / (double) chunkScale);
			}
		}

		@Override
		public void mouseClicked(MouseEvent e) {
		}

		@Override
		public void mouseEntered(MouseEvent e) {
		}

		@Override
		public void mouseExited(MouseEvent e) {
		}

		@Override
		public void mousePressed(MouseEvent e) {
			if (e.getButton() == MouseEvent.BUTTON3)
				chunky.open3DView();
			else
				setOrigin(e);
		}

		@Override
		public void mouseReleased(MouseEvent e) {
			if (e.getButton() == MouseEvent.BUTTON3)
				return;

			if (!selectRect) {
				if (!dragging) {
					int x = e.getX();
					int y = e.getY();
					int cx = (int) Math.floor(x0 + (x - getWidth()/2) / (double) chunkScale);
					int cz = (int) Math.floor(z0 + (y - getHeight()/2) / (double) chunkScale);
					chunky.selectChunk(e.getX(), e.getY());
					renderBuffer.updateChunk(cx, cz);
				}

			} else {
				selectWithinRect();
				clearSelectionRect();
			}
			dragging = false;
		}

		@Override
		public void mouseDragged(MouseEvent e) {
			onDrag(e);
		}

		@Override
		public void mouseMoved(MouseEvent e) {
		}

		@Override
		public void mouseWheelMoved(MouseWheelEvent e) {
			int diff = e.getWheelRotation();

			if (!chunky.getCtrlModifier()) {
				chunky.setLayer(chunky.getLayer() + diff);
			} else {
				chunky.setScale(getScale() - diff);
			}
		}
	}

	public ChunkMap(final Chunky chunky) {
		this.chunky = chunky;

		setMinimumSize(new Dimension(10, 10));
		setPreferredSize(new Dimension(800, 600));
		setBackground(Color.white);
		setIgnoreRepaint(false);

		MapMouseListener listener = new MapMouseListener();
		addMouseListener(listener);
		addMouseMotionListener(listener);
		addMouseWheelListener(listener);
		addComponentListener(new ComponentListener() {
			@Override
			public void componentShown(ComponentEvent e) {
			}
			@Override
			public void componentResized(ComponentEvent e) {
				chunky.setView(getView());
				repaint();
			}
			@Override
			public void componentMoved(ComponentEvent e) {
			}
			@Override
			public void componentHidden(ComponentEvent e) {
			}
		});
		
		renderBuffer = new RenderBuffer(getView());
	}

	/**
	 * Redraw the map view.
	 */
	public synchronized void paintComponent(Graphics g) {

		super.paintComponent(g);

		g.setColor(java.awt.Color.red);
		g.drawRect(0, 0, 100, 100);

		World world = chunky.getWorld();
		
		ChunkView view = getView();
		renderBuffer.setView(view, chunky.getChunkRenderer(),
				world.currentLayer());
		chunky.getWorldRenderer().render(world, renderBuffer,
						chunky.getChunkRenderer(), chunky.getChunkSelection());
		g.clearRect(0, 0, view.width, view.height);
		renderBuffer.renderBuffered(g);
		chunky.getWorldRenderer().renderHUD(world,
				chunky.getChunkSelection(), g, renderBuffer,
				chunky.getChunkRenderer(), true);
		drawSelectionRect(g);
		refreshMinimap();
	}
	
	public void refreshMinimap() {
		chunky.getMinimap().refresh(chunky.getWorldRenderer(), chunky.getWorld(),
				x0, z0,
				renderBuffer.getView(), chunky.getChunkSelection());
	}
	
	protected void setSelectionRect(int ox, int oy, int dx, int dy) {
		rx = Math.min(ox, ox+dx);
		ry = Math.min(oy, oy+dy);
		rw = Math.abs(dx);
		rh = Math.abs(dy);
		selectRect = true;
	}
	
	protected synchronized void selectWithinRect() {
		if (selectRect) {
			int width = getWidth();
			int height = getHeight();
			int cx0 = (int) Math.floor(x0 + (rx - width/2) / (double) chunkScale);
			int cz0 = (int) Math.floor(z0 + (ry - height/2) / (double) chunkScale);
			int cx1 = (int) Math.floor(x0 + (rx - width/2 + rw) / (double) chunkScale);
			int cz1 = (int) Math.floor(z0 + (ry - height/2 + rh) / (double) chunkScale);
			
			chunky.selectChunks(cx0, cx1, cz0, cz1);
			renderBuffer.updateChunks(cx0, cx1, cz0, cz1);
		}
	}

	protected void clearSelectionRect() {
		if (selectRect) {
			selectRect = false;
			repaint();
		}
	}
	
	public synchronized ChunkView getView() {
		int width = getWidth();
		int height = getHeight();
		double mw = width / (2. * chunkScale);
		double mh = height / (2. * chunkScale);
		return new ChunkView(x0 - mw, x0 + mw, z0 - mh, z0 + mh,
				width, height, chunkScale);
	}
	
	/**
	 * Move the map view
	 * @param dx
	 * @param dz
	 */
	public synchronized void moveView(double dx, double dz) {
		x0 += dx;
		z0 += dz;
		chunky.getControls().setPosition(x0, chunky.getLayer(), z0);
		chunky.setView(getView());
		repaint();
	}
	
	/**
	 * Draw the selection rectangle
	 * @param g
	 */
	private void drawSelectionRect(Graphics g) {
		if (selectRect) {
			g.setColor(Color.red);
			g.drawRect(rx, ry, rw, rh);
		}
	}

	public void worldLoaded(World world) {
		world.addChunkUpdateListener(renderBuffer);
		
		x0 = ORIGIN_X;
		z0 = ORIGIN_Z;
		if (world.havePlayerPos()) {
			x0 = world.playerPosX() / 16;
			z0 = world.playerPosZ() / 16;
		}
		chunky.getControls().setPosition(x0, world.currentLayer(), z0);
		renderBuffer.flushCache();
		chunky.setView(getView());
		repaint();
	}

	public void renderPng(File targetFile) {
		renderBuffer.renderPng(targetFile);
	}

	@Override
	public void chunksUpdated(Collection<ChunkPosition> chunks) {
		renderBuffer.chunksUpdated(chunks);
	}

	public synchronized void setWorldOrigin(double cx, double cz) {
		x0 = cx;
		z0 = cz;
		repaint();
	}

	public void redraw() {
		renderBuffer.flushCache();
		repaint();
	}

	public boolean setScale(int value) {
		int scaleNew = Math.max(ChunkMap.BLOCK_SCALE_MIN,
				Math.min(ChunkMap.BLOCK_SCALE_MAX, value));
		scaleNew = scaleNew == 0 ? 1 : scaleNew*16;
		if (scaleNew != chunkScale) {
			chunkScale = scaleNew;
			repaint();
			return true;
		}
		return false;
	}

	public int getScale() {
		return chunkScale/16;
	}

	public boolean haveUpdatedChunks() {
		return renderBuffer.haveUpdatedChunks();
	}
}

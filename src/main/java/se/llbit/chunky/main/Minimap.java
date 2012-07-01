/* Copyright (c) 2010-2012 Jesper Öqvist <jesper@llbit.se>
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

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Collection;

import javax.swing.JPanel;

import se.llbit.chunky.world.ChunkPosition;
import se.llbit.chunky.world.ChunkSelectionTracker;
import se.llbit.chunky.world.ChunkView;
import se.llbit.chunky.world.World;
import se.llbit.chunky.world.WorldRenderer;
import se.llbit.chunky.world.listeners.ChunkUpdateListener;

/**
 * @author Jesper Öqvist (jesper@llbit.se)
 */
@SuppressWarnings("serial")
public class Minimap extends JPanel implements ChunkUpdateListener {

	private RenderBuffer renderBuffer;
	private static final Font font = new Font("Sans serif", Font.BOLD, 11);
	private Chunky chunky;
	private ChunkView mainView = new ChunkView();
	private ChunkView mapView = new ChunkView();

	public Minimap(Chunky parent) {
		this.chunky = parent;
		setBackground(Color.white);
		setPreferredSize(new Dimension(150, 150));
		setMinimumSize(new Dimension(100, 100));
		setIgnoreRepaint(false);
		
		mapView = new ChunkView(0, 0, 150, 150, 1);
		renderBuffer = new RenderBuffer(mapView);
		
		addMouseListener(new MouseListener() {
			@Override
			public void mouseReleased(MouseEvent e) {
			}
			@Override
			public void mousePressed(MouseEvent e) {
				chunky.moveView(e.getX()-getWidth()/2,
					e.getY()-getHeight()/2);
			}
			@Override
			public void mouseExited(MouseEvent e) {
			}
			@Override
			public void mouseEntered(MouseEvent e) {
			}
			@Override
			public void mouseClicked(MouseEvent e) {
			}
		});
	}
	
	@Override
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		
		WorldRenderer renderer = chunky.getWorldRenderer();
		World world = chunky.getWorld();
		ChunkSelectionTracker selection = chunky.getChunkSelection();
		
		renderBuffer.setView(mapView, null, 0);
		renderer.renderMinimap(world, renderBuffer, selection);
		renderBuffer.renderBuffered(g);
		
		g.setColor(Color.orange);
		g.drawRect(
				(int) Math.round(mainView.x0 - mapView.x0),
				(int) Math.round(mainView.z0 - mapView.z0),
				(int) Math.round(mainView.width / (float) mainView.scale),
				(int) Math.round(mainView.height / (float) mainView.scale));
		
		// draw North indicator
		g.setFont(font);
		g.setColor(Color.red);
		g.drawString("N", mapView.width/2-4, 12);
		
		g.setColor(Color.black);
		g.drawString(world.levelName(), 10, mapView.height-10);
	}

	public synchronized void flushCache() {
		renderBuffer.flushCache();
	}
	
	public void mainViewChanged(ChunkView view) {
		mainView = view;
		mapView = new ChunkView(view.x, view.z, getWidth(), getHeight(), 1);
		repaint();
	}

	public ChunkView getView() {
		return mapView;
	}

	public boolean haveUpdatedChunks() {
		return renderBuffer.haveUpdatedChunks();
	}

	public void redraw() {
		renderBuffer.flushCache();
		repaint();
	}

	public void worldLoaded(World world) {
		world.addChunkUpdateListener(renderBuffer);
	}
	
	@Override
	public void chunksUpdated(Collection<ChunkPosition> chunks) {
		renderBuffer.chunksUpdated(chunks);
	}

}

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

import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.Collection;
import java.util.LinkedList;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;
import javax.swing.GroupLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.LayoutStyle;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import se.llbit.chunky.main.Chunky;
import se.llbit.chunky.main.Messages;
import se.llbit.chunky.main.Minimap;
import se.llbit.chunky.main.ProgressPanel;
import se.llbit.chunky.main.RenderDimensionJob;
import se.llbit.chunky.main.SceneLoadingError;
import se.llbit.chunky.main.ZipExportJob;
import se.llbit.chunky.renderer.RenderManager;
import se.llbit.chunky.renderer.ui.Chunk3DView;
import se.llbit.chunky.world.Block;
import se.llbit.chunky.world.Chunk;
import se.llbit.chunky.world.ChunkPosition;
import se.llbit.chunky.world.ChunkSelectionTracker;
import se.llbit.chunky.world.ChunkView;
import se.llbit.chunky.world.DeleteChunksJob;
import se.llbit.chunky.world.Icon;
import se.llbit.chunky.world.NullWorld;
import se.llbit.chunky.world.Texture;
import se.llbit.chunky.world.World;
import se.llbit.chunky.world.WorldRenderer;
import se.llbit.util.ProgramProperties;

@SuppressWarnings("serial")
public class ChunkyFrame extends JFrame {

	private ChunkMap map;
	private Minimap minimap;
	private Controls controls;
	public Chunky chunky;

	/**
	 * Create a new instance of the application GUI.
	 * @param args 
	 */
	public ChunkyFrame(Chunky chunky) {
		super(Chunky.getAppName());
		
		this.chunky = chunky;
	}
	
	public void initComponents() {
		map = new ChunkMap(chunky);
		minimap = new Minimap(chunky);
		controls = new Controls(chunky, minimap);
		chunky.getChunkSelection().addChunkUpdateListener(map);
		
		GroupLayout layout = new GroupLayout(getContentPane());
		getContentPane().setLayout(layout);
		layout.setHorizontalGroup(
			layout.createParallelGroup(GroupLayout.Alignment.LEADING)
			.addGroup(GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
				.addComponent(map, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
				.addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
				.addComponent(controls, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
		);
		layout.setVerticalGroup(
			layout.createParallelGroup(GroupLayout.Alignment.LEADING)
			.addComponent(controls, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
			.addComponent(map, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
		);

		pack();
		
		addWindowListener(new WindowListener() {
			@Override
			public void windowOpened(WindowEvent e) {
			}
			@Override
			public void windowIconified(WindowEvent e) {
			}
			@Override
			public void windowDeiconified(WindowEvent e) {
			}
			@Override
			public void windowDeactivated(WindowEvent e) {
			}
			@Override
			public void windowClosing(WindowEvent e) {
				ProgramProperties.saveProperties("Chunky properties");
			}
			@Override
			public void windowClosed(WindowEvent e) {
			}
			@Override
			public void windowActivated(WindowEvent e) {
			}
		});
		
		setResizable(true);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationByPlatform(true);
		
		URL url = getClass().getResource(Messages.getString("Chunky.icon")); //$NON-NLS-1$
		if (url != null)
			setIconImage(Toolkit.getDefaultToolkit().getImage(url));
		
		minimap.init();
		
		InputListener listener = new InputListener();
		Toolkit.getDefaultToolkit().addAWTEventListener(listener, AWTEvent.KEY_EVENT_MASK);
		
		map.repaint();
		
		requestFocus();

		if (chunky.getWorld().isNullWorld())
			controls.openWorldSelector();
		
		worldLoaded(chunky.getWorld());
	}
	
	public class InputListener implements AWTEventListener {

		public InputListener() { }
		
		public void keyPressed(KeyEvent e) {
			switch (e.getKeyCode()) {
			case KeyEvent.VK_CONTROL:
				chunky.setCtrlModifier(true);
				break;
			case KeyEvent.VK_SHIFT:
				chunky.setShiftModifier(true);
				break;
			}
		}
		public void keyReleased(KeyEvent e) {
			switch (e.getKeyCode()) {
			case KeyEvent.VK_CONTROL:
				chunky.setCtrlModifier(false);
				break;
			case KeyEvent.VK_SHIFT:
				chunky.setShiftModifier(false);
				break;
			}
		}
		@Override
		public void eventDispatched(AWTEvent event) {
			if (event instanceof KeyEvent) {
				KeyEvent e = (KeyEvent) event;
				if (e.getID() == KeyEvent.KEY_PRESSED) {
					keyPressed(e);
				} else if (e.getID() == KeyEvent.KEY_RELEASED) {
					keyReleased(e);
				}
			}
		}
	}

	public Controls getControls() {
		return controls;
	}

	/**
	 * Refresh the map and minimap if necessary.
	 */
	public void refresh() {
		if (map.haveUpdatedChunks())
			map.repaint();
		else if (chunky.getWorld().mapUpdated())
			map.refreshMinimap();
	}

	public void worldLoaded(World world) {
		map.worldLoaded(world);
		
		minimap.flushCache();
		world.setView(map.getView());
		map.repaint();
		controls.setPlayerY(world.playerLocY());
		controls.enableDimension(0, world.haveDimension(0));
		controls.enableDimension(-1, world.haveDimension(-1));
		controls.enableDimension(1, world.haveDimension(1));
	}

	public ChunkMap getMap() {
		return map;
	}

	public Minimap getMinimap() {
		return minimap;
	}
}

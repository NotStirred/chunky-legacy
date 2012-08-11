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

import java.util.Collection;

import javax.swing.GroupLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.LayoutStyle.ComponentPlacement;

import se.llbit.chunky.renderer.cl.CLRenderManager;
import se.llbit.chunky.world.ChunkPosition;
import se.llbit.chunky.world.World;

/**
 * @author Jesper Öqvist <jesper@llbit.se>
 */
@SuppressWarnings("serial")
public class CLRenderControls extends JDialog {
	
	private final CLRenderManager manager;
	private JComboBox platformList;
	private JComboBox deviceList;
	
	/**
	 * Constructor
	 * @param parent
	 * @param world
	 * @param chunks
	 */
	public CLRenderControls(JFrame parent, World world, Collection<ChunkPosition> chunks) {
		super(parent, "OpenCL Render Controls");
		
		manager = new CLRenderManager(parent, world, chunks);
		manager.enumeratePlatforms();
		
		JLabel platformLbl = new JLabel("Platform:");
		
		Object[] platforms = manager.platforms.toArray();
		platformList = new JComboBox(platforms);
		
		JLabel deviceLbl = new JLabel("Device:");
		
		deviceList = new JComboBox();
		
		updateDeviceList();
		
		JPanel panel = new JPanel();
		GroupLayout layout = new GroupLayout(panel);
		panel.setLayout(layout);
		layout.setHorizontalGroup(layout.createSequentialGroup()
			.addContainerGap()
			.addGroup(layout.createParallelGroup()
				.addComponent(platformLbl)
				.addComponent(platformList)
				.addComponent(deviceLbl)
				.addComponent(deviceList)
			)
			.addContainerGap()
		);
		layout.setVerticalGroup(layout.createSequentialGroup()
			.addContainerGap()
			.addComponent(platformLbl)
			.addPreferredGap(ComponentPlacement.RELATED)
			.addComponent(platformList)
			.addPreferredGap(ComponentPlacement.UNRELATED)
			.addComponent(deviceLbl)
			.addPreferredGap(ComponentPlacement.RELATED)
			.addComponent(deviceList)
			.addContainerGap()
		);
		setContentPane(panel);
		pack();
		setLocationRelativeTo(parent);
		setVisible(true);
	}

	private void updateDeviceList() {
		int plaf = platformList.getSelectedIndex();
		if (plaf >= 0 && plaf < manager.platforms.size()) {
			Object[] devices = manager.deviceMap.get(manager.platforms.get(plaf)).toArray();
			// quick & dirty way to update the combo box!
			deviceList.setModel(new JComboBox(devices).getModel());
		}
	}

}

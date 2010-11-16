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
package se.llbit.chunky.main;

import java.awt.Color;
import java.awt.Component;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListCellRenderer;

import se.llbit.chunky.world.BlockType;
import se.llbit.chunky.world.World;

/**
 * Renderer for cells in a block type list.
 * 
 * @author Jesper
 *
 */
@SuppressWarnings("serial")
public class BlockTypeListCellRenderer extends JLabel implements ListCellRenderer {
	
	public BlockTypeListCellRenderer() {
	}
	
	@Override
	public Component getListCellRendererComponent(JList list, Object value,
			int index, boolean isSelected, boolean hasFocus) {

		BlockType selected = ((BlockType) value);

		if (isSelected) {
			setBackground(list.getSelectionBackground());
			setForeground(list.getSelectionForeground());
		} else {
			setBackground(list.getBackground());
			setForeground(list.getForeground());
		}
		
		if (hasFocus) {
			setBackground(Color.blue);
		}

		ImageIcon icon = new ImageIcon(World.tiles[selected.getTileIndex()]);
		setIcon(icon);
		setText(selected.toString());
		setFont(list.getFont());

		return this;
	}

}

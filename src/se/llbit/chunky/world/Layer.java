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
package se.llbit.chunky.world;

import java.awt.Color;
import java.awt.Graphics;

import se.llbit.chunky.main.RenderBuffer;
import se.llbit.chunky.quadtree.Quadtree;
import se.llbit.resources.ImageLoader;

/**
 * A layer describes the visible part of a chunk.
 * 
 * A chunk typically stores three layers;
 * current layer, cave layer and surface layer.
 * 
 * @author Jesper
 *
 */
public class Layer {
	
	private byte[] blocks = null;
	private Color[] tonemap = null;
	private static Color selectionColor = new Color(0xFF, 0x00, 0x00, 0x75);
	public static Layer corruptLayer = new Layer();
	
	private Layer(byte[] data) {
		blocks = data;
	}
	
	private Layer(Color[] data) {
		tonemap = data;
	}
	
	/**
	 * Create an empty layer.
	 */
	public Layer() {
	}
	
	public void setBlocks(byte[] data) {
		blocks = data;
	}
	
	public void setTonemap(Color[] data) {
		tonemap = data;
	}
	
	public synchronized void renderHighlight(RenderBuffer rbuff, int cx, int cz,
			Block hlBlock, Color highlight) {
		
		int scale = rbuff.getScale()/16;
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();
		int w = 16 * scale;
		int x0 = cx*w - (int) (w*rbuff.getX0());
		int z0 = cz*w - (int) (w*rbuff.getZ0());
		
		if (blocks == null)
			return;
		
		Graphics g = rbuff.getGraphics();
		g.setColor(new Color(1,1,1,0.35f));
		g.fillRect(width-z0-16*scale, x0, scale*16, scale*16);
		
		if (scale == 1) {
			
			for (int x = 0; x < 16; ++x) {
				int yp = x0 + x;
				if (yp < 0)
					continue;
				if (yp >= height)
					break;

				for (int z = 0; z < 16; ++z) {
					int xp = width - z0 - (z+1);
					if (xp < 0)
						break;
					if (xp >= width)
						continue;
					
					if (hlBlock.getBlockID() == (0xFF & blocks[x * 16 + z])) {
						rbuff.setRGB(xp, yp, highlight.getRGB());
					}
				}
			}
		} else {
			
			for (int x = 0; x < 16; ++x) {
				int yp0 = x0 + x * scale;
				if (yp0 >= height)
					break;
				int yp1 = yp0 + scale;
				if (yp1 < 0)
					continue;

				for (int z = 0; z < 16; ++z) {
					int xp0 = width - z0 - (z+1) * scale;
					if (xp0 >= width)
						continue;
					int xp1 = xp0 + scale;
					if (xp1 < 0)
						break;

					if (hlBlock.getBlockID() == (0xFF & blocks[x * 16 + z])) {
						g.setColor(highlight);
						g.fillRect(xp0, yp0, xp1 - xp0, yp1 - yp0);
					}
				}
			}
		}
	}

	/**
	 * 
	 * @param rbuff
	 * @param cx
	 * @param cz
	 * @return true if the layer was actually rendered (as opposed to if it is currently loading)
	 */
	public synchronized void render(RenderBuffer rbuff, int cx, int cz) {
		
		int scale = rbuff.getScale()/16;
		int width = rbuff.getWidth();
		int height = rbuff.getHeight();
		int w = 16 * scale;
		int x0 = cx*w - (int) (w*rbuff.getX0());
		int z0 = cz*w - (int) (w*rbuff.getZ0());
		
		Graphics g = rbuff.getGraphics();
		g.fillRect(width-z0-16*scale, x0, 16*scale, 16*scale);
		
		if (this == corruptLayer) {
			int lx0 = width-z0-16*scale;
			int ly0 = x0;
			g.drawImage(ImageLoader.instance.get("corrupt_layer.png"), lx0, ly0, 16*scale, 16*scale, null);
		} else if (blocks != null) {
			renderTiles(rbuff, x0, z0, width, height, scale, cx, cz);
		} else if (tonemap != null) {
			renderTonemap(rbuff, x0, z0, width, height, scale, cx, cz);
		} else {
			g.drawImage(World.load, width-z0-16*scale, x0, 16*scale, 16*scale, null);
		}
	}

	public void renderTiles(RenderBuffer rbuff, int x0, int z0, int width,
			int height, int scale, int cx, int cz) {

		if (scale == 1) {
			
			for (int x = 0; x < 16; ++x) {
				int yp = x0 + x;
				if (yp < 0)
					continue;
				if (yp >= height)
					break;

				for (int z = 0; z < 16; ++z) {
					int xp = width - z0 - (z+1);
					if (xp < 0)
						break;
					if (xp >= width)
						continue;
					
					byte block = blocks[x * 16 + z];
					if (block == Block.air.getBlockID())
						continue;
					
					rbuff.setRGB(xp, yp, Block.idtbl[block & 0xFF].getAvgRGB());
				}
			}
		} else if (scale < 12) {
			Graphics g = rbuff.getGraphics();
			
			for (int x = 0; x < 16; ++x) {
				int yp0 = x0 + x * scale;
				if (yp0 >= height)
					break;
				int yp1 = yp0 + scale;
				if (yp1 < 0)
					continue;

				for (int z = 0; z < 16; ++z) {
					int xp0 = width - z0 - (z+1) * scale;
					if (xp0 >= width)
						continue;
					int xp1 = xp0 + scale;
					if (xp1 < 0)
						break;

					byte block = blocks[x * 16 + z];
					if (block == Block.air.getBlockID())
						continue;
					
					if (xp0 < 0)
						xp0 = 0;
					if (yp0 < 0)
						yp0 = 0;
					if (xp1 > width)
						xp1 = width;
					if (yp1 > height)
						yp1 = height;
					
					g.setColor(Block.idtbl[block & 0xFF].getAvgColor());
					g.fillRect(xp0, yp0, xp1 - xp0, yp1 - yp0);
				}
			}
		} else {
			Graphics g = rbuff.getGraphics();
			
			for (int x = 0; x < 16; ++x) {
				int yp0 = x0 + x * scale;
				if (yp0 >= height)
					break;
				int yp1 = yp0 + scale;
				if (yp1 < 0)
					continue;

				for (int z = 0; z < 16; ++z) {
					int xp0 = width - z0 - z * scale - scale;
					if (xp0 >= width)
						continue;
					int xp1 = xp0 + scale;
					if (xp1 < 0)
						break;

					byte block = blocks[x * 16 + z];
					if (block == Block.air.getBlockID())
						continue;
					
					g.drawImage(Block.idtbl[block & 0xFF].getTexture(),
							xp0, yp0, xp1, yp1,
							0, 0, 16, 16, null);
				}
			}
		}
	}

	public void renderTonemap(RenderBuffer rbuff, int x0, int z0, int width,
			int height, int scale, int cx, int cz) {

		if (scale == 1) {
			
			for (int x = 0; x < 16; ++x) {
				int yp = x0 + x;
				if (yp < 0)
					continue;
				if (yp >= height)
					break;

				for (int z = 0; z < 16; ++z) {
					int xp = width - z0 - (z+1);
					if (xp < 0)
						break;
					if (xp >= width)
						continue;

					rbuff.setRGB(xp, yp, tonemap[x*16+z].getRGB());
				}
			}
		} else {
			Graphics g = rbuff.getGraphics();
			
			for (int x = 0; x < 16; ++x) {
				int yp0 = x0 + x * scale;
				if (yp0 >= height)
					break;
				int yp1 = yp0 + scale;
				if (yp1 < 0)
					continue;
	
				for (int z = 0; z < 16; ++z) {
					int xp0 = width - z0 - z * scale - scale;
					if (xp0 >= width)
						continue;
					int xp1 = xp0 + scale;
					if (xp1 < 0)
						break;
	
					g.setColor(tonemap[x * 16 + z]);
					g.fillRect(xp0, yp0, scale, scale);
				}
			}
		}
	}

	public static Layer loadLayer(byte[] blockData, int layer) {
		byte[] data = new byte[16*16];
		for (int x = 0; x < 16; ++x) {
			for (int z = 0; z < 16; ++z) {
				data[x*16+z] = blockData[layer + ( z * 128 + ( x * 128 * 16 ) ) ];
			}
		}
		return new Layer(data);
	}

	public static void renderSelection(Graphics g, int x0,	int z0, int width, int height, int scale) {
		g.setColor(selectionColor);
		g.fillRect(width-z0-scale*16, x0, scale*16, scale*16);
	}

	/**
	 * Generate the surface tonemap.
	 * 
	 * @param dim current dimension 
	 * @param blocksArray block id array
	 * @return the generated tonemap layer
	 */
	public static Layer loadSurface(int dim, byte[] blocksArray) {
		Color[] surface = new Color[16*16];
		for (int x = 0; x < 16; ++x) {
			for (int z = 0; z < 16; ++z) {
				
				// find the topmost non-empty block
				int y = 127;
				if (dim == 0) {
					for (; y > 0; --y) {
						byte block = blocksArray[y + ( z * 128 + ( x * 128 * 16 ) ) ];
						if (Block.air.getBlockID() != (0xFF & block))
							break;
					}
				} else {
					for (; y > 1; --y) {
						byte block = blocksArray[y + ( z * 128 + ( x * 128 * 16 ) ) ];
						if ((0xFF & block) == Block.air.getBlockID())
							break;
					}
					for (; y > 1; --y) {
						byte block = blocksArray[y + ( z * 128 + ( x * 128 * 16 ) ) ];
						if ((0xFF & block) != Block.air.getBlockID())
							break;
					}
				}
				
				float ra = 0;
				float ga = 0;
				float ba = 0;
				float aa = 0;
				for (; y >= 0 && aa < 1.f; --y) {
					byte block = blocksArray[y + ( z * 128 + ( x * 128 * 16 ) ) ];
					
					if (BlockType.water.contains(block)) {
						int depth = 1;
						for (; y >= 0; --y) {
							if (!BlockType.water.contains(blocksArray[y + ( z * 128 + ( x * 128 * 16 ) ) ]))
								break;
							depth += 1;
						}
						float fade = Math.max(0, 1.f - depth/32.f);
						Color waterColor = Block.water.getAvgColor();
						float[] data = new float[4];
						waterColor.getComponents(data);
						ra = ra + (1-aa) * data[0] * fade;
						ga = ga + (1-aa) * data[1] * fade;
						ba = ba + (1-aa) * data[2] * fade;
						aa = Math.min(1.f, aa + fade);
					} else {
						// blend this block's color with the current color buffer
						Color color = Block.idtbl[block & 0xFF].getAvgTopColor();
						float[] data = new float[4];
						color.getComponents(data);
						ra = ra + (1-aa) * data[0] * data[3];
						ga = ga + (1-aa) * data[1] * data[3];
						ba = ba + (1-aa) * data[2] * data[3];
						aa = Math.min(1.f, aa + data[3]);
						
						if ((0xFF & block) == Block.grass.getBlockID() && y > 64) {
							float fade = (y-64) / 84.f;
							ra = (1-fade)*ra + fade;
							ga = (1-fade)*ga + fade;
							ba = (1-fade)*ba + fade;
						}
						
						if (Block.idtbl[0xFF & block].isSolid())
							break;
					}
				}
				
				surface[x*16+z] = new Color(ra, ga, ba, aa);
			}
		}
		return new Layer(surface);
	}

	/**
	 * Generate the cave map. Only holes which are large enough to have mobs spawn
	 * in them are counted towards the color of a cave. The color is then determined
	 * by the number of unoccupied blocks beneath the topmost (surface) block.
	 * 
	 * The more empty space, the deeper the cave color.
	 * 
	 * @param blocksArray
	 * @param heightmap
	 * @return
	 */
	public static Layer loadCaves(byte[] blocksArray, byte[] heightmap) {
		Color[] caves = new Color[16*16];
		for (int x = 0; x < 16; ++x) {
			for (int z = 0; z < 16; ++z) {
				int y = (int)heightmap[z*16+x] & 0xFF;
				y = Math.max(0, y-1);

				// find ground level
				for (; y > 1; --y) {
					byte block = blocksArray[y + ( z * 128 + ( x * 128 * 16 ) ) ];
					if (block != Block.air.getBlockID()
							&& block != Block.leaves.getBlockID()
							&& block != Block.wood.getBlockID())
						break;
				}
				
				// find caves
				int luftspalt = 0; 
				for (; y > 1; --y) {
					byte block = blocksArray[y + ( z * 128 + ( x * 128 * 16 ) ) ];
					if (BlockType.unoccupiedBlock.contains(block)) {
						y -= 1;
						byte block1 = blocksArray[y + ( z * 128 + ( x * 128 * 16 ) ) ];
						if (BlockType.unoccupiedBlock.contains(block1)) {
							luftspalt++;
							y -= 1;
						}
					}
				}
				
				if (luftspalt == 0) {
					caves[x*16+z] = Color.white;
				} else {
					luftspalt = Math.min(64, luftspalt*3+5);
					float fade = Math.max(0, 1.f - luftspalt/64.f);
					caves[x*16+z] = new Color(1.f*fade, 1.f*fade, 1.f);
				}
			}
		}
		return new Layer(caves);
	}

	/**
	 * Load heightmap information from a chunk heightmap array
	 * and insert into a quadtree.
	 * 
	 * @param quadtree
	 * @param pos
	 * @param blocksArray
	 * @param heightmap
	 */
	public static void loadHeightmap(Quadtree quadtree, ChunkPosition pos, byte[] blocksArray, byte[] heightmap) {
		for (int x = 0; x < 16; ++x) {
			for (int z = 0; z < 16; ++z) {
				int y = (int)heightmap[z*16+x] & 0xFF;
				y = Math.max(1, y-1);
				for (; y > 1; --y) {
					byte block = blocksArray[y + ( z * 128 + ( x * 128 * 16 ) ) ];
					if (BlockType.terrainBlock.contains(block))
						break;
				}
				quadtree.set(y, pos.x*16+x, pos.z*16+z);
			}
		}
	}

}

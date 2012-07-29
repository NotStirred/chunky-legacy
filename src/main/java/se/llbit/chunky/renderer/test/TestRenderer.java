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
package se.llbit.chunky.renderer.test;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import javax.swing.JFrame;

import se.llbit.chunky.main.Chunky;
import se.llbit.chunky.model.LeverModel;
import se.llbit.chunky.model.SignPostModel;
import se.llbit.chunky.model.TorchModel;
import se.llbit.chunky.model.WallSignModel;
import se.llbit.chunky.renderer.Camera;
import se.llbit.chunky.renderer.Refreshable;
import se.llbit.chunky.renderer.Renderer;
import se.llbit.chunky.renderer.ui.Chunk3DView;
import se.llbit.chunky.renderer.ui.RenderCanvas;
import se.llbit.chunky.renderer.ui.ViewListener;
import se.llbit.chunky.world.Block;
import se.llbit.chunky.world.Texture;
import se.llbit.math.AABB;
import se.llbit.math.Color;
import se.llbit.math.Quad;
import se.llbit.math.Ray;
import se.llbit.math.Ray.RayPool;
import se.llbit.math.Triangle;
import se.llbit.math.Vector3d;
import se.llbit.math.Vector4d;
import se.llbit.util.VectorPool;

/**
 * Test renderer
 * @author Jesper Öqvist <jesper@llbit.se>
 */
@SuppressWarnings("unused")
public class TestRenderer extends Thread implements ViewListener, Renderer, Refreshable {

	private Chunk3DView view;
	private final BufferedImage buffer;
	private final BufferedImage backBuffer;
	private final int width;
	private final int height;
	private final VectorPool vectorPool = new VectorPool();
	private final RayPool rayPool = new RayPool();
	private final Camera camera;
	
	private static final Texture[] tex = {
		new Texture("east"),
		new Texture("west"),
		new Texture("north"),
		new Texture("south"),
	};
	
	private final Quad[] quads = {
			new Quad(new Vector3d(1, 0, 0), new Vector3d(1, 0, 1), new Vector3d(1, 1, 0), new Vector4d(0, 1, 0, 1)),
			new Quad(new Vector3d(0, 0, 1), new Vector3d(0, 0, 0), new Vector3d(0, 1, 1), new Vector4d(0, 1, 0, 1)),
			new Quad(new Vector3d(0, 0, 0), new Vector3d(1, 0, 0), new Vector3d(0, 1, 0), new Vector4d(0, 1, 0, 1)),
			new Quad(new Vector3d(1, 0, 1), new Vector3d(0, 0, 1), new Vector3d(1, 1, 1), new Vector4d(0, 1, 0, 1)),
	};
	private final AABB aabb = new AABB(0, 1, 0, 1, 0, 1);
	private Triangle[] triangles;

	/**
	 * Constructor
	 * @param parent 
	 */
	public TestRenderer(JFrame parent) {
		width = RenderCanvas.WIDTH;
		height = RenderCanvas.HEIGHT;
		buffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		backBuffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		
		camera = new Camera(this);
		camera.setPosition(new Vector3d(.5, .5, 2));
		camera.setView(-Math.PI/2, -Math.PI/2);
		
		view = new Chunk3DView(this, parent);
		view.setRenderer(this);
		view.setVisible(true);
	}
	
	@Override
	public void run() {
		
		while (!isInterrupted()) {
			
			setUpTriangles();
			raytrace();
			synchronized (backBuffer) {
				Graphics g = backBuffer.getGraphics();
				g.drawImage(buffer, 0, 0, null);
				g.dispose();
			}
			view.getCanvas().repaint();
			
		}
	}

	private void setUpTriangles() {
		double c0 = 14/16.;
		double c1 = 13/16.;
		double c2 = 12/16.;
		double c3 = 10/16.;
		
		triangles = new Triangle[] {
			// t012
			new Triangle(new Vector3d(1, c1, 1), new Vector3d(1, c2, 0), new Vector3d(0, c0, 1)),
		
			// t230
			new Triangle(new Vector3d(0, c3, 0), new Vector3d(0, c0, 1), new Vector3d(1, c2, 0)),
					
			// westt
			//new Triangle(new Vector3d(0, 0, 0), new Vector3d(0, c0, 1), new Vector3d(0, c3, 0)),
					
			// westb
			//new Triangle(new Vector3d(0, 0, 0), new Vector3d(0, 0, 1), new Vector3d(0, c0, 1)),
			
			// eastt
			//new Triangle(new Vector3d(1, 0, 0), new Vector3d(1, c2, 0), new Vector3d(1, c1, 1)),
					
			// eastb
			//new Triangle(new Vector3d(1, 0, 0), new Vector3d(1, c1, 1), new Vector3d(1, 0, 1)),
			
			// southt
			//new Triangle(new Vector3d(0, 0, 1), new Vector3d(1, c1, 1), new Vector3d(0, c0, 1)),
			
			// southb
			//new Triangle(new Vector3d(0, 0, 1), new Vector3d(1, 0, 1), new Vector3d(1, c1, 1)),
			
			// northt
			//new Triangle(new Vector3d(0, 0, 0), new Vector3d(0, c3, 0), new Vector3d(1, c2, 0)),
			
			// northb
			//new Triangle(new Vector3d(0, 0, 0), new Vector3d(1, c2, 0), new Vector3d(1, 0, 0)),
		};
	}

	/**
	 * Raytrace one frame.
	 */
	private void raytrace() {
		
		double aspect = width / (double) height;
		
		Ray ray = rayPool.get();
		
		for (int x = 0; x < width; ++x) {
			
			double rayx = camera.fovTan * aspect *
					(.5 - ((double) x) / width);
			
			for (int y = 0; y < height; ++y) {
				
				ray.setDefault();
				ray.d.set(camera.fovTan *
						(-.5 + ((double) y) / height),
						-1, rayx);
				ray.d.normalize();
				camera.transform(ray.d);
				
				ray.x.set(camera.getPosition());
				raytrace(ray);
					
				ray.color.x = Math.min(1, ray.color.x);
				ray.color.y = Math.min(1, ray.color.y);
				ray.color.z = Math.min(1, ray.color.z);
				buffer.setRGB(x, y, Color.getRGB(ray.color));
			}
		}
	}
	
	private void raytrace(Ray ray) {
		int level = 0;
		double tNear = Double.NEGATIVE_INFINITY;
		double tFar = Double.POSITIVE_INFINITY;
		double t1, t2;
		Vector3d d = ray.d;
		Vector3d o = ray.x;
		
		if (d.x != 0) {
			t1 = -o.x / d.x;
			t2 = ((1<<level) - o.x) / d.x;
			
			if (t1 > t2) {
				double t = t1;
				t1 = t2;
				t2 = t;
			}
			
			if (t1 > tNear) tNear = t1;
			if (t2 < tFar) tFar = t2;
		}
		
		if (d.y != 0) {
			t1 = -o.y / d.y;
			t2 = ((1<<level) - o.y) / d.y;
			
			if (t1 > t2) {
				double t = t1;
				t1 = t2;
				t2 = t;
			}
			
			if (t1 > tNear) tNear = t1;
			if (t2 < tFar) tFar = t2;
		}
		
		if (d.z != 0) {
			t1 = -o.z / d.z;
			t2 = ((1<<level) - o.z) / d.z;
			
			if (t1 > t2) {
				double t = t1;
				t1 = t2;
				t2 = t;
			}
			
			if (t1 > tNear) tNear = t1;
			if (t2 < tFar) tFar = t2;
		}
		
		ray.color.set(1, 1, 1, 1);
		
		if (tNear <= tFar && tFar >= 0) {
			ray.x.scaleAdd(tNear, d, ray.x);
			ray.distance += tNear;
			
			ray.t = Double.POSITIVE_INFINITY;
			for (int i = 0; i < quads.length; ++i) {
				if (quads[i].intersect(ray)) {
					ray.t = ray.tNear;
					tex[i].getColor(ray);
				}
			}
			
			ray.t = Double.POSITIVE_INFINITY;
			//triangleIntersection(ray);
			ray.currentMaterial = (1<<8);
			//SignPostModel.intersect(ray);
		}
	}

	private boolean triangleIntersection(Ray ray) {
		boolean hit = false;
		for (Triangle t: triangles) {
			if (t.intersect(ray)) {
				ray.t = ray.tNear;
				if (t == triangles[1]) {
					ray.u = 1-ray.u;
					ray.v = 1-ray.v;
				}
				hit = true;
			}
		}
		if (hit) {
			Texture.lava.getColor(ray);
		}
		return hit;
	}

	@Override
	public void onStrafeLeft() {
        camera.strafeLeft(1);
	}
	
	@Override
	public void onStrafeRight() {
        camera.strafeRight(1);
	}

	@Override
	public void onMoveForward() {
        camera.moveForward(1);
		
	}

	@Override
	public void onMoveBackward() {
        camera.moveBackward(1);
		
	}

	@Override
	public void onMoveForwardFar() {
	    camera.moveForward(100);
		
	}

	@Override
	public void onMoveBackwardFar() {
        camera.moveBackward(100);
		
	}

	@Override
	public void onMoveUp() {
        camera.moveUp(1);
		
	}

	@Override
	public void onMoveDown() {
        camera.moveDown(1);
		
	}

	@Override
	public void onMouseDragged(int dx, int dy) {
        camera.rotateView(
                - (Math.PI / 250) * dx,
                (Math.PI / 250) * dy);
		
	}

	@Override
	public void setViewVisible(boolean visible) {
		if (!visible) {
			interrupt();
			view.dispose();
		}
	}

	@Override
	public void zoom(int diff) {
		// do nothing
	}

	@Override
	public void drawBufferedImage(Graphics g, int width, int height) {
		synchronized (backBuffer) {
			g.drawImage(backBuffer, 0, 0, width, height, null);
		}
	}

	@Override
	public void setBufferFinalization(boolean flag) {
		// do nothing
	}

	@Override
	public void refresh() {
		// do nothing
	}
}

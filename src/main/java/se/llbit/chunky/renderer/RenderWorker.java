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
package se.llbit.chunky.renderer;

import java.util.Random;

import org.apache.log4j.Logger;

import se.llbit.math.Ray;
import se.llbit.math.Ray.RayPool;
import se.llbit.math.Vector3d;
import se.llbit.util.VectorPool;

/**
 * Performs rendering work.
 * 
 * @author Jesper Öqvist <jesper@llbit.se>
 */
public class RenderWorker extends Thread {
	
	private static final Logger logger =
			Logger.getLogger(RenderWorker.class);
	
	private int id;
	private RenderManager manager;
	
	private final Vector3d d = new Vector3d();
	private final Vector3d o = new Vector3d();
	private final Ray ray;
	private final RayPool rayPool;
	private final VectorPool vectorPool;
	private final Random random;

	/**
	 * Create a new render worker, slave to a given render manager.
	 * @param manager
	 * @param id
	 * @param seed 
	 */
	public RenderWorker(RenderManager manager, int id, long seed) {
		super("3D Render Worker " + id);
		
		this.manager = manager;
		this.id = id;
		vectorPool = new VectorPool();
		rayPool = new RayPool();
		ray = rayPool.get();
		random = new Random(seed);
	}
	
	public void run() {
		try {
			try {
				int jobId;
				while (!isInterrupted()) {
					jobId = manager.getTicket();
					work(jobId);
					manager.jobDone(jobId);
				}
			} catch (InterruptedException e) {
			}
		} catch (Throwable e) {
			logger.error("Render worker " + id +
					" crashed with uncaught exception.", e);
		}
	}
	
	/**
	 * Perform work
	 * @param jobId
	 */
	private final void work(int jobId) {

		int canvasWidth = manager.getCanvasWidth();
		int canvasHeight = manager.getCanvasHeight();
		Scene bufferedScene = manager.bufferedScene();
		int width = manager.getJobWidth(jobId);
		int height = manager.getJobHeight(jobId);
		int xoffset = manager.getXOffset(jobId);
		int yoffset = manager.getYOffset(jobId);
		double aspect = canvasWidth / (double) canvasHeight;
		double[][][] samples = manager.getSampleBuffer(jobId);
		double sr;
		double sg;
		double sb;
		
		if (bufferedScene.pathTrace()) {
			
			for (int x = 0; x < width; ++x) {
				for (int y = 0; y < height; ++y) {
					sr = sg = sb = 0;
					for (int i = 0; i < RenderManager.SPP; ++i) {
						double oy = 2 * random.nextDouble();
						double ox = 2 * random.nextDouble();
						if (oy < 1)
							oy = Math.sqrt(oy) - 1;
						else
							oy = 1 - Math.sqrt(2 - oy);
						if (ox < 1)
							ox = Math.sqrt(ox) - 1;
						else
							ox = 1 - Math.sqrt(2 - ox);
						
						bufferedScene.camera().calcViewRay(ray, d, o,
								random, aspect,
								(.5 - (x + xoffset + ox) / canvasWidth),
								(-.5 + (y + yoffset + oy) / canvasHeight));
						
						bufferedScene.pathTrace(ray, rayPool, vectorPool, random);

						sr += ray.color.x;
						sg += ray.color.y;
						sb += ray.color.z;
					}
					double sinv = 1.0 / (bufferedScene.spp + RenderManager.SPP);
					samples[x][y][0] = (samples[x][y][0] *
							bufferedScene.spp + sr) * sinv;
					samples[x][y][1] = (samples[x][y][1] *
							bufferedScene.spp + sg) * sinv;
					samples[x][y][2] = (samples[x][y][2] *
							bufferedScene.spp + sb) * sinv;
				}
			}
				
		} else {
			

			boolean needSecond = bufferedScene.previewCount > 1;
			for (int x = 0; x < width; ++x) {
				double rayx = bufferedScene.camera().fovTan * aspect *
						(.5 - (double) (x + xoffset) / canvasWidth);
				for (int y = 0; y < height; ++y) {
					if (!needSecond && ((x+y)%2 == 0)) {
						continue;
					} else if (needSecond) {
						if ((x+y)%2 == 1) {
							if (y%2 == 0) {
								samples[x][y][0] = samples[x-1][y][0];
								samples[x][y][1] = samples[x-1][y][1];
								samples[x][y][2] = samples[x-1][y][2];
							}
							continue;
						}
					} 
					ray.setDefault();
					ray.d.set(bufferedScene.camera().fovTan *
							(-.5 + (double) (y + yoffset) / canvasHeight),
							-1, rayx);
					ray.d.normalize();
					bufferedScene.camera().transform(ray.d);
					
					ray.x.set(bufferedScene.camera().getPosition());
					bufferedScene.quickTrace(ray);
						
					samples[x][y][0] = ray.color.x;
					samples[x][y][1] = ray.color.y;
					samples[x][y][2] = ray.color.z;
					if (needSecond && y%2 == 1) {
						if (x > 0) {
							samples[x-1][y][0] = ray.color.x;
							samples[x-1][y][1] = ray.color.y;
							samples[x-1][y][2] = ray.color.z;
						}
						if (x+2 == width) {
							samples[x+1][y][0] = ray.color.x;
							samples[x+1][y][1] = ray.color.y;
							samples[x+1][y][2] = ray.color.z;
						}
					}
				}
			}

		}
		
		if (manager.finalizeBuffer)
			manager.finalizeJob(jobId);
	}

}

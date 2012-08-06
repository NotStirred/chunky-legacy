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

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.log4j.Logger;

import se.llbit.chunky.renderer.RenderWorker;

/**
 * Benchmarks the renderer.
 * @author Jesper Öqvist <jesper@llbit.se>
 */
public class BenchmarkManager extends Thread implements IRenderManager {
	/**
	 * Minimum number of worker threads
	 */
	public static final int NUM_RENDER_THREADS_MIN = 1;
	
	/**
	 * Maximum number of worker threads
	 */
	public static final int NUM_RENDER_THREADS_MAX = 10000;
	
	/**
	 * Maximum width of render tile
	 */
	public static final int TILE_WIDTH = 8;
	
	/**
	 * Maximum height of render tile
	 */
	public static final int TILE_HEIGHT = TILE_WIDTH;
	
	/**
	 * Default number of worker threads.
	 * Is set to the number of available CPU cores.
	 */
	public static final int NUM_RENDER_THREADS_DEFAULT =
			Runtime.getRuntime().availableProcessors();
	
	static final int SPP = 1;
	
	private final int numThreads;
	
	private static final Logger logger =
			Logger.getLogger(BenchmarkManager.class);
	
	private Thread[] workers;
	
	private final int numJobs;
	
	/**
 	 * The benchmark scene.
 	 */
	private Scene scene;
	
	/**
	 * Next job on the job queue.
	 */
	private final AtomicInteger nextJob;
	
	/**
	 * Number of completed jobs.
	 */
	private final AtomicInteger finishedJobs;
	
	private final RenderStatusListener renderListener;
	
	private final DecimalFormat decimalFormat;
	
	/**
	 * Constructor
	 * @param context 
	 * @param renderStatusListener 
	 */
	public BenchmarkManager(RenderContext context,
			RenderStatusListener renderStatusListener) {
		
		super("Render Manager");
		
		numThreads = context.numRenderThreads();
		renderListener = renderStatusListener;
		
		decimalFormat = new DecimalFormat();
		decimalFormat.setGroupingSize(3);
		decimalFormat.setGroupingUsed(true);
		
		context = new EmbeddedResourceContext(context);
		
		scene = new Scene();
		// TODO load the benchmark scene
		try {
			scene.loadSceneDescription(context,
					renderStatusListener, "benchmark.cvf");
		} catch (IOException e) {
			logger.warn("Failed to load benchmark scene!", e);
		} catch (SceneLoadingError e) {
			logger.warn("Failed to load benchmark scene!", e);
		} catch (InterruptedException e) {
			logger.warn("Interrupted while loading benchmark scene");
		}
		
		scene.setBufferFinalization(false);
		
		int canvasWidth = scene.canvasWidth();
		int canvasHeight = scene.canvasHeight();
		numJobs = ((canvasWidth+(TILE_WIDTH-1)) / TILE_WIDTH) *
				((canvasHeight+(TILE_HEIGHT-1)) / TILE_HEIGHT);
		nextJob = new AtomicInteger(0);
		finishedJobs = new AtomicInteger(0);
			
		// start worker threads
		long seed = System.currentTimeMillis();
		workers = new Thread[numThreads];
		for (int i = 0; i < numThreads; ++i) {
			workers[i] = new RenderWorker(this, i, seed + i);
			workers[i].start();
		}
	}

	public void run() {
		try {

			long millis;
			
			String task = "Benchmarking";
			renderListener.setProgress(task, 0, 0, 120);
			
			// warm up ten iterations with JIT enabled
			java.lang.Compiler.enable();
			scene.refresh();
			for (int i = 0; i < 10; ++i) {
				giveTickets();
				waitOnWorkers();
				renderListener.setProgress(task, i+1, 0, 120);
			}
			
			// warm up ten iterations with JIT disabled
			java.lang.Compiler.disable();
			scene.refresh();
			for (int i = 0; i < 10; ++i) {
				giveTickets();
				waitOnWorkers();
				renderListener.setProgress(task, i+11, 0, 120);
			}
			
			// time 100 iterations with JIT disabled
			millis = System.currentTimeMillis();
			scene.refresh();
			for (int i = 0; i < 100; ++i) {
				giveTickets();
				waitOnWorkers();
				renderListener.setProgress(task, i+21, 0, 120);
			}
			millis = System.currentTimeMillis() - millis;
			
			int canvasWidth = scene.canvasWidth();
			int canvasHeight = scene.canvasHeight();
			long pixelsPerFrame = (long) (canvasWidth * canvasHeight);
			int sps = (int) ((100 * pixelsPerFrame) / (millis / 1000.0));
			logger.info("Benchmark result: " + decimalFormat.format(sps));
				
		} catch (InterruptedException e) {
			// 3D view was closed
		} catch (Throwable e) {
			logger.error("Uncaught exception in render manager", e);
		}
		
		// Halt all worker threads
		for (int i = 0; i < numThreads; ++i) {
			workers[i].interrupt();
		}
	}
	
	private synchronized void waitOnWorkers() throws InterruptedException {
		while (finishedJobs.get() < numJobs)
			wait();
	}
	
	private synchronized void giveTickets() {
		nextJob.set(0);
		finishedJobs.set(0);
		notifyAll();
	}

	@Override
	public int getNextJob() throws InterruptedException {
		int jobId = nextJob.getAndIncrement();
		if (jobId >= numJobs) {
			synchronized (this) {
				do {
					wait();
					jobId = nextJob.getAndIncrement();
				} while (jobId >= numJobs);
			}
		}
		return jobId;
	}
	
	@Override
	public void jobDone() {
		int finished = finishedJobs.incrementAndGet();
		if (finished >= numJobs) {
			synchronized (this) {
				notifyAll();
			}
		}
	}

	@Override
	public Scene bufferedScene() {
		return scene;
	}
}

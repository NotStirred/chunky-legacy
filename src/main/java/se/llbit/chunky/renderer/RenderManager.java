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

import java.awt.FileDialog;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.awt.image.Raster;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.Collection;
import java.util.LinkedList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import javax.imageio.ImageIO;
import javax.swing.JOptionPane;

import org.apache.log4j.Logger;

import se.llbit.chunky.main.Messages;
import se.llbit.chunky.renderer.RenderWorker;
import se.llbit.chunky.renderer.ui.RenderCanvas;
import se.llbit.chunky.renderer.ui.RenderControls;
import se.llbit.chunky.ui.CenteredFileDialog;
import se.llbit.chunky.world.ChunkPosition;
import se.llbit.chunky.world.World;
import se.llbit.math.Color;
import se.llbit.math.Ray;
import se.llbit.math.Vector3d;
import se.llbit.math.Ray.RayPool;
import se.llbit.resources.ImageLoader;

/**
 * Manages the 3D render worker threads.
 * 
 * @author Jesper Öqvist <jesper@llbit.se>
 */
public class RenderManager extends Thread implements Renderer {
	/**
	 * Minimum number of worker threads
	 */
	public static final int NUM_RENDER_THREADS_MIN = 1;
	
	/**
	 * Maximum number of worker threads
	 */
	public static final int NUM_RENDER_THREADS_MAX = 10000;
	
	/**
	 * Default number of worker threads.
	 * Is set to the number of available CPU cores.
	 */
	public static final int NUM_RENDER_THREADS_DEFAULT =
			Runtime.getRuntime().availableProcessors();
	
	/**
	 * Minimum canvas width
	 */
	public static final int MIN_CANVAS_WIDTH = 20;
	
	/**
	 * Minimum canvas height
	 */
	public static final int MIN_CANVAS_HEIGHT = 20;

	/**
	 * Number of job columns
	 */
	public static final int SEG_X = 8;
	
	/**
	 * Number of job rows
	 */
	public static final int SEG_Y = 8;
	
	private static final int NUM_JOBS = SEG_X * SEG_Y;
	static final int SPP = 1;
	private final int numThreads;
	
	private static final Logger logger =
			Logger.getLogger(RenderManager.class);
	
	private boolean updateBuffer = false;
	boolean finalizeBuffer = false;
	private boolean finalized = false;
	private boolean dumpNextFrame = false;
	
	private RenderCanvas canvas;
	private Thread[] workers;
	private BufferedImage buffer;
	private int[] bufferData;
	private BufferedImage backBuffer;
	private double[][][][] samples = new double[NUM_JOBS][][][];
	int canvasWidth;
	int canvasHeight;
	private int[] width = new int[NUM_JOBS];
	private int[] height = new int[NUM_JOBS];
	private int[] xoffset = new int[NUM_JOBS];
	private int[] yoffset = new int[NUM_JOBS];
	
	Collection<RenderStateListener> listeners = new LinkedList<RenderStateListener>();

	/**
 	 * The modifiable scene.
 	 */
	private Scene scene;

	/**
 	 * The buffered scene is only updated between
 	 * render jobs.
 	 */
	private Scene bufferedScene;
	
	/**
	 * Next job on the job queue.
	 */
	private final AtomicInteger nextJob;
	
	/**
	 * Number of completed jobs.
	 */
	private final AtomicInteger finishedJobs;
	
	private RayPool rayPool;
	
	private static BufferedImage watermark = ImageLoader.get("watermark.png");
	
	/**
	 * Whether to use the watermark in the saved frames
	 */
	public static boolean useWatermark = false;
	
	private static final Font infoFont = new Font("Sans serif", Font.BOLD, 11);
	private static FontMetrics fontMetrics;
	
	private RenderContext context;

	private RenderControls renderControls;
	
	private Object canvasMonitor = new Object();

	/**
	 * Constructor
	 * @param canvas
	 * @param context 
	 * @param controls 
	 */
	public RenderManager(RenderCanvas canvas, RenderContext context,
			RenderControls controls) {
		
		super("Render Manager");
		
		this.numThreads = context.numRenderThreads();
		this.canvas = canvas;
		this.context = context;
		renderControls = controls;
		
		scene = new Scene(this);
		bufferedScene = new Scene(scene);
		
		canvasWidth = canvas.getWidth();
		canvasHeight = canvas.getHeight();
		initBuffers();
		
		// init worker data pools
		rayPool = new RayPool();
		
		nextJob = new AtomicInteger(NUM_JOBS);
		finishedJobs = new AtomicInteger(NUM_JOBS);
			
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

			while (!isInterrupted()) {
				
				scene.waitOnRefreshRequest();
				
				synchronized (scene) {
					fireRenderStateEvent(scene.pathTrace(), scene.isPaused());
					bufferedScene.set(scene);
				}
				
				if (bufferedScene.pathTrace()) {
					pathTraceLoop();
				} else {
					previewLoop();
				}
				
			}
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
	
	private void pathTraceLoop() throws InterruptedException {
		// enable JIT for the first frame
		java.lang.Compiler.enable();
		
		while (true) {
			
			if (scene.shouldRefresh()) {
				return;
			}
			
			if (scene.isPaused()) {
				scene.pauseWait();
			}
			
			synchronized (canvasMonitor) {
				long frameStart = System.currentTimeMillis();
				giveTickets();
				waitOnWorkers();
				updateCanvas();
				bufferedScene.renderTime += System.currentTimeMillis() - frameStart;
			}
			
			// disable JIT for subsequent frames
			java.lang.Compiler.disable();
			
			bufferedScene.spp += SPP;
			
			long pixelsPerFrame = (long) (canvasWidth * canvasHeight);
			double samplesPerSecond = (bufferedScene.spp * pixelsPerFrame) /
					(bufferedScene.renderTime / 1000.0);
			
			// Update render status display
			renderControls.setRenderTime(bufferedScene.renderTime);
			renderControls.setSamplesPerSecond((int) samplesPerSecond);
			renderControls.setSPP(bufferedScene.spp);
			
			// Notify progress listener
			int target = bufferedScene.getTargetSPP();
			long etaSeconds = (long) (((target-bufferedScene.spp) *
					pixelsPerFrame) / samplesPerSecond);
			int seconds = (int) ((etaSeconds) % 60);
			int minutes = (int) ((etaSeconds / 60) % 60);
			int hours = (int) (etaSeconds / 3600);
			String eta = String.format("%d:%02d:%02d", hours, minutes, seconds);
			renderControls.setProgress("Rendering", bufferedScene.spp,
					0, target, eta);

			if (dumpNextFrame) {
				// save the current frame
				saveFrame(bufferedScene.spp);

				backupFile(scene.name() + ".dump");
				backupFile(scene.name() + ".cvf");
				
				// save scene description and render dump
				saveScene(new File(context.getSceneDirectory(),
						scene.name() + ".cvf"));
			}
			
			if (bufferedScene.spp >= bufferedScene.getTargetSPP()) {
				scene.pauseRender();
				fireRenderStateEvent(scene.pathTrace(), scene.isPaused());
			}
		}
		
		
	}
	
	private void previewLoop() throws InterruptedException {
		long frameStart;
		long totalSamples;
		
		renderControls.setProgress("Preview", 0, 0, 2);
		
		while (true) {
			if (bufferedScene.previewCount <= 0 ||
					scene.shouldRefresh()) {
				
				return;
			}
			
			synchronized (canvasMonitor) {
				frameStart = System.currentTimeMillis();
				giveTickets();
				waitOnWorkers();
				updateCanvas();
				bufferedScene.renderTime += System.currentTimeMillis() - frameStart;
			}
			
			bufferedScene.previewCount -= 1;
			bufferedScene.spp += 1;
			
			totalSamples = bufferedScene.spp
				* ((long) (canvasWidth * canvasHeight));
			
			// Update render status display
			renderControls.setRenderTime(bufferedScene.renderTime);
			renderControls.setSamplesPerSecond(
					(int) (totalSamples / (bufferedScene.renderTime / 1000.0)));
			renderControls.setSPP(bufferedScene.spp);
			
			// Notify progress listener
			renderControls.setProgress("Preview", bufferedScene.spp, 0, 2);
		}
	}

	private void backupFile(String fileName) {
		String backupFileName = fileName + ".backup";
		File renderDir = context.getSceneDirectory();
		File file = new File(renderDir, fileName);
		if (file.exists()) {
			// try to create backup
			// it's not a biggie if we can't
			File backup = new File(renderDir, backupFileName);
			if (backup.exists())
				backup.delete();
			if (!file.renameTo(new File(renderDir, backupFileName)))
				logger.info("Could not create backup " + backupFileName);
		}
	}
	
	private void saveFrame(int sampleCount) {
		
		try {
			String fileName = scene.name() + "-" + sampleCount + ".png";
			logger.info("Saving frame " + fileName);
			addWatermark();
			ImageIO.write(buffer, "png",
					new File(context.getSceneDirectory(), fileName));
			logger.info("Frame saved");
		} catch (IOException e) {
			logger.warn("Failed to save current frame. Reason: " +
				e.getMessage(), e);
		}
	}

	/**
	 * Add a watermark to the image buffer.
	 */
	private void addWatermark() {
		if (useWatermark) {
			Graphics g = buffer.getGraphics();
			g.drawImage(watermark, buffer.getWidth() - watermark.getWidth(),
					buffer.getHeight() - watermark.getHeight(), null);
			g.dispose();
		}
	}

	void saveDump(String fileName) {
		DataOutputStream out = null;
		try {
			logger.info("Saving render dump " + fileName);
			out = new DataOutputStream(
					new GZIPOutputStream(new FileOutputStream(
					new File(context.getSceneDirectory(), fileName))));
			out.writeInt(canvasWidth);
			out.writeInt(canvasHeight);
			out.writeInt(bufferedScene.spp);
			out.writeLong(bufferedScene.renderTime);
			int jobW = canvasWidth / SEG_X;
			int jobH = canvasHeight / SEG_Y;
			for (int y = 0; y < canvasHeight; ++y) {
				int jobOffset = SEG_X * Math.min(SEG_Y-1, y/jobH);
				for (int x = 0; x < canvasWidth; ++x) {
					int jobId = jobOffset + Math.min(SEG_X-1, x/jobW);
					int xo = xoffset[jobId];
					int yo = yoffset[jobId];
					for (int i = 0; i < 3; ++i) {
						out.writeDouble(samples[jobId][x-xo][y-yo][i]);
					}
				}
			}
			logger.info("Render dump saved");
		} catch (IOException e) {
			logger.warn("IO exception while saving render dump!", e);
		} finally {
			if (out != null) {
				try {
					out.close();
				} catch (IOException e) {
				}
			}
		}
	}
	
	void loadDump(String fileName) {
		
		synchronized (scene) {
		DataInputStream in = null;
		try {
			String task = "Loading render dump";
			renderControls.setProgress(task, 0, 0, 1);
			logger.info("Loading render dump " + fileName);
			in = new DataInputStream(
					new GZIPInputStream(new FileInputStream(
					new File(context.getSceneDirectory(), fileName))));
			int dumpWidth = in.readInt();
			int dumpHeight= in.readInt();
			if (dumpWidth != canvasWidth || dumpHeight != canvasHeight) {
				logger.warn("Render dump discarded: incorrect widht or height!");
				in.close();
				return;
			}
			scene.spp = in.readInt();
			scene.renderTime = in.readLong();
			
			// Update render status
			renderControls.setSPP(scene.spp);
			renderControls.setRenderTime(scene.renderTime);
			long totalSamples = scene.spp * ((long) (canvasWidth * canvasHeight));
			renderControls.setSamplesPerSecond(
					(int) (totalSamples / (scene.renderTime / 1000.0)));
			
			int jobW = canvasWidth / SEG_X;
			int jobH = canvasHeight / SEG_Y;
			for (int y = 0; y < canvasHeight; ++y) {
				renderControls.setProgress(task, y, 0, canvasHeight-1);
				int jobOffset = SEG_X * Math.min(SEG_Y-1, y/jobH);
				for (int x = 0; x < canvasWidth; ++x) {
					int jobId = jobOffset + Math.min(SEG_X-1, x/jobW);
					int xo = xoffset[jobId];
					int yo = yoffset[jobId];
					for (int i = 0; i < 3; ++i) {
						samples[jobId][x-xo][y-yo][i] = in.readDouble();
					}
				}
			}
			logger.info("Render dump loaded");
			bufferedScene.set(scene);
			for (int jobId = 0; jobId < NUM_JOBS; ++jobId) {
				renderControls.setProgress(task, jobId, 0, NUM_JOBS-1);
				finalizeJob(jobId);
			}
			renderControls.show3DView();
		} catch (IOException e) {
			logger.warn("Could not load render dump: Missing file or incorrect format!", e);
		} finally {
			if (in != null) {
				try {
					in.close();
				} catch (IOException e) {
				}
			}
		}
		}
	}

	private void initBuffers() {
		int h = canvasHeight/SEG_Y;
		int w = canvasWidth/SEG_X;
		
		for (int y = 0; y < SEG_Y; ++y) {
			for (int x = 0; x < SEG_X; ++x) {
				int i = x + y * SEG_X;
				xoffset[i] = x * w;
				yoffset[i] = y * h;
				
				if (x < SEG_X-1)
					width[i] = w;
				else
					width[i] = canvasWidth - xoffset[i];
				
				if (y < SEG_Y-1)
					height[i] = h;
				else
					height[i] = canvasHeight - yoffset[i];
			}
		}

		for (int i = 0; i < NUM_JOBS; ++i) {
			samples[i] = new double[width[i]][height[i]][3];
		}
		
		buffer = new BufferedImage(canvasWidth, canvasHeight,
				BufferedImage.TYPE_INT_RGB);
		backBuffer = new BufferedImage(canvasWidth, canvasHeight,
				BufferedImage.TYPE_INT_RGB);
		
		Raster raster = buffer.getRaster();
		DataBufferInt dataBuffer = (DataBufferInt) raster.getDataBuffer();
		bufferData = dataBuffer.getData();
	}
	
	/**
	 * Update the canvas - draw the latest rendered frame
	 * @param warningText
	 */
	public synchronized void updateCanvas(String warningText) {
		finalized = false;
		synchronized (backBuffer) {
			try {
				// flip buffers
				BufferedImage tmp = buffer;
				buffer = backBuffer;
				backBuffer = tmp;
		
				Raster raster = buffer.getRaster();
				DataBufferInt dataBuffer = (DataBufferInt) raster.getDataBuffer();
				bufferData = dataBuffer.getData();
				
				Graphics g = backBuffer.getGraphics();
	
				int width = canvasWidth;
				int height = canvasHeight;
				if (!warningText.isEmpty()) {
					g.setColor(java.awt.Color.red);
					int x0 = width/2;
					int y0 = height/2;
					g.setFont(infoFont);
					if (fontMetrics == null) {
						fontMetrics = g.getFontMetrics();
					}
					g.drawString(warningText,
							x0 - fontMetrics.stringWidth(warningText)/2, y0);
				} else {
				
					if (!bufferedScene.pathTrace()) {
						int x0 = width/2;
						int y0 = height/2;
						g.setColor(java.awt.Color.white);
						g.drawLine(x0, y0-4, x0, y0+4);
						g.drawLine(x0-4, y0, x0+4, y0);
						Ray ray = rayPool.get();
						bufferedScene.trace(ray);
						g.setFont(infoFont);
						if (ray.hit) {
							g.drawString(String.format("target: %.2f m", ray.distance), 5, height-18);
							g.drawString(String.format("[0x%08X] %s (%s)",
									ray.currentMaterial,
									ray.getCurrentBlock(),
									ray.getBlockExtraInfo()), 5, height-5);
						}
						Vector3d pos = scene.camera().getPosition();
						g.drawString(String.format("(%.1f, %.1f, %.1f)",
								pos.x, pos.y, pos.z), 5, 11);
						rayPool.dispose(ray);
					}
				}
				
				g.dispose();
				
				// repaint canvas
				canvas.repaint();
			} catch (IllegalStateException e) {
				logger.error("Unexpected exception while rendering back buffer", e);
			}
		}
	}

	/**
	 * Finalize the job. Fills in raster image with RGB color values
	 * corresponding to the collected samples.
	 * @param jobId
	 */
	void finalizeJob(int jobId) {
		finalized = true;
		double r=0, g=0, b=0;
		for (int x = 0; x < width[jobId]; ++x) {
			for (int y = 0; y < height[jobId]; ++y) {
				int xp = xoffset[jobId] + x;
				int yp = yoffset[jobId] + y;
				
				r = samples[jobId][x][y][0];
				g = samples[jobId][x][y][1];
				b = samples[jobId][x][y][2];
				
				if (bufferedScene.pathTrace()) {
					if (bufferedScene.gammaCorrection) {
						double corr = 1/bufferedScene.gamma;
						r = Math.pow(r, corr);
						g = Math.pow(g, corr);
						b = Math.pow(b, corr);
					}
				} else {
					r = Math.sqrt(r);
					g = Math.sqrt(g);
					b = Math.sqrt(b);
				}
				
				r = Math.min(1, r);
				g = Math.min(1, g);
				b = Math.min(1, b);
				
				bufferData[xp + yp * canvasWidth] = Color.getRGB(r, g, b);
			}
		}
	}
	
	private synchronized void waitOnWorkers() throws InterruptedException {
		while (finishedJobs.get() < NUM_JOBS)
			wait();
	}
	
	private synchronized void giveTickets() {
		bufferedScene.copyTransients(scene);
		int nextSpp = bufferedScene.spp + SPP;
		dumpNextFrame = nextSpp >= bufferedScene.getTargetSPP() ||
				bufferedScene.saveDumps() &&
				(nextSpp % bufferedScene.getDumpFrequency() == 0);
		finalizeBuffer = updateBuffer || dumpNextFrame;
		
		nextJob.set(0);
		finishedJobs.set(0);
		notifyAll();
	}

	/**
	 * Get a job from the job queue
	 * @return Next job Id
	 * @throws InterruptedException
	 */
	public int getNextJob() throws InterruptedException {
		int jobId = nextJob.getAndIncrement();
		if (jobId >= NUM_JOBS) {
			synchronized (this) {
				do {
					wait();
					jobId = nextJob.getAndIncrement();
				} while (jobId >= NUM_JOBS);
			}
		}
		return jobId;
	}
	
	/**
	 * Report finished job
	 */
	public void jobDone() {
		int finished = finishedJobs.incrementAndGet();
		if (finished >= NUM_JOBS) {
			synchronized (this) {
				notifyAll();
			}
		}
	}
	
	/**
	 * Save the current scene
	 * @param targetFile
	 * @throws InterruptedException
	 */
	public void saveScene(File targetFile) throws InterruptedException {
		
		try {
			synchronized (this) {
				waitOnWorkers();
				
				logger.info("Saving scene description " + targetFile.getName());
		
				// create backup of scene description
				backupFile(targetFile.getName());
				
				// synchronize the transients
				bufferedScene.copyTransients(scene);
				
				bufferedScene.saveSceneDescription(renderControls, targetFile);
				
				logger.info("Scene saved");
			}
			
			renderControls.sceneSaved();
		} catch (IOException e) {
			logger.warn("Failed to save scene. Reason: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Load a saved scene
	 * @param targetFile
	 * @throws IOException
	 * @throws SceneLoadingError
	 * @throws InterruptedException
	 */
	public void loadScene(File targetFile)
			throws IOException, SceneLoadingError, InterruptedException {
		
		synchronized (this) {
			waitOnWorkers();
	
			renderControls.setProgress("Loading scene", 0, 0, 1);
			
			scene.loadSceneDescription(renderControls, targetFile);
			
			// Update progress bar
			renderControls.setProgress("Rendering", scene.spp, 0,
					scene.getTargetSPP());
			
			bufferedScene.set(scene);
			
			updateCanvas();
		}
	}
	
	/**
	 * Save the current frame as a PNG image.
	 */
	public synchronized void saveFrame() {
		
		CenteredFileDialog fileDialog =
				new CenteredFileDialog(null, "Save Current Frame", FileDialog.SAVE);
		fileDialog.setDirectory(context.getSceneDirectory().getAbsolutePath());
		fileDialog.setFile(bufferedScene.name()+".png");
		fileDialog.setFilenameFilter(
				new FilenameFilter() {
					@Override
					public boolean accept(File dir, String name) {
						return name.toLowerCase().endsWith(".png");
					}
				});
		fileDialog.setVisible(true);
		File targetFile = fileDialog.getSelectedFile(".png");
		if (targetFile != null) {
			if (!targetFile.getName().endsWith(".png"))
				targetFile = new File(targetFile.getPath()+".png");
			if (targetFile.exists()) {
				Object[] options = {Messages.getString("Chunky.Cancel_lbl"), //$NON-NLS-1$
						Messages.getString("Chunky.AcceptOverwrite_lbl")}; //$NON-NLS-1$
				int n = JOptionPane.showOptionDialog(null,
						String.format(Messages.getString("Chunky.Confirm_overwrite_msg"), //$NON-NLS-1$
								targetFile.getName()),
						Messages.getString("Chunky.Confirm_overwrite_title"), //$NON-NLS-1$
						JOptionPane.YES_NO_OPTION,
						JOptionPane.WARNING_MESSAGE,
						null,
						options,
						options[0]);
				if (n != 1)
					return;
			}
			try {
				addWatermark();
				ImageIO.write(buffer, "png", targetFile);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	/**
	 * Change the canvas size
	 * @param width
	 * @param height
	 * @throws InterruptedException
	 */
	public synchronized void setCanvasSize(int width, int height)
		throws InterruptedException {

		if (width != canvasWidth || height != canvasHeight) {
			waitOnWorkers();
			
			synchronized (canvasMonitor) {
				canvasWidth = Math.max(MIN_CANVAS_WIDTH, width);
				canvasHeight = Math.max(MIN_CANVAS_HEIGHT, height);
				initBuffers();
			}
			
			scene.refresh();
		}
	}

	/**
	 * @return The current canvas width
	 */
	public int getCanvasWidth() {
		return canvasWidth;
	}

	/**
	 * @return The current canvas height
	 */
	public int getCanvasHeight() {
		return canvasHeight;
	}
	
	/**
	 * @return The current scene object
	 */
	public Scene scene() {
		return scene;
	}

	/**
	 * Add a render state listener
	 * @param listener
	 */
	public void addRenderStateListener(RenderStateListener listener) {
		synchronized (listeners) {
			listeners.add(listener);
		}
	}
	
	/**
	 * Remove a render state listener
	 * @param listener
	 */
	public void removeRenderStateListener(RenderStateListener listener) {
		synchronized (listeners) {
			listeners.remove(listener);
		}
	}
	
	/**
	 * Notify the listeners that the render state has changed
	 * @param pathTrace
	 * @param paused
	 */
	public void fireRenderStateEvent(boolean pathTrace, boolean paused) {
		synchronized (listeners) {
			for (RenderStateListener listener : listeners) {
				listener.renderStateChanged(pathTrace, paused);
			}
		}
	}

	/**
	 * Update the canvas
	 */
	public void updateCanvas() {
		if (!finalized)
			return;
		updateCanvas(scene.haveLoadedChunks() ? "" : "No chunks loaded!");
	}

	@Override
	public void drawBufferedImage(Graphics g, int width, int height) {
		synchronized (backBuffer) {
			g.drawImage(backBuffer, 0, 0, width, height, null);
		}
	}

	@Override
	public synchronized void setBufferFinalization(boolean flag) {
		if (flag != updateBuffer) {
			updateBuffer = flag;
			if (flag) {
				synchronized (scene) {
					if (!scene.pathTrace())
						scene.refresh();
				}
				logger.debug("buffer finalization enabled");
			} else {
				logger.debug("buffer finalization disabled");
			}
		}
	}

	/**
	 * @param world
	 * @param chunksToLoad
	 */
	public void loadChunks(World world, Collection<ChunkPosition> chunksToLoad) {
		scene.loadChunks(renderControls, world, chunksToLoad);
		scene.moveCameraToCenter();
		renderControls.show3DView();
	}

	/**
	 * @return The buffered scene object
	 */
	public Scene bufferedScene() {
		return bufferedScene;
	}

	/**
	 * @param jobId
	 * @return The job width
	 */
	public int getJobWidth(int jobId) {
		return width[jobId];
	}

	/**
	 * @param jobId
	 * @return The job height
	 */
	public int getJobHeight(int jobId) {
		return height[jobId];
	}

	/**
	 * @param jobId
	 * @return The Y-offset for the given job
	 */
	public int getXOffset(int jobId) {
		return xoffset[jobId];
	}

	/**
	 * @param jobId
	 * @return The X-offset for the given job
	 */
	public int getYOffset(int jobId) {
		return yoffset[jobId];
	}

	/**
	 * @param jobId
	 * @return The sample buffer for the given job
	 */
	public double[][][] getSampleBuffer(int jobId) {
		return samples[jobId];
	}
}

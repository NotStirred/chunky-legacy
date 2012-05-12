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
package se.llbit.chunky.main;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Collection;
import java.util.LinkedList;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileFilter;
import javax.vecmath.Matrix3d;
import javax.vecmath.Vector3d;

import org.jocl.Pointer;
import org.jocl.Sizeof;
import org.jocl.cl_device_id;
import org.jocl.cl_platform_id;

import se.llbit.chunky.math.Color;
import se.llbit.chunky.math.Ray;
import se.llbit.chunky.math.Ray.RayPool;
import se.llbit.chunky.meta.VectorPool;
import se.llbit.chunky.octree.Octree;
import se.llbit.chunky.world.ChunkPosition;
import se.llbit.chunky.world.World;
import se.llbit.resources.ImageLoader;

import static org.jocl.CL.*;

public class RenderController extends Thread {

	private static final int SEG_X = 6;
	private static final int SEG_Y = 6;
	private static final int NUM_JOBS = SEG_X * SEG_Y;
	private static final int SPP = 1;
	private static final int NUM_THREADS = 4;
	private static final int FRAME_SAVE_INTERVAL = 50;
	private Canvas3D canvas;
	private Thread[] workers = new Thread[NUM_THREADS];
	private BufferedImage buffer;
	private double[][][][] samples = new double[NUM_JOBS][][][];
	private int numSamples = 0;
	private int bufferWidth;
	private int bufferHeight;
	private int[] width = new int[NUM_JOBS];
	private int[] height = new int[NUM_JOBS];
	private int[] xoffset = new int[NUM_JOBS];
	private int[] yoffset = new int[NUM_JOBS];
	
	private static BufferedImage watermark = ImageLoader.get("watermark.png");
	
	private Octree octree;
	
	/**
	 * Bitmask for worker threads.
	 */
	private long tickets = 0;
	
	/**
	 * Bitmask for done tiles.
	 */
	private long done;
	
	public static final int CHUNKS_X = 5;
	public static final int CHUNKS_Z = CHUNKS_X;
	
	private Vector3d cameraPos = new Vector3d(0.5f, 80.5f, 0.5f);
	private Vector3d up = new Vector3d(0, 1, 0);
	
	private boolean monteCarlo = false;
	
	private Matrix3d bufferedTransform = new Matrix3d();
	private Vector3d bufferedCameraPos = new Vector3d();
	private boolean bufferedMonteCarlo;
	
	private Matrix3d cameraTransform = new Matrix3d();
	
	private boolean refresh = true;
	private double yaw = - Math.PI / 2;
	private double pitch = - Math.PI / 2;
	private RayPool[] rayPool;
	private VectorPool[] vectorPool;
	private Random[] random;
	private World world;
	
	private Chunk3DView view;
	private String frameName = "default";
	private boolean isReady = false;
	
	private double dof = 8;
	private double fov = 70;
	private double focalOffset = 2;
	
	private String skymapFileName;
	private long frameTime;
	
	public RenderController(World world, Chunk3DView view,
			Canvas3D canvas, Collection<ChunkPosition> selectedChunks) {
		super("Render Controller");
		
		this.view = view;
		this.world = world;
		
		octree = new Octree(13);
		
		this.canvas = canvas;
		
		rayPool = new RayPool[NUM_THREADS];
		vectorPool = new VectorPool[NUM_THREADS+1];
		random = new Random[NUM_THREADS+1];
		
		// init worker data pools
		long seed = System.currentTimeMillis();
		for (int i = 0; i < NUM_THREADS; ++i) {
			rayPool[i] = new Ray.RayPool();
			vectorPool[i] = new VectorPool();
			random[i] = new Random(seed + i);
		}
		vectorPool[NUM_THREADS] = new VectorPool();
		random[NUM_THREADS] = new Random(seed + NUM_THREADS);
		
		bufferedTransform.setIdentity();
		cameraTransform.setIdentity();
		
		skymapFileName = "sky.jpg";
		File sky = new File(skymapFileName);
		if (sky.exists()) {
			try {
				Octree.sky = ImageIO.read(sky);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		if (world.havePlayerPos()) {
			pitch = (Math.PI / 2) * ( (world.playerPitch() / 90) - 1);
			yaw = (Math.PI / 2) * ( -(world.playerYaw() / 90) + 1);
			cameraPos.x = world.playerPosX();
			cameraPos.y = world.playerPosY();
			cameraPos.z = world.playerPosZ();
		}
		
		boolean init = true;
		if (!selectedChunks.isEmpty()) {
			loadChunks(selectedChunks);
		} else {
			init = !loadView();
			if (init)
				loadChunks();
		}
		
		if (init) {
			updateTransforms();
			
			bufferWidth = canvas.getWidth();
			bufferHeight = canvas.getHeight();
			initBuffers();
		}
		
		// start worker threads
		for (int i = 0; i < NUM_THREADS; ++i) {
			workers[i] = new Render3DWorker(this, i);
			workers[i].start();
		}
		
		//setupOpenCL();
	}
	
	@SuppressWarnings("unused")
	private void setupOpenCL() {
		// don't want to do error checks
		setExceptionsEnabled(true);
		
		int[] num_platforms = new int[1];
		clGetPlatformIDs(0, null, num_platforms);
		
		if (num_platforms[0] == 0) {
			System.err.println("No OpenCL platforms available!");
			return;
		}
		
		cl_platform_id[] platforms = new cl_platform_id[num_platforms[0]];
		clGetPlatformIDs(platforms.length, platforms, null);
		
		for (int i = 0; i < platforms.length; ++i) {
			byte[] data = new byte[500];
			Pointer dataPtr = Pointer.to(data);
			long[] dataSize = new long[1];
			
			clGetPlatformInfo(platforms[i], CL_PLATFORM_NAME, 500, dataPtr, dataSize);
			String name = new String(data, 0, (int) dataSize[0] - 1);
			
			clGetPlatformInfo(platforms[i], CL_PLATFORM_VERSION, 500, dataPtr, dataSize);
			String version = new String(data, 0, (int) dataSize[0] - 1);
			
			System.out.println(String.format("Platform %d: %s (%s)", i, name, version));
		}
		
		int[] num_devices = new int[1];
		clGetDeviceIDs(platforms[0], CL_DEVICE_TYPE_ALL, 0, null, num_devices);
		
		if (num_devices[0] == 0) {
			System.err.println("No devices available for the platform!");
			return;
		}
		
		cl_device_id[] devices = new cl_device_id[num_devices[0]];
		clGetDeviceIDs(platforms[0], CL_DEVICE_TYPE_ALL, num_devices[0], devices, null);
		
		for (int i = 0; i < devices.length; ++i) {
			long[] cl_long = new long[1];
			int[] cl_uint = new int[1];
			byte[] data = new byte[500];
			Pointer dataPtr = Pointer.to(data);
			long[] dataSize = new long[1];
			clGetDeviceInfo(devices[i], CL_DEVICE_TYPE, Sizeof.cl_long, Pointer.to(cl_long), null);
			
			String deviceType = "Unknown";
			switch ((int) cl_long[0]) {
			case (int) CL_DEVICE_TYPE_CPU:
				deviceType = "CPU";
				break;
			case (int) CL_DEVICE_TYPE_GPU:
				deviceType = "GPU";
				break;
			case (int) CL_DEVICE_TYPE_ACCELERATOR:
				deviceType = "ACCELERATOR";
				break;
			case (int) CL_DEVICE_TYPE_DEFAULT:
				deviceType = "DEFAULT";
				break;
			}
			
			clGetDeviceInfo(devices[i], CL_DEVICE_NAME, 500, dataPtr, dataSize);
			String name = new String(data, 0, (int) dataSize[0] - 1);
			
			clGetDeviceInfo(devices[i], CL_DEVICE_MAX_COMPUTE_UNITS, Sizeof.cl_uint, Pointer.to(cl_uint), null);
			
			int computeUnits = cl_uint[0];
			
			clGetDeviceInfo(devices[i], CL_DEVICE_MAX_WORK_GROUP_SIZE, Sizeof.size_t, Pointer.to(cl_uint), null);
			
			int workGroupSize = cl_uint[0];

			System.out.println(String.format("Device %d: Type = %s", i, deviceType));
			System.out.println(String.format("Device %d: Name = %s", i, name));
			System.out.println(String.format("Device %d: Max compute units = %d", i, computeUnits));
			System.out.println(String.format("Device %d: Max work group size = %d", i, workGroupSize));
		}
	}

	private synchronized void waitOnRefreshRequest() throws InterruptedException {
		while (!monteCarlo && !refresh)
			wait();
		refresh = false;
	}
	
	private synchronized boolean shouldRefresh() {
		boolean value = refresh;
		refresh = false;
		return value;
	}
	
	public synchronized void refresh() {
		refresh = true;
		notifyAll();
	}
	
	public void run() {
		long totalSamples = 0;
		int prevNumSamples;
		try {
			updateBuffers();
			giveTickets();
			
			synchronized (this) {
				isReady = true;
				notifyAll();
			}

			while (!isInterrupted()) {
				
				if (numSamples == 0) {
					frameTime = 0;
				}
				
				long frameStart = System.currentTimeMillis();
				
				waitOnWorkers();
				numSamples += bufferedMonteCarlo ? SPP : 1;
				prevNumSamples = numSamples;

				if (bufferedMonteCarlo) {
					updateBuffers();
					if (shouldRefresh()) {
						numSamples = 0;
					}
					giveTickets();
					updateCanvas();
				} else {
					
					numSamples = 0;
					updateCanvas();
					waitOnRefreshRequest();
					updateBuffers();
					giveTickets();
				}
				
				totalSamples = prevNumSamples
					* ((long) (bufferWidth * bufferHeight));
				
				frameTime += System.currentTimeMillis() - frameStart;
				int seconds = (int) ((frameTime / 1000) % 60);
				int minutes = (int) ((frameTime / 60000) % 60);
				int hours = (int) (frameTime / 3600000);
				
				System.out.println(String.format("baked for %d hours, %d minutes, %d seconds",
						hours, minutes, seconds));
				System.out.println(String.format("%d samples per second",
						(int) (totalSamples / (frameTime / 1000.0))));
				System.out.println(String.format("%dk total samples",
						totalSamples / 1000));
				System.out.println(String.format("%d samples per pixel", prevNumSamples));
				
				if (prevNumSamples % FRAME_SAVE_INTERVAL == 0) {
					try {
						File pngFile = new File(frameName  + ".png");
						if (pngFile.exists()) {
							// try to create backup - it's not a biggie if we can't
							File bakFile = new File(frameName  + ".bak.png");
							if (bakFile.exists())
								bakFile.delete();
							pngFile.renameTo(new File(frameName + ".bak.png"));
						}
						File textFile = new File(frameName + ".txt");
						if (textFile.exists()) {
							// try to create backup - it's not a biggie if we can't
							File bakFile = new File(frameName  + ".bak.txt");
							if (bakFile.exists())
								bakFile.delete();
							textFile.renameTo(new File(frameName + ".bak.txt"));
						}
						saveFrame(frameName + ".png");
						PrintStream out = new PrintStream(new FileOutputStream(frameName + ".txt"));
						out.println(String.format("baked for %d hours, %d minutes, %02d seconds",
								hours, minutes, seconds));
						out.println(String.format("%dk total samples", totalSamples / 1000));
						out.println(String.format("%d samples per second",
								(int) (totalSamples / (frameTime / 1000.f))));
						out.println(String.format("%d samples per pixel", prevNumSamples));
						out.close();
						File dumpFile = new File(frameName + ".dump");
						if (dumpFile.exists()) {
							// try to create backup - it's not a biggie if we can't
							File bakFile = new File(frameName  + ".bak.dump");
							if (bakFile.exists())
								bakFile.delete();
							dumpFile.renameTo(new File(frameName + ".bak.dump"));
						}
						// create dump
						File viewFile = new File(frameName + ".cvf");
						if (!viewFile.exists())
							saveView(viewFile);
						else
							saveDump(frameName + ".dump");
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
			}
		} catch (InterruptedException e) {
		}
		
		for (int i = 0; i < NUM_THREADS; ++i) {
			workers[i].interrupt();
		}
	}
	
	private void saveFrame(String fileName) throws IOException {
		System.out.println("Saving frame");
		Graphics g = buffer.getGraphics();
		g.drawImage(watermark, buffer.getWidth() - watermark.getWidth(),
				buffer.getHeight() - watermark.getHeight(), null);
		g.dispose();
		ImageIO.write(buffer, "png", new File(fileName));
		System.out.println("Frame saved");
	}

	private void saveDump(String fileName) throws IOException {
		System.out.println("saving dump " + fileName);
		DataOutputStream out = new DataOutputStream(new FileOutputStream(fileName));
		out.writeInt(bufferWidth);
		out.writeInt(bufferHeight);
		out.writeInt(numSamples);
		out.writeLong(frameTime);
		double[][][] sampleBuffer = new double[bufferWidth][bufferHeight][3];
		for (int jobId = 0; jobId < NUM_JOBS; ++jobId) {
			for (int x = 0; x < width[jobId]; ++x) {
				for (int y = 0; y < height[jobId]; ++y) {
					for (int i = 0; i < 3; ++i)
						sampleBuffer[x + xoffset[jobId]][y + yoffset[jobId]][i] =
							samples[jobId][x][y][i];
				}
			}
		}
		for (int x = 0; x < bufferWidth; ++x) {
			for (int y = 0; y < bufferHeight; ++y) {
				for (int i = 0; i < 3; ++i) {
					out.writeDouble(sampleBuffer[x][y][i]);
				}
			}
		}
		out.close();
		System.out.println("dump saved");
	}
	
	private void loadDump(String fileName) throws IOException {
		System.out.println("loading dump " + fileName);
		DataInputStream in = new DataInputStream(new FileInputStream(fileName));
		int dumpWidth = in.readInt();
		int dumpHeight= in.readInt();
		if (dumpWidth != bufferWidth || dumpHeight != bufferHeight) {
			System.out.println("Dump discarded!");
			in.close();
			return;
		}
		numSamples = in.readInt();
		frameTime = in.readLong();
		double[][][] sampleBuffer = new double[bufferWidth][bufferHeight][3];
		for (int x = 0; x < bufferWidth; ++x) {
			for (int y = 0; y < bufferHeight; ++y) {
				for (int i = 0; i < 3; ++i) {
					sampleBuffer[x][y][i] = in.readDouble();
				}
			}
		}
		for (int jobId = 0; jobId < NUM_JOBS; ++jobId) {
			for (int x = 0; x < width[jobId]; ++x) {
				for (int y = 0; y < height[jobId]; ++y) {
					for (int i = 0; i < 3; ++i)
						samples[jobId][x][y][i] =
							sampleBuffer[x + xoffset[jobId]][y + yoffset[jobId]][i];
				}
			}
		}
		in.close();
		giveTickets();
		for (int jobId = 0; jobId < NUM_JOBS; ++jobId) {
			finalizeJob(jobId);
		}
		updateCanvas();
		System.out.println("dump loaded");
	}

	private void loadChunks() {
		int camx = (int) Math.floor(cameraPos.x);
		int camz = (int) Math.floor(cameraPos.z);
		camx /= 16;
		camz /= 16;
		
		Collection<ChunkPosition> chunksToLoad = new LinkedList<ChunkPosition>();
		
		for (int x = 0; x < CHUNKS_X; ++x) {
			for (int z = 0; z < CHUNKS_Z; ++z) {
				int chunkx = camx + x - CHUNKS_X/2;
				int chunkz = camz + z - CHUNKS_Z/2;
				ChunkPosition cp = ChunkPosition.get(chunkx, chunkz);
				if (world.getChunk(cp).isNullChunk())
					continue;
				
				chunksToLoad.add(cp);
			}
		}
		
		loadChunks(chunksToLoad);
	}

	private void loadChunks(Collection<ChunkPosition> chunksToLoad) {
		canvas.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
		System.out.println("Loading chunks...");
		octree.loadChunks(world, chunksToLoad);
		canvas.setCursor(Cursor.getDefaultCursor());
	}

	private void initBuffers() {
		int h = bufferHeight/SEG_Y;
		int w = bufferWidth/SEG_X;
		
		for (int y = 0; y < SEG_Y; ++y) {
			for (int x = 0; x < SEG_X; ++x) {
				int i = x + y * SEG_X;
				xoffset[i] = x * w;
				yoffset[i] = y * h;
				
				if (x < SEG_X-1)
					width[i] = w;
				else
					width[i] = bufferWidth - xoffset[i];
				
				if (y < SEG_Y-1)
					height[i] = h;
				else
					height[i] = bufferHeight - yoffset[i];
			}
		}

		for (int i = 0; i < NUM_JOBS; ++i) {
			samples[i] = new double[width[i]][height[i]][3];
		}
		
		buffer = new BufferedImage(bufferWidth, bufferHeight,
				BufferedImage.TYPE_4BYTE_ABGR);
	}
	
	private void updateBuffers() {
		bufferedTransform.set(cameraTransform);
		bufferedCameraPos.set(cameraPos);
		bufferedMonteCarlo = monteCarlo;
	}
	
	public synchronized void updateCanvas() {
		if (canvas.isDisplayable()) {
			try {
				Graphics g = canvas.getGraphics();
				g.drawImage(buffer,
						0, 0, canvas.getWidth(), canvas.getHeight(),
						0, 0, bufferWidth, bufferHeight, null);
//				doLensTest(g, .5, 0);
//				doLensTest(g, .3, 0);
//				doLensTest(g, .2, 0);
//				doLensTest(g, .1, 0);
//				doLensTest(g, -.1, 0);
//				doLensTest(g, -.2, 0);
//				doLensTest(g, -.3, 0);
//				doLensTest(g, -.5, 0);
				g.dispose();
				canvas.update();
			} catch (IllegalStateException e) {
				
			}
		}
	}

	private static final double gamma = 1.2;
	private synchronized void finalizeJob(int jobId) {
		for (int x = 0; x < width[jobId]; ++x) {
			for (int y = 0; y < height[jobId]; ++y) {
				if (!bufferedMonteCarlo) {
					samples[jobId][x][y][0] = Math.min(1.f, samples[jobId][x][y][0]);
					samples[jobId][x][y][1] = Math.min(1.f, samples[jobId][x][y][1]);
					samples[jobId][x][y][2] = Math.min(1.f, samples[jobId][x][y][2]);
					buffer.setRGB(xoffset[jobId] + x, yoffset[jobId] + y,
							Color.getRGB(samples[jobId][x][y]));
				} else {
					double rv = Math.pow(Math.min(1, gamma * samples[jobId][x][y][0]), 1/1.8);
					double gv = Math.pow(Math.min(1, gamma * samples[jobId][x][y][1]), 1/1.8);
					double bv = Math.pow(Math.min(1, gamma * samples[jobId][x][y][2]), 1/1.8);
//					double rv = Math.min(1, gamma * samples[jobId][x][y][0]);
//					double gv = Math.min(1, gamma * samples[jobId][x][y][1]);
//					double bv = Math.min(1, gamma * samples[jobId][x][y][2]);
					buffer.setRGB(xoffset[jobId] + x, yoffset[jobId] + y,
							Color.getRGB(rv, gv, bv));
				}
			}
		}
	}
	
	private synchronized void waitOnWorkers() throws InterruptedException {
		long updated = 0;
		while (true) {
			for (int jobId = 0; jobId < NUM_JOBS; ++jobId) {
				long ticket = 1L<<jobId;
				if ((done & ticket) != 0 && (updated & ticket) == 0) {
					updated = updated | ticket;
					finalizeJob(jobId);
				}
			}

			if (done != (1L<<NUM_JOBS) - 1)
				wait();
			else
				break;
		}
	}
	
	private synchronized void giveTickets() {
		tickets = (1L<<NUM_JOBS) - 1;
		done = 0;
		notifyAll();
	}

	public final synchronized int getTicket() throws InterruptedException {
		while (true) {
			if (tickets != 0) {
				for (int jobId = 0; jobId < NUM_JOBS; ++jobId) {
					long ticket = 1L<<jobId;
					if ((tickets & ticket) != 0) {
						tickets = tickets ^ ticket;
						return jobId;
					}
				}
			}
		
			wait();
		}
	}
	
	public final synchronized void jobDone(int workerId) {
		done = done | (1L<<workerId);
		notifyAll();
	}
	
	private boolean simDof = true;
	public final void work(int workerId, int jobId) {

		Vector3d d = vectorPool[workerId].get();
		Vector3d ro = vectorPool[workerId].get();
		double aspect = bufferWidth / (double) bufferHeight;
		double fovTan = Math.tan((fov / 360) * (2 * Math.PI));
		
		Ray ray = rayPool[workerId].get();

		double[] sample = new double[3];
		
		if (bufferedMonteCarlo) {
			
			for (int x = 0; x < width[jobId]; ++x) {
				for (int y = 0; y < height[jobId]; ++y) {
					sample[0] = sample[1] = sample[2] = 0;
					for (int i = 0; i < SPP; ++i) {
						double oy = 2 * random[workerId].nextDouble();
						double ox = 2 * random[workerId].nextDouble();
						if (oy < 1)
							oy = Math.sqrt(oy) - 1;
						else
							oy = 1 - Math.sqrt(2 - oy);
						if (ox < 1)
							ox = Math.sqrt(ox) - 1;
						else
							ox = 1 - Math.sqrt(2 - ox);
						
						if (simDof) {
							// image plane coordinates flipped to account for the flipped image
							doLens(workerId, d, ro, aspect,
									fovTan * (.5 - (y + yoffset[jobId] + oy) / bufferHeight),
									aspect * fovTan * (-.5 + (x + xoffset[jobId] + ox) / bufferWidth));
							bufferedTransform.transform(d);
							bufferedTransform.transform(ro);
							ro.add(bufferedCameraPos);
							ray.set(ro, d);
						} else {
							d.set(fovTan * (-.5 + (y + yoffset[jobId] + oy) / bufferHeight),
									-1, aspect * fovTan * (.5 - (x + xoffset[jobId] + ox) / bufferWidth));
							d.normalize();
							bufferedTransform.transform(d);
							ray.set(bufferedCameraPos, d);
						}
						
						octree.pathTrace(ray,
								rayPool[workerId], vectorPool[workerId],
								random[workerId]);

						sample[0] += ray.color[0];
						sample[1] += ray.color[1];
						sample[2] += ray.color[2];
					}
					double sinv = 1.0 / (numSamples + SPP);
					samples[jobId][x][y][0] = (samples[jobId][x][y][0] * numSamples + sample[0]) * sinv;
					samples[jobId][x][y][1] = (samples[jobId][x][y][1] * numSamples + sample[1]) * sinv;
					samples[jobId][x][y][2] = (samples[jobId][x][y][2] * numSamples + sample[2]) * sinv;
				}
			}
				
		} else {
			

			for (int x = 0; x < width[jobId]; ++x) {
				for (int y = 0; y < height[jobId]; ++y) {
					d.set(fovTan * (-.5 + (1.f * (y + yoffset[jobId])) / bufferHeight),
							-1, fovTan * aspect * (.5 - (double) (x + xoffset[jobId]) / bufferWidth));
					d.normalize();
					bufferedTransform.transform(d);
					
					ray.set(bufferedCameraPos, d);
					octree.quickTrace(ray);
						
					samples[jobId][x][y][0] = ray.color[0];
					samples[jobId][x][y][1] = ray.color[1];
					samples[jobId][x][y][2] = ray.color[2];
				}
			}

		}
		
		rayPool[workerId].dispose(ray);
		vectorPool[workerId].dispose(d);
		vectorPool[workerId].dispose(ro);
	}

	/**
	 * Calculate the ray through a lens
	 * 
	 * @param d
	 * @param aspect
	 * @param x x-coordinate of ray origin
	 * @param z z-coordinate of ray origin
	 */
	private void doLens(int workerId, Vector3d d, Vector3d i, double aspect, double x, double z) {
		d.set(-x, -1, -z);
		d.scale(focalOffset);
		
		// at the focal offset we want the distance to a CoC of X to be equal to dof
		double X = .01;
		double aperture = Math.sqrt((X / dof) * focalOffset);
		
		double rx, rz;
		while (true) {
			rx = 2 * random[NUM_THREADS].nextDouble() - 1;
			rz = 2 * random[NUM_THREADS].nextDouble() - 1;
			double s = rx*rx + rz*rz;
			if (s > Ray.EPSILON && s <= 1) {
				rx *= aperture;
				rz *= aperture;
				break;
			}
		}

		i.set(rx, 0, rz);
		d.sub(i);
		d.normalize();
	}
	
	@SuppressWarnings("unused")
	private void doLensTest(Graphics g, double x, double z) {
		double radius = .05;
		double lensOffset = .02;
		double lensD = radius;
		double offset2 = lensOffset + lensD;
		double filmWidth = .035;
		double c1 = -lensOffset - radius;
		double c2 = -offset2 + radius;
		double n1 = 1.5;
		double aperture_w = 0.03;
		double rx;
		double rz;
		double B, C, discSqrt;
		double t0, t1, t2;
		double n1n2, radicand;
		
		int w = canvas.getWidth()-1;
		int h = canvas.getHeight()-1;
		double scale = 2;
		
		Vector3d o = vectorPool[0].get();
		Vector3d n = vectorPool[0].get();
		Vector3d i = vectorPool[0].get();
		Vector3d i0 = vectorPool[0].get();
		Vector3d d = vectorPool[0].get();
		Vector3d d2 = vectorPool[0].get();
		
		while (true) {
			rx = 2 * random[NUM_THREADS].nextDouble() - 1;
			rz = 2 * random[NUM_THREADS].nextDouble() - 1;
			double s = rx*rx + rz*rz;
			if (s > Ray.EPSILON && s <= 1) {
				s = Math.sqrt(s);
				rx *= aperture_w;
				rz *= aperture_w;
				break;
			}
		}

		i0.set(filmWidth*x, 0, filmWidth*z);
		d.set(rx - i0.x, -lensOffset, - i0.z);
		d.normalize();
		
		g.setColor(java.awt.Color.green);
		g.drawArc((int) Math.round(lensOffset * scale * w), h/2 - (int) Math.round(radius * scale * h),
				(int) Math.round(2*radius * scale * w), (int) Math.round(2*radius * scale * h), 90, 180);
		g.drawArc((int) Math.round((offset2 - 2*radius) * scale * w), h/2 - (int) Math.round(radius * scale * h),
				(int) Math.round(2*radius * scale * w), (int) Math.round(2*radius * scale * h), 270, 180);
		
		// BACK surface
		o.set(i0.x, i0.y - c1, i0.z);
		
		B = 2 * d.dot(o);
		C = o.dot(o) - radius*radius;
		radicand = B*B - 4*C;
		if (radicand < Ray.EPSILON)
			return;
		discSqrt = Math.sqrt(radicand);
		if (B < 0)
			t0 = (-B - discSqrt) / 2;
		else
			t0 = (-B + discSqrt) / 2;
		
		if (t0 <= 0 || t0 == Double.POSITIVE_INFINITY) {
			return;
		}
		
		i.x = i0.x + d.x*t0;
		i.y = i0.y + d.y*t0;
		i.z = i0.z + d.z*t0;
		
		g.setColor(java.awt.Color.red);
		g.drawLine((int) Math.round(-i0.y * scale * w), h/2 + (int) Math.round(i0.x * scale * h),
				(int) Math.round(-i.y * scale * w), h/2 + (int) Math.round(i.x * scale * h));
		
		n.set(i.x, i.y - c1, i.z);
		n.normalize();
		
		n1n2 = 1 / n1;
		t1 = -n.dot(d);
		radicand = 1 - n1n2*n1n2 * (1 - t1*t1);
		if (radicand < Ray.EPSILON) {
			return;
		}
		t2 = Math.sqrt(radicand);
		if (t1 > 0) {
			d2.x = n1n2*d.x + (n1n2*t1 - t2)*n.x;
			d2.y = n1n2*d.y + (n1n2*t1 - t2)*n.y;
			d2.z = n1n2*d.z + (n1n2*t1 - t2)*n.z;
		} else {
			d2.x = n1n2*d.x - (n1n2*t1 - t2)*n.x;
			d2.y = n1n2*d.y - (n1n2*t1 - t2)*n.y;
			d2.z = n1n2*d.z - (n1n2*t1 - t2)*n.z;
		}
		
		d2.normalize();
		d.set(d2);
		
		// FRONT surface
		i0.set(i);
		o.set(i0.x, i0.y - c2, i0.z);
		
		B = 2 * d.dot(o);
		C = o.dot(o) - radius*radius;
		radicand = B*B - 4*C;
		if (radicand < Ray.EPSILON)
			return;
		discSqrt = Math.sqrt(radicand);
		if (B < 0)
			t0 = (-B - discSqrt) / 2;
		else
			t0 = (-B + discSqrt) / 2;
		
		if (t0 <= 0 || t0 == Double.POSITIVE_INFINITY) {
			return;
		}
		
		i.x = i0.x + d.x*t0;
		i.y = i0.y + d.y*t0;
		i.z = i0.z + d.z*t0;
		
		g.setColor(java.awt.Color.red);
		g.drawLine((int) Math.round(-i0.y * scale * w), h/2 + (int) Math.round(i0.x * scale * h),
				(int) Math.round(-i.y * scale * w), h/2 + (int) Math.round(i.x * scale * h));
		
		n.set(-i.x, c2 - i.y, -i.z);
		n.normalize();
		
		n1n2 = 1.5;
		t1 = -n.dot(d);
		radicand = 1 - n1n2*n1n2 * (1 - t1*t1);
		if (radicand < Ray.EPSILON) {
			return;
		}
		t2 = Math.sqrt(radicand);
		if (t1 > 0) {
			d2.x = n1n2*d.x + (n1n2*t1 - t2)*n.x;
			d2.y = n1n2*d.y + (n1n2*t1 - t2)*n.y;
			d2.z = n1n2*d.z + (n1n2*t1 - t2)*n.z;
		} else {
			d2.x = n1n2*d.x - (n1n2*t1 - t2)*n.x;
			d2.y = n1n2*d.y - (n1n2*t1 - t2)*n.y;
			d2.z = n1n2*d.z - (n1n2*t1 - t2)*n.z;
		}
		
		d2.normalize();
		d.set(d2);
		
		t0 = 2;
		i0.set(i);
		i.x = i0.x + d.x*t0;
		i.y = i0.y + d.y*t0;
		i.z = i0.z + d.z*t0;
		
		g.setColor(java.awt.Color.red);
		g.drawLine((int) Math.round(-i0.y * scale * w), h/2 + (int) Math.round(i0.x * scale * h),
				(int) Math.round(-i.y * scale * w), h/2 + (int) Math.round(i.x * scale * h));
		
		vectorPool[0].dispose(o);
		vectorPool[0].dispose(n);
		vectorPool[0].dispose(i0);
		vectorPool[0].dispose(i);
		vectorPool[0].dispose(d);
		vectorPool[0].dispose(d2);
	}

	static Matrix3d tmpTransform = new Matrix3d();
	
	/**
	 * Update the camera and world transformation matrices.
	 */
	private synchronized void updateTransforms() {
		tmpTransform.rotZ(pitch);
		cameraTransform.rotY(yaw);
		cameraTransform.mul(tmpTransform);
		
		refresh();
	}
	
	/**
	 * Toggle Monte Carlo path tracing.
	 */
	public synchronized void toggleMonteCarlo() {
		monteCarlo = !monteCarlo;
		refresh();
	}
	
	public synchronized void setMonteCarlo(boolean value) {
		if (value != monteCarlo) {
			monteCarlo = value;
			refresh();
		}
	}
	
	public synchronized void moveForward(float v) {
		Vector3d d = vectorPool[NUM_THREADS].get(0, -1, 0);
		cameraTransform.transform(d);
		cameraPos.scaleAdd(v, d, cameraPos);
		vectorPool[NUM_THREADS].dispose(d);
		
		refresh();
	}
	
	public synchronized void moveBackward(float v) {
		Vector3d d = vectorPool[NUM_THREADS].get(0, -1, 0);
		cameraTransform.transform(d);
		cameraPos.scaleAdd(-v, d, cameraPos);
		vectorPool[NUM_THREADS].dispose(d);
		
		refresh();
	}
	
	public synchronized void moveUp(float v) {
		cameraPos.scaleAdd(v, up, cameraPos);
		
		refresh();
	}
	
	public synchronized void moveDown(float v) {
		cameraPos.scaleAdd(-v, up, cameraPos);
		
		refresh();
	}
	
	public synchronized void strafeLeft(float v) {
		Vector3d d = vectorPool[NUM_THREADS].get(1, 0, 0);
		tmpTransform.rotY(yaw);
		tmpTransform.transform(d);
		Vector3d right = vectorPool[NUM_THREADS].get();
		right.cross(up, d);
		cameraPos.scaleAdd(-v, right, cameraPos);
		vectorPool[NUM_THREADS].dispose(right);
		vectorPool[NUM_THREADS].dispose(d);
		
		refresh();
	}
	
	public synchronized void strafeRight(float v) {
		Vector3d d = vectorPool[NUM_THREADS].get(1, 0, 0);
		tmpTransform.rotY(yaw);
		tmpTransform.transform(d);
		Vector3d right = vectorPool[NUM_THREADS].get();
		right.cross(up, d);
		cameraPos.scaleAdd(v, right, cameraPos);
		vectorPool[NUM_THREADS].dispose(right);
		vectorPool[NUM_THREADS].dispose(d);
		
		refresh();
	}
	
	public synchronized void rotateView(double yaw, double pitch) {
		double fovRad = (fov / 360) * (2 * Math.PI);
		this.yaw += yaw * fovRad;
		this.pitch += pitch * fovRad;
		
		this.pitch = Math.min(0, this.pitch);
		this.pitch = Math.max(-Math.PI, this.pitch);
		
		if (this.yaw > Math.PI * 2)
			this.yaw -= Math.PI * 2;
		else if (this.yaw < -Math.PI * 2)
			this.yaw += Math.PI * 2;
		
		updateTransforms();
	}
	
	public synchronized void saveView() {
		
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setFileFilter(new FileFilter() {
			@Override
			public String getDescription() {
				return "Chunk View Files";
			}
			@Override
			public boolean accept(File file) {
				return file.isDirectory() || file.getName().endsWith(".cvf");
			}
		});
		fileChooser.setSelectedFile(new File(world.getWorldDirectory().getName()+".cvf"));
		fileChooser.setDialogTitle("Save View");
		fileChooser.setCurrentDirectory(new File(System.getProperty("user.dir")));
		fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		int result = fileChooser.showSaveDialog(null);
		if (result == JFileChooser.APPROVE_OPTION) {
			File targetFile = fileChooser.getSelectedFile();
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
				saveView(targetFile);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	private void saveView(File targetFile) throws IOException {
		System.out.println("Saving view " + targetFile.getName());
		frameName = targetFile.getName();
		if (frameName.endsWith(".cvf"))
			frameName = frameName.substring(0, frameName.length()-4);
		DataOutputStream out = new DataOutputStream(new FileOutputStream(targetFile));
		out.writeInt(0);// version
		out.writeInt(bufferWidth);
		out.writeInt(bufferHeight);
		out.writeDouble(cameraPos.x);
		out.writeDouble(cameraPos.y);
		out.writeDouble(cameraPos.z);
		out.writeDouble(pitch);
		out.writeDouble(yaw);
		out.writeDouble(octree.getSunPitch());
		out.writeDouble(octree.getSunYaw());
		out.writeDouble(fov);
		out.writeDouble(dof);
		out.writeDouble(focalOffset);
		out.writeBoolean(octree.emittersEnabled);
		out.writeBoolean(octree.directLightEnabled);
		out.writeUTF(skymapFileName);
		
		Collection<ChunkPosition> loadedChunks = octree.loadedChunks();
		out.writeInt(loadedChunks.size());
		for (ChunkPosition cp : loadedChunks) {
			out.writeInt(cp.x);
			out.writeInt(cp.z);
		}
		out.close();
		System.out.println("View saved");
		saveDump(frameName + ".dump");
	}
	
	public synchronized void loadChunkView() {
		try {
			waitOnWorkers();
			loadView();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private synchronized boolean loadView() {
		
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setFileFilter(new FileFilter() {
			@Override
			public String getDescription() {
				return "Chunk View Files";
			}
			@Override
			public boolean accept(File file) {
				return file.isDirectory() || file.getName().endsWith(".cvf");
			}
		});
		fileChooser.setDialogTitle("Open View");
		fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		fileChooser.setCurrentDirectory(new File(System.getProperty("user.dir")));
		int result = fileChooser.showOpenDialog(null);
		if (result == JFileChooser.APPROVE_OPTION) {
			File targetFile = fileChooser.getSelectedFile();
			try {
				frameName = targetFile.getName();
				if (frameName.endsWith(".cvf"))
					frameName = frameName.substring(0, frameName.length()-4);
				DataInputStream in = new DataInputStream(new FileInputStream(targetFile));
				int version = in.readInt();
				int width = in.readInt();
				int height = in.readInt();
				canvas.setPreferredSize(new Dimension(width, height));
				bufferWidth = width;
				bufferHeight = height;
				view.pack();
				
				cameraPos.x = in.readDouble();
				cameraPos.y = in.readDouble();
				cameraPos.z = in.readDouble();
				pitch = in.readDouble();
				yaw = in.readDouble();
				octree.setSunPitch(in.readDouble());
				octree.setSunYaw(in.readDouble());
				fov = in.readDouble();
				dof = in.readDouble();
				focalOffset = in.readDouble();
				octree.emittersEnabled = in.readBoolean();
				octree.directLightEnabled = in.readBoolean();
				octree.sky = ImageIO.read(new File(in.readUTF()));
				
				Collection<ChunkPosition> chunksToLoad = new LinkedList<ChunkPosition>();
				int nChunks = in.readInt();
				for (int i = 0; i < nChunks; ++i) {
					int x = in.readInt();
					int z = in.readInt();
					chunksToLoad.add(ChunkPosition.get(x, z));
				}
				in.close();

				monteCarlo = true;
				updateTransforms();
				initBuffers();
				updateBuffers();
				try {
					loadDump(frameName + ".dump");
					refresh = false;
				} catch (IOException e) {
					System.out.println("Could not load dump");
				}
				loadChunks(chunksToLoad);
				return true;
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return false;
	}

	public synchronized void savePNG() {
		
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setFileFilter(new FileFilter() {
			@Override
			public String getDescription() {
				return "PNG image files";
			}
			@Override
			public boolean accept(File file) {
				return file.isDirectory() || file.getName().endsWith(".png");
			}
		});
		fileChooser.setSelectedFile(new File(world.getWorldDirectory().getName()+".png"));
		fileChooser.setDialogTitle("Save PNG");
		fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		int result = fileChooser.showSaveDialog(null);
		if (result == JFileChooser.APPROVE_OPTION) {
			File targetFile = fileChooser.getSelectedFile();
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
				ImageIO.write(buffer, "png", targetFile);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public synchronized void setSunYaw(double value) {
		octree.setSunYaw(value);
		refresh();
	}

	public synchronized void setSunPitch(double value) {
		octree.setSunPitch(value);
		refresh();
	}

	/**
	 * Wait until the render controller is ready to start rendering.
	 * @throws InterruptedException 
	 */
	public synchronized void waitReady() throws InterruptedException {
		while (!isReady)
			wait();
	}

	public double getSunYaw() {
		return octree.getSunYaw();
	}
	
	public double getSunPitch() {
		return octree.getSunPitch();
	}

	public synchronized void setCanvasSize(int width, int height) throws InterruptedException {
		waitOnWorkers();
		bufferWidth = width;
		bufferHeight = height;
		initBuffers();
		canvas.setPreferredSize(new Dimension(width, height));
		view.pack();
		refresh();
	}
	
	/**
	 * Set depth of field.
	 * 
	 * @param value
	 */
	public synchronized void setDof(double value) {
		dof = value;
		refresh();
	}
	
	public double getDof() {
		return dof;
	}
	
	/**
	 * Set field of view in degrees.
	 * 
	 * @param value
	 */
	public synchronized void setFov(double value) {
		fov = value;
		refresh();
	}
	
	public double getFov() {
		return fov;
	}
	
	public synchronized void setFocalOffset(double value) {
		focalOffset = value*value;
		refresh();
	}
	
	public double getFocalOffset() {
		return focalOffset;
	}

	public void setEmitters(boolean value) {
		if (value != octree.emittersEnabled) {
			octree.emittersEnabled = value;
			refresh();
		}
	}

	public void setDirectLight(boolean value) {
		if (value != octree.directLightEnabled) {
			octree.directLightEnabled = value;
			refresh();
		}
	}

	public synchronized void setSkyMap(File selectedFile) throws IOException {
		skymapFileName = selectedFile.getPath();
		octree.sky = ImageIO.read(selectedFile);
		refresh();
	}
}

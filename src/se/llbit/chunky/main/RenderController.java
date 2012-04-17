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
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Random;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileFilter;
import javax.vecmath.Matrix3f;
import javax.vecmath.Vector3f;

import org.jocl.Pointer;
import org.jocl.Sizeof;
import org.jocl.cl_device_id;
import org.jocl.cl_platform_id;

import se.llbit.chunky.meta.Color;
import se.llbit.chunky.meta.Ray;
import se.llbit.chunky.meta.Ray.RayPool;
import se.llbit.chunky.meta.VectorPool;
import se.llbit.chunky.octree.Octree;
import se.llbit.chunky.world.Block;
import se.llbit.chunky.world.BlockType;
import se.llbit.chunky.world.Chunk;
import se.llbit.chunky.world.ChunkPosition;
import se.llbit.chunky.world.World;

import static org.jocl.CL.*;

public class RenderController extends Thread {

	private static final int SEG_X = 5;
	private static final int SEG_Y = 5;
	private static final int NUM_JOBS = SEG_X * SEG_Y;
	private static final int SAMPLES_PER_JOB = 10000;
	private static final int RAYS_PER_SAMPLE = 1;
    private static final int NUM_THREADS = 8;
    private Canvas3D canvas;
    private Thread[] workers = new Thread[NUM_THREADS];
    private BufferedImage buffer;
    private float[][][][] samples = new float[NUM_JOBS][][][];
    private int[][][] numsamples = new int[NUM_JOBS][][];
    private int canvasWidth;
    private int canvasHeight;
    private int[] width = new int[NUM_JOBS];
    private int[] height = new int[NUM_JOBS];
    private int[] xoffset = new int[NUM_JOBS];
    private int[] yoffset = new int[NUM_JOBS];
    
    private Octree octree;
    
    /**
     * Bitmask for worker threads.
     */
    private long tickets;
    
    /**
     * Bitmask for done tiles.
     */
    private int done;
    
    public static final int CHUNKS_X = 5;
    public static final int CHUNKS_Z = CHUNKS_X;
    
    private Vector3f cameraPos = new Vector3f(0.5f, 80.5f, 0.5f);
    private Vector3f up = new Vector3f(0, 1, 0);
    
    private boolean monteCarlo = false;
    
    private Matrix3f bufferedTransform = new Matrix3f();
    private Vector3f bufferedCameraPos = new Vector3f();
    private boolean bufferedMonteCarlo;
    
    private Matrix3f cameraTransform = new Matrix3f();
    
    private boolean refresh = true;
    private float yaw = 0;
    private float pitch = 0;
    private RayPool[] rayPool;
    private VectorPool[] vectorPool;
    private Random[] random;
	private World world;
	
	private Set<ChunkPosition> loadedChunks = new HashSet<ChunkPosition>();
    private Chunk3DView view;
    
    public RenderController(World world, Chunk3DView view,
            Canvas3D canvas, Collection<ChunkPosition> selectedChunks) {
        super("Render Controller");
        
        this.view = view;
        this.world = world;
        
        updateTransforms();
        
        octree = new Octree(13);
        
        this.canvas = canvas;
        
        rayPool = new RayPool[NUM_THREADS];
        vectorPool = new VectorPool[NUM_THREADS+1];
        random = new Random[NUM_THREADS];
        
        if (!selectedChunks.isEmpty()) {
            loadChunks(selectedChunks);
        } else {
            if (!loadView())
                loadChunks();
        }
        
        // start worker threads
        long seed = System.currentTimeMillis();
        for (int i = 0; i < NUM_THREADS; ++i) {
            rayPool[i] = new Ray.RayPool();
            vectorPool[i] = new VectorPool();
            random[i] = new Random(seed + i);
            workers[i] = new Render3DWorker(this, i);
            workers[i].start();
        }
        vectorPool[NUM_THREADS] = new VectorPool();
        
        //setupOpenCL();
    }
    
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
    
    public synchronized void refresh() {
        refresh = true;
        notifyAll();
    }
    
    public void run() {
    	long totalSamples = 0;
    	int frameCounter = 0;
    	long frameStart = System.currentTimeMillis();
    	int frameSamples;
        try {
            while (!isInterrupted()) {

            	//loadChunks();
                waitOnRefreshRequest();
                
                updateBuffers();
                
                if (!bufferedMonteCarlo) {
                	frameCounter = 0;
                	totalSamples = 0;
                	frameSamples = canvasWidth * canvasHeight;
                } else {
                	frameSamples = SAMPLES_PER_JOB * NUM_JOBS;
                }
                if (frameCounter == 0) {
                	frameStart = System.currentTimeMillis();
                }
                
                giveTickets();
                waitOnWorkers();
                updateCanvas();
                
                
                totalSamples += frameSamples;
                frameCounter += 1;
                
                if (frameCounter % 10 == 0) {
                	long frameMillis = System.currentTimeMillis() - frameStart;
                    int seconds = (int) ((frameMillis / 1000) % 60);
                    int minutes = (int) ((frameMillis / 60000) % 60);
                    int hours = (int) (frameMillis / 3600000);
                    
                    System.out.println(String.format("baked for %d hours, %d minutes, %d seconds (frame %d)",
                    		hours, minutes, seconds, frameCounter));
                    System.out.println(String.format("%d samples per second",
                            (int) (totalSamples / (frameMillis / 1000.f))));
    		    System.out.println(String.format("%dk total samples",
				totalSamples / 1000));
                    System.out.println(String.format("%.2f samples per pixel",
                    		(totalSamples / (float) (canvasWidth * canvasHeight))));
                    
                    if (frameCounter % 1000 == 0) {
                    	try {
    						ImageIO.write(buffer, "png", new File("frame" + frameCounter + ".png"));
    						PrintStream out = new PrintStream(new FileOutputStream("frame" + frameCounter + ".txt"));
    						out.println(String.format("baked for %d hours, %d minutes, %02d seconds (frame %d)",
    	                    		hours, minutes, seconds, frameCounter));
    						out.println(String.format("%dk total samples", totalSamples / 1000));
    	                    out.println(String.format("%d samples per second",
    	                            (int) (totalSamples / (frameMillis / 1000.f))));
    	                    out.println(String.format("%.2f samples per pixel",
    	                    		(totalSamples / (float) (canvasWidth * canvasHeight))));
    					} catch (IOException e) {
    						// TODO Auto-generated catch block
    						e.printStackTrace();
    					}
                    }
                }
            }
        } catch (InterruptedException e) {
        }
        
        for (int i = 0; i < NUM_THREADS; ++i) {
            workers[i].interrupt();
        }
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

    private static byte[] blocks = new byte[Chunk.X_MAX * Chunk.Y_MAX * Chunk.Z_MAX];
    private static byte[] data = new byte[(Chunk.X_MAX * Chunk.Y_MAX * Chunk.Z_MAX) / 2];
	private void loadChunks(Collection<ChunkPosition> chunksToLoad) {
	    canvas.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
	    for (ChunkPosition cp : chunksToLoad) {
	        
	        if (loadedChunks.contains(cp))
                continue;

            loadedChunks.add(cp);

    	    world.getChunk(cp).getBlockData(world.getDataDirectory(), blocks, data);
            
            for (int cy = 0; cy < 256; ++cy) {
                for (int cz = 0; cz < 16; ++cz) {
                    for (int cx = 0; cx < 16; ++cx) {
                        int index = Chunk.chunkIndex(cx, cy, cz);
                        int block = 0xFF & blocks[index];
                        int dataValue = 0xFF & data[index/2];
                        if (cx % 2 == 1)
                            dataValue >>= 4;
                        else
                            dataValue &= 0xF;
                        int type = block | (dataValue << 8);
                        if (BlockType.water.contains(block))
                            type = Block.WATER.id;
                        octree.set(type, cx + cp.x*16, cy, cz + cp.z*16);
                    }
                }
            }
	    }
	    canvas.setCursor(Cursor.getDefaultCursor());
    }

    private void updateBuffers() {
        if (canvasWidth != canvas.getWidth() || canvasHeight != canvas.getHeight()) {
            canvasWidth = canvas.getWidth();
            canvasHeight = canvas.getHeight();
            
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
                samples[i] = new float[width[i]][height[i]][3];
                numsamples[i] = new int[width[i]][height[i]];
            }
            
            buffer = new BufferedImage(canvasWidth, canvasHeight,
                    BufferedImage.TYPE_4BYTE_ABGR);
        }
        
        bufferedTransform.set(cameraTransform);
        bufferedCameraPos.set(cameraPos);
        bufferedMonteCarlo = monteCarlo;
    }
    
    private synchronized void updateCanvas() {
        Graphics g = canvas.getGraphics();
        for (int i = 0; i < NUM_JOBS; ++i) {
            for (int x = 0; x < width[i]; ++x) {
                for (int y = 0; y < height[i]; ++y) {
                    samples[i][x][y][0] = Math.min(1.f, samples[i][x][y][0]);
                    samples[i][x][y][1] = Math.min(1.f, samples[i][x][y][1]);
                    samples[i][x][y][2] = Math.min(1.f, samples[i][x][y][2]);
                    buffer.setRGB(xoffset[i] + x, yoffset[i] + y,
                            Color.getRGB(samples[i][x][y]));
                }
            }
        }
        g.drawImage(buffer, 0, 0, null);
        g.dispose();
        canvas.update();
    }
    
    private synchronized void waitOnWorkers() throws InterruptedException {
        while (done != (1<<NUM_JOBS) - 1)
            wait();
        done = 0;
    }
    
    private synchronized void giveTickets() {
        tickets = (1<<NUM_JOBS) - 1;
        notifyAll();
    }

    public final synchronized int getTicket() throws InterruptedException {
    	while (true) {
    		if (tickets != 0) {
	    		for (int jobId = 0; jobId < NUM_JOBS; ++jobId) {
	    			int ticket = (1<<jobId);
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
        done = done | (1<<workerId);
        notifyAll();
    }
    
    public final void work(int workerId, int jobId, float[] buf0, float[] buf1, float[] buf2) {

        int canvasWidth = canvas.getWidth();
        int canvasHeight= canvas.getHeight();
        
        Vector3f light = vectorPool[workerId].get(4000, 10000, 4000);
        Vector3f o = vectorPool[workerId].get(this.bufferedCameraPos);
        Vector3f oo = vectorPool[workerId].get();
        Vector3f d = vectorPool[workerId].get();
        float aspect = canvasWidth / (float) canvasHeight;
        
        if (bufferedMonteCarlo) {
            
            for (int k = 0; k < SAMPLES_PER_JOB; ++k) {
                int x = random[workerId].nextInt(width[jobId]);
                int y = random[workerId].nextInt(height[jobId]);
                        
                float[] buf3 = new float[3];
                for (int i = 0; i < RAYS_PER_SAMPLE; ++i) {
                    d.set(-1 + (2.f * (y + yoffset[jobId] + random[workerId].nextFloat() - .5f)) / canvasHeight,
                            -1, 1 - (2.f * (x + xoffset[jobId] + random[workerId].nextFloat() - .5f)) / canvasWidth);
                    d.z *= aspect;
                    d.normalize();
                    bufferedTransform.transform(d);
                    
                    
                    oo.set(o);
                    octree.pathTrace(d, oo,
                            light, 0.8f, 0.4f, buf0, buf1, buf2,
                            rayPool[workerId], vectorPool[workerId],
                            random[workerId]);
                        
                    buf3[0] += buf0[0];
                    buf3[1] += buf0[1];
                    buf3[2] += buf0[2];
                }
                int ns = numsamples[jobId][x][y]++;
                int nsp = numsamples[jobId][x][y];
                
                samples[jobId][x][y][0] = samples[jobId][x][y][0] * (ns / (float) nsp) + buf3[0]/(nsp);
                samples[jobId][x][y][1] = samples[jobId][x][y][1] * (ns / (float) nsp) + buf3[1]/(nsp);
                samples[jobId][x][y][2] = samples[jobId][x][y][2] * (ns / (float) nsp) + buf3[2]/(nsp);
            }
                
        } else {
            

            for (int x = 0; x < width[jobId]; ++x) {
                for (int y = 0; y < height[jobId]; ++y) {
                    d.set(-1 + (2.f * (y + yoffset[jobId])) / canvasHeight,
                            -1, 1 - (2.f * (x + xoffset[jobId])) / canvasWidth);
                    d.z *= aspect;
                    d.normalize();
                    bufferedTransform.transform(d);
                    
                    oo.set(o);
                    octree.quickTrace(d, oo,
                            buf0, rayPool[workerId]);
//                    octree.trace2(d, oo,
//                            light, 0.8f, 0.4f, buf0, buf1, buf2,
//                            rayPool[workerId], vectorPool[workerId],
//                            random[workerId]);
                        
                    samples[jobId][x][y][0] = buf0[0];
                    samples[jobId][x][y][1] = buf0[1];
                    samples[jobId][x][y][2] = buf0[2];
                }
            }

        }
        
        vectorPool[workerId].dispose(o);
        vectorPool[workerId].dispose(oo);
        vectorPool[workerId].dispose(light);
    }

    static Matrix3f tmpTransform = new Matrix3f();
    
    /**
     * Update the camera and world transformation matrices.
     */
    private synchronized void updateTransforms() {
        tmpTransform.rotZ(pitch);
        cameraTransform.rotY(yaw);
        cameraTransform.mul(tmpTransform);
        
        refreshView();
    }
    
    private synchronized void refreshView() {
        for (int i = 0; i < NUM_JOBS; ++i) {
            for (int x = 0; x < width[i]; ++x) {
                for (int y = 0; y < height[i]; ++y) {
                    numsamples[i][x][y] = 0;
                }
            }
        }
        
        refresh = true;
        notifyAll();
    }

    /**
     * Toggle Monte Carlo path tracing.
     */
    public synchronized void toggleMonteCarlo() {
        monteCarlo = !monteCarlo;
        refreshView();
    }
    
    public synchronized void moveForward(float v) {
        Vector3f d = vectorPool[NUM_THREADS].get(0, -1, 0);
        cameraTransform.transform(d);
        cameraPos.scaleAdd(v, d, cameraPos);
        vectorPool[NUM_THREADS].dispose(d);
        
        refreshView();
    }
    
    public synchronized void moveBackward(float v) {
        Vector3f d = vectorPool[NUM_THREADS].get(0, -1, 0);
        cameraTransform.transform(d);
        cameraPos.scaleAdd(-v, d, cameraPos);
        vectorPool[NUM_THREADS].dispose(d);
        
        refreshView();
    }
    
    public synchronized void moveUp(float v) {
        cameraPos.scaleAdd(v, up, cameraPos);
        
        refreshView();
    }
    
    public synchronized void moveDown(float v) {
        cameraPos.scaleAdd(-v, up, cameraPos);
        
        refreshView();
    }
    
    public synchronized void strafeLeft(float v) {
        Vector3f d = vectorPool[NUM_THREADS].get(1, 0, 0);
        tmpTransform.rotY(yaw);
        tmpTransform.transform(d);
        Vector3f right = vectorPool[NUM_THREADS].get();
        right.cross(up, d);
        cameraPos.scaleAdd(-v, right, cameraPos);
        vectorPool[NUM_THREADS].dispose(right);
        vectorPool[NUM_THREADS].dispose(d);
        
        refreshView();
    }
    
    public synchronized void strafeRight(float v) {
        Vector3f d = vectorPool[NUM_THREADS].get(1, 0, 0);
        tmpTransform.rotY(yaw);
        tmpTransform.transform(d);
        Vector3f right = vectorPool[NUM_THREADS].get();
        right.cross(up, d);
        cameraPos.scaleAdd(v, right, cameraPos);
        vectorPool[NUM_THREADS].dispose(right);
        vectorPool[NUM_THREADS].dispose(d);
        
        refreshView();
    }
    
    public synchronized void rotateView(float yaw, float pitch) {
        final float twopi = (float) (Math.PI * 2);
        this.yaw += yaw;
        this.pitch += pitch;
        
        this.pitch = Math.min(0, this.pitch);
        this.pitch = Math.max(- (float) Math.PI, this.pitch);
        
        if (this.yaw > twopi)
            this.yaw -= twopi;
        else if (this.yaw < -twopi)
            this.yaw += twopi;
        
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
                DataOutputStream out = new DataOutputStream(new FileOutputStream(targetFile));
                out.writeInt(canvasWidth);
                out.writeInt(canvasHeight);
                out.writeFloat(cameraPos.x);
                out.writeFloat(cameraPos.y);
                out.writeFloat(cameraPos.z);
                out.writeFloat(pitch);
                out.writeFloat(yaw);
                out.writeInt(loadedChunks.size());
                for (ChunkPosition cp : loadedChunks) {
                    out.writeInt(cp.x);
                    out.writeInt(cp.z);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    public synchronized boolean loadView() {
        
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
                DataInputStream in = new DataInputStream(new FileInputStream(targetFile));
                int width = in.readInt();
                int height = in.readInt();
                canvas.setPreferredSize(new Dimension(width, height));
                view.pack();
                
                cameraPos.x = in.readFloat();
                cameraPos.y = in.readFloat();
                cameraPos.z = in.readFloat();
                pitch = in.readFloat();
                yaw = in.readFloat();
                
                Collection<ChunkPosition> chunksToLoad = new LinkedList<ChunkPosition>();
                int nChunks = in.readInt();
                for (int i = 0; i < nChunks; ++i) {
                    int x = in.readInt();
                    int z = in.readInt();
                    chunksToLoad.add(ChunkPosition.get(x, z));
                }
                
                loadChunks(chunksToLoad);
                monteCarlo = true;
                updateTransforms();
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

}

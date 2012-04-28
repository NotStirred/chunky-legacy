package se.llbit.chunky.math;

import javax.vecmath.Vector3d;

import se.llbit.chunky.world.Biomes;
import se.llbit.chunky.world.Block;

public class Ray {
	
    public static final double EPSILON = 0.000005;
	public static final double OFFSET = 0.0001;

    public Vector3d d = new Vector3d();
	
	public Vector3d intersection = new Vector3d();
	public Vector3d intersectionNormal = new Vector3d();
	
	public double[] color = new double[4];
	public double[] emittance = new double[4];
	
	public int prevMaterial;
	public int currentMaterial;
	
	public int rayDepth;

	public boolean hit;
	
	private Ray() {
	}
	
	/**
	 * set default values
	 */
	public void setDefault() {
	    prevMaterial = 0;
        currentMaterial = -1;
        rayDepth = 0;
        hit = false;
        color[0] = 0;
        color[1] = 0;
        color[2] = 0;
        color[3] = 0;
        emittance[0] = 0;
        emittance[1] = 0;
        emittance[2] = 0;
        emittance[3] = 0;
    }
	
	public void set(Ray other) {
	    prevMaterial = other.prevMaterial;
	    currentMaterial = other.currentMaterial;
        rayDepth = other.rayDepth+1;
        hit = false;
        intersection.set(other.intersection);
        d.set(other.d);
        intersectionNormal.set(other.intersectionNormal);
        color[0] = 0;
        color[1] = 0;
        color[2] = 0;
        color[3] = 0;
        emittance[0] = 0;
        emittance[1] = 0;
        emittance[2] = 0;
        emittance[3] = 0;
	}
	
	public static class RayPool {
	    private int limit = 10;
	    private int size = 0;
    	private Ray[] pool = new Ray[limit];
    
    	public final Ray get(Ray other) {
    	    Ray ray;
    	    if (size == 0) {
    	        ray = new Ray();
    	    } else {
    	        ray = pool[--size];
    	    }
    	    ray.set(other);
            return ray;
        }
    	
        public final Ray get() {
            Ray ray;
            if (size == 0) {
                ray = new Ray();
            } else {
                ray = pool[--size];
            }
            ray.setDefault();
            return ray;
        }
        
        public final void dispose(Ray ray) {
            if (size == limit) {
                int newLimit = limit * 2;
                Ray[] newPool = new Ray[newLimit];
                System.arraycopy(pool, 0, newPool, 0, limit);
                limit = newLimit;
                pool = newPool;
            }
            pool[size++] = ray;
        }
	}
	

	public final Block getPrevBlock() {
		return Block.values[prevMaterial & 0xFF];
	}

	public final Block getCurrentBlock() {
		return Block.values[currentMaterial & 0xFF];
	}
	
	public final int getPrevBlockType() {
		return prevMaterial & 0xFF;
	}

	public final int getCurrentBlockType() {
		return currentMaterial & 0xFF;
	}
	
	public final int getBlockMetadata() {
		return 0xF & (currentMaterial >> 8);
	}

    public void set(Vector3d o, Vector3d d) {
        setDefault();
        this.intersection.set(o);
        this.d.set(d);
    }

	public int getBiomeColor() {
		int biomeId = 0xFF & (currentMaterial >> 24);
		return Biomes.grassColor[biomeId % Biomes.grassColor.length];
	}

	public int getBiomeId() {
		return 0xFF & (currentMaterial >> 24);
	}

}

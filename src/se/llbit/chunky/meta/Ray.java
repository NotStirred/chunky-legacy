package se.llbit.chunky.meta;

import javax.vecmath.Vector3f;

import se.llbit.chunky.world.Block;

public class Ray {
	
	public Vector3f d = new Vector3f();
	public Vector3f o = new Vector3f();
	
	public Vector3f intersection = new Vector3f();
	public Vector3f intersectionNormal = new Vector3f();
	
	public float[] color = new float[4];
	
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
    }
	
	public void set(Ray other) {
	    prevMaterial = other.prevMaterial;
	    currentMaterial = other.currentMaterial;
        rayDepth = other.rayDepth+1;
        hit = false;
        o.set(other.o);
        intersection.set(other.intersection);
        d.set(other.d);
        intersectionNormal.set(other.intersectionNormal);
        color[0] = 0;
        color[1] = 0;
        color[2] = 0;
        color[3] = 0;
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

}

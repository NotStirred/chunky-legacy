package se.llbit.chunky.meta;

import java.util.LinkedList;
import java.util.Queue;

import javax.vecmath.Vector3f;

public class Ray {
	
	public Vector3f d = new Vector3f();
	public Vector3f o = new Vector3f();
	
	public Vector3f intersection = new Vector3f();
	public Vector3f intersectionNormal = new Vector3f();
	
	public float[] color = new float[3];
	
	public int currentMaterial;
	
	public int rayDepth;
	
	public float attenuation;
	
	private Ray() {
	}
	
	/**
	 * set default values
	 */
	public void setDefault() {
        currentMaterial = -1;
        rayDepth = 4;
        attenuation = 1;
        color[0] = 0;
        color[1] = 0;
        color[2] = 0;
    }
	
	public void set(Ray other) {
	    currentMaterial = other.currentMaterial;
        rayDepth = other.rayDepth-1;
        attenuation = other.attenuation;
        color[0] = other.color[0];
        color[1] = other.color[1];
        color[2] = other.color[2];
	}
	
	public static class RayPool {
    	private Queue<Ray> pool = new LinkedList<Ray>();
    
    	public final Ray get(Ray other) {
    	    Ray ray;
    	    if (pool.isEmpty()) {
    	        ray = new Ray();
    	    } else {
    	        ray = pool.poll();
    	    }
    	    ray.set(other);
            return ray;
        }
    	
        public final Ray get() {
            Ray ray;
            if (pool.isEmpty()) {
                ray = new Ray();
            } else {
                ray = pool.poll();
            }
            ray.setDefault();
            return ray;
        }
        
        public final void dispose(Ray ray) {
            pool.add(ray);
        }
	}

}

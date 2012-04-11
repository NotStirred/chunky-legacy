package se.llbit.chunky.meta;

import javax.vecmath.Vector3f;

public class Ray {
	
	public Vector3f d = new Vector3f();
	public Vector3f o = new Vector3f();
	
	public Vector3f intersection = new Vector3f();
	public Vector3f intersectionNormal = new Vector3f();
	
	public float[] color = new float[3];
	
	public int currentMaterial = -1;
	
	public int rayDepth = 3;
	
	public float attenuation = 1.f;
	
	public Ray() {
	}
	
	public Ray(Ray other) {
		currentMaterial = other.currentMaterial;
		rayDepth = other.rayDepth-1;
		attenuation = other.attenuation;
		color[0] = other.color[0];
		color[1] = other.color[1];
		color[2] = other.color[2];
	}

}

package se.llbit.chunky.meta;

import javax.vecmath.Vector3f;

public class Ray {
	
	public Vector3f d;
	public Vector3f o;
	
	public Vector3f intersection;
	public Vector3f intersectionNormal;
	
	public int currentMaterial = 0;
	public int materialDepth = 0;
	
	public int rayDepth = 2;
	
	public float attenuation = 1.f;

}

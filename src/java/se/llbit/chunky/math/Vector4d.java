package se.llbit.chunky.math;

public class Vector4d {
	public double x, y, z, w;

	public Vector4d() {
		this(0, 0, 0, 0);
	}
	
	public Vector4d(double i, double j, double k, double l) {
		x = i;
		y = j;
		z = k;
		w = l;
	}

	public final void set(Vector4d other) {
		x = other.x;
		y = other.y;
		z = other.z;
		w = other.w;
	}
}

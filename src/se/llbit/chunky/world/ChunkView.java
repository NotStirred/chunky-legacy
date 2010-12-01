package se.llbit.chunky.world;

public class ChunkView {

	public double x0;
	public double z0;
	public double x1;
	public double z1;

	public ChunkView(double wx0, double wz0, double wx1, double wz1) {
		x0 = wx0;
		z0 = wz0;
		x1 = wx1;
		z1 = wz1;
	}
	
	public ChunkView() {
		this(0, 0, 0, 0);
	}

	public boolean isVisible(int x, int z) {
		return Math.floor(x0) <= x && Math.ceil(x1) >= x &&
			Math.floor(z0) <= z && Math.ceil(z1) >= z;
	}

	public void set(double x02, double z02, double x12, double z12) {
		x0 = x02;
		z0 = z02;
		x1 = x12;
		z1 = z12;
	}

	public boolean isVisible(ChunkPosition pos) {
		return Math.floor(x0) <= pos.x && Math.ceil(x1) >= pos.x &&
			Math.floor(z0) <= pos.z && Math.ceil(z1) >= pos.z;
	}

}

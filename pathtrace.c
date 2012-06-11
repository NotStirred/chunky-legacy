#pragma OPENCL EXTENSION cl_khr_fp64 : enable

#define PI (3.1415926535897932384626433832795)
#define EPSILON (0.000000001)
#define RAY_OFFSET (0.0001)
#define OCTREE_DEPTH (7)
#define CLOSE_ENOUGH (10000000.0)

uint intersect(
	__global int* octree,
	double dx, double dy, double dz,
	double ox, double oy, double oz) {
	
	int node;
	int level;
	int type = -1;
	
	int lx, ly, lz;
	int x, y, z;
	int nx = 0, ny = 0, nz = 0;
	double tNear = CLOSE_ENOUGH;
	double t;
	int iter = 0;
	
	while (1) {
		
		// add small offset past the intersection to avoid
		// recursion to the same octree node!
		x = floor(ox + dx * RAY_OFFSET);
		y = floor(oy + dy * RAY_OFFSET);
		z = floor(oz + dz * RAY_OFFSET);
		
		node = 0;
		level = OCTREE_DEPTH;
		lx = x >> level;
		ly = y >> level;
		lz = z >> level;
		
		if (lx != 0 || ly != 0 || lz != 0) {
			return 0xFF << 24;
		}
		
		type = octree[node];
		while (type == -1) {
			level -= 1;
			lx = x >> level;
			ly = y >> level;
			lz = z >> level;
			node = octree[node + 1 + (((lx&1)<<2) | ((ly&1)<<1) | (lz&1))];
			type = octree[node];
		}

		if (type != 0) {
			return 0xFFFFFFFF;
		}

		t = ((lx<<level) - ox) / dx;
		if (t > EPSILON) {
			tNear = t;
			nx = 1;
			ny = nz = 0;
		}
		t = (((lx+1)<<level) - ox) / dx;
		if (t < tNear && t > EPSILON) {
			tNear = t;
			nx = -1;
			ny = nz = 0;
		}
		t = ((ly<<level) - oy) / dy;
		if (t < tNear && t > EPSILON) {
			tNear = t;
			ny = 1;
			nx = nz = 0;
		}
		t = (((ly+1)<<level) - oy) / dy;
		if (t < tNear && t > EPSILON) {
			tNear = t;
			ny = -1;
			nx = nz = 0;
		}
		t = ((lz<<level) - oz) / dz;
		if (t < tNear && t > EPSILON) {
			tNear = t;
			nz = 1;
			nx = ny = 0;
		}
		t = (((lz+1)<<level) - oz) / dz;
		if (t < tNear && t > EPSILON) {
			tNear = t;
			nz = -1;
			nx = ny = 0;
		}

		ox += dx * tNear;
		oy += dy * tNear;
		oz += dz * tNear;
		tNear = CLOSE_ENOUGH;
		
		iter = 0xFF;
	}
}

uint sphere_intersect(double dx, double dy, double dz,
	double ox, double oy, double oz) {
	
	double sr = 2;
	
	double B = 2 * (dx*ox + dy*oy + dz*oz);
	double C = (ox*ox + oy*oy + oz*oz) - sr*sr;
	double radicand = B*B - 4*C;
	if (radicand <= EPSILON) {
		return 0xFF << 24;
	}
	double discSqrt = sqrt(radicand);
	double t0;
	if (B < 0)
		t0 = (-B - discSqrt) / 2;
	else
		t0 = (-B + discSqrt) / 2;

	if (t0 <= EPSILON) {
		return 0xFF << 24;
	}

	int cv = ((oy - t0) / sr) * 255;
	return (0xFF << 24) | (cv << 16) | (0xFF << 8) | 0xFF;
}

__kernel void path_trace(__global int* output,
		uint buff_w, uint buff_h, uint nx, uint ny,
		int oox, int ooy, int ooz,
		ulong time, __global uint* octree) {

	uint ix = get_global_id(0);
	uint iy = get_global_id(1);
	uint width;
	uint height;
	uint xoff = ix * (buff_w / nx);
	uint yoff = iy * (buff_h / ny);

	uint fov = 70;
	double fov_tan = tan((fov / 360.) * (PI / 2));

	double dx, dy, dz;
	double ox = oox + (time % 10000) / 200.;
	double oy = ooy + 70;
	double oz = ooz;
	double r;
	
	if (ix < nx-1)
		width = buff_w / nx;
	else
		width = buff_w - (buff_w / nx) * (nx-1);

	if (iy < ny-1)
		height = buff_h / ny;
	else
		height = buff_h - (buff_h / ny) * (ny-1);

	for (int x = 0; x < width; ++x) {
		for (int y = 0; y < height; ++y) {
			uint index = (yoff + y) * buff_w + (xoff + x);

			dx = fov_tan * (-.5 + (double) (y + yoff) / buff_h);
			dy = -1;
			dz = fov_tan * (.5 - (double) (x + xoff) / buff_w);

			r = sqrt(dx*dx + dy*dy + dz*dz);

			dx /= r;
			dy /= r;
			dz /= r;
			
			#if 1
			output[index] = intersect(octree, dx, dy, dz, ox, oy, oz);
			#else
			output[index] = sphere_intersect(dx, dy, dz, ox, oy, oz);
			#endif
		}
	}
}

//#pragma OPENCL EXTENSION cl_khr_fp64 : enable

#define PI (3.1415926535897932384626433832795f)
#define EPSILON (0.00000001f)
#define RAY_OFFSET (0.0001f)
#define absf(f) (f > 0 ? f : -f)
#define OCTREE (1)

uint octree_intersect(
	__global int* octree, uint depth,
	__global float* transform,
	float dx, float dy, float dz,
	float ox, float oy, float oz,
	float sx, float sy, float sz) {
	
	int node;
	int level;
	int type = -1;
	
	int lx, ly, lz;
	int x, y, z;
	float nx = 0, ny = 0, nz = 0;
	float tNear = INFINITY;
	float t;
	int iter = 0;
	
	float tx = dx*transform[0] + dy*transform[1] + dz*transform[2];
	float ty = dx*transform[3] + dy*transform[4] + dz*transform[5];
	float tz = dx*transform[6] + dy*transform[7] + dz*transform[8];
	dx = tx;
	dy = ty;
	dz = tz;
	
	while (1) {
		
		// add small offset past the intersection to avoid
		// recursion to the same octree node!
		x = floor(ox + dx * RAY_OFFSET);
		y = floor(oy + dy * RAY_OFFSET);
		z = floor(oz + dz * RAY_OFFSET);
		
		node = 0;
		level = depth;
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
			float dot = nx*sx + ny*sy + nz*sz;
			dot = absf(dot);
			int value = dot * 0xFF;
			return (0xFF<<24) | (value<<16) | (value<<8) | value;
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
		tNear = INFINITY;
		
		iter = 0xFF;
	}
}

uint sphere_intersect(float dx, float dy, float dz,
	float ox, float oy, float oz) {
	
	float sr = 2;
	
	float B = 2 * (dx*ox + dy*oy + dz*oz);
	float C = (ox*ox + oy*oy + oz*oz) - sr*sr;
	float radicand = B*B - 4*C;
	if (radicand <= EPSILON) {
		return 0xFF << 24;
	}
	float discSqrt = sqrt(radicand);
	float t0;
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

__kernel void path_trace(__global uint* output,
		uint buff_w, uint buff_h, uint nx, uint ny,
		int oox, int ooy, int ooz,
		ulong time, __global int* octree, uint depth,
		__global float* transform) {

	uint ix = get_global_id(0);
	uint iy = get_global_id(1);
	uint width;
	uint height;
	uint xoff = ix * (buff_w / nx);
	uint yoff = iy * (buff_h / ny);

	uint fov = 70;
	float fov_tan = tan((fov / 360.f) * (PI / 2));

	float dx, dy, dz;
	#if OCTREE
	float ox = oox;
	float oy = ooy + (time % 10000) / 100.f;
	float oz = ooz;
	#else
	float ox = 0;
	float oy = 5 + (time % 10000) / 100.f;
	float oz = 0;
	#endif
	float r;
	
	float sx = .1f, sy = 1.f, sz = -0.5f;
	r = 1 / sqrt(sx*sx + sy*sy + sz*sz);
	sx *= r;
	sy *= r;
	sz *= r;
		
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

			dx = fov_tan * (-.5f + (float) (y + yoff) / buff_h);
			dy = -1;
			dz = fov_tan * (.5f - (float) (x + xoff) / buff_w);

			r = sqrt(dx*dx + dy*dy + dz*dz);

			dx /= r;
			dy /= r;
			dz /= r;
			
			#if OCTREE
			output[index] = octree_intersect(octree, depth, transform, dx, dy, dz, ox, oy, oz, sx, sy, sz);
			#else
			output[index] = sphere_intersect(dx, dy, dz, ox, oy, oz);
			#endif
		}
	}
}

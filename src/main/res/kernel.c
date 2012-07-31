//#pragma OPENCL EXTENSION cl_khr_fp64 : enable

#define PI (3.1415926535897932384626433832795f)
#define EPSILON (.000001f)
#define RAY_OFFSET (.0005f)
#define absf(f) (f > 0 ? f : -f)
#define OCTREE (0)
#define FOV (100)
#define RAY_DEPTH (4)
//#define RNGTEST

/**
 * Ray-octree intersection test
 */
bool intersect(__global int* octree, uint depth,
	float3* d, float3* o, float3* n)
{
	
	int node;
	int level;
	int type = -1;
	
	int3 x;
	int3 l;
	float tNear = INFINITY;
	float t;
	
	while (1) {
		
		// add small offset past the intersection to avoid
		// recursion to the same octree node!
		x = convert_int3(floor((*o) + (*d) * RAY_OFFSET));
		
		node = 0;
		level = depth;
		l = x >> level;
		
		if (l.x != 0 || l.y != 0 || l.z != 0) {
			// outside octree!
			return false;
		}
		
		type = octree[node];
		while (type == -1) {
			level -= 1;
			l = x >> level;
			node = octree[node + 1 + (((l.x&1)<<2) | ((l.y&1)<<1) | (l.z&1))];
			type = octree[node];
		}

		if (type != 0) {
			// hit a non-air node
			return true;
		}

		// exit current octree node:

		t = ((l.x<<level) - (*o).x) / (*d).x;
		if (t > EPSILON) {
			tNear = t;
			(*n) = (float3) (1, 0, 0);
		} else {
			t = (((l.x+1)<<level) - (*o).x) / (*d).x;
			if (t < tNear && t > EPSILON) {
				tNear = t;
				(*n) = (float3) (-1, 0, 0);
			}
		}

		t = ((l.y<<level) - (*o).y) / (*d).y;
		if (t < tNear && t > EPSILON) {
			tNear = t;
			(*n) = (float3) (0, 1, 0);
		} else {
			t = (((l.y+1)<<level) - (*o).y) / (*d).y;
			if (t < tNear && t > EPSILON) {
				tNear = t;
				(*n) = (float3) (0, -1, 0);
			}
		}

		t = ((l.z<<level) - (*o).z) / (*d).z;
		if (t < tNear && t > EPSILON) {
			tNear = t;
			(*n) = (float3) (0, 0, 1);
		} else {
			t = (((l.z+1)<<level) - (*o).z) / (*d).z;
			if (t < tNear && t > EPSILON) {
				tNear = t;
				(*n) = (float3) (0, 0, -1);
			}
		}

		(*o) = (*d) * tNear + (*o);
		tNear = INFINITY;
	}
}

/**
 * The MWC64X function is Copyright (c) 2011, David Thomas
 * See MWC64X.txt for the license terms affecting this function.
 *
 * See also
 * http://cas.ee.ic.ac.uk/people/dt10/research/rngs-gpu-mwc64x.html
 */
uint MWC64X(uint2 *state)
{
    enum { A=4294883355U};
    uint x=(*state).x, c=(*state).y;
    uint res=x^c;
    uint hi=mul_hi(x,A);
    x=x*A+c;
    c=hi+(x<c);
    *state=(uint2)(x,c);
    return res;
}

float rand_float(uint2* state)
{
	return MWC64X(state) / (float)(0xFFFFFFFF);
}

void reflect(float3* o, float3* d, float3* n)
{
	float x = dot(*d, *n);
	(*d) = (*d) - 2 * x * (*n);
	(*o) = mad(RAY_OFFSET, *d, *o);
}

void reflect_diffuse(float3* o, float3* d, float3* n, uint2* state)
{
	// random point on unit disk
	float x1 = rand_float(state);
	float x2 = rand_float(state);
	float r = sqrt(x1);
	float theta = 2 * PI * x2;

	// project point on hemisphere in tangent space
	float3 t = (float3) (r * cos(theta), r * sin(theta), sqrt(1 - x1));
	
	// transform from tangent space to world space
	float3 x;
	float3 u;
	float3 v;
	
	if (fabs((*n).x) > .1f) {
		x = (float3) (0, 1, 0);
	} else {
		x = (float3) (1, 0, 0);
	}
	
	u.x = x.y * (*n).z - x.z * (*n).y;
	u.y = x.z * (*n).x - x.x * (*n).z;
	u.z = x.x * (*n).y - x.y * (*n).x;
	
	u = normalize(u);
	
	v.x = u.y * (*n).z - u.z * (*n).y;
	v.y = u.z * (*n).x - u.x * (*n).z;
	v.z = u.x * (*n).y - u.y * (*n).x;
	
	(*d) = u * t.x + v * t.y + (*n) * t.z;
	(*d) = normalize(*d);

	(*o) = mad(RAY_OFFSET, *d, *o);
}

uint sample_to_rgb(float* c)
{
	c[0] = max(1.f, c[0]);
	c[1] = max(1.f, c[1]);
	c[2] = max(1.f, c[2]);
	return (uint) (0xFF<<24) |
		((0xFF*(uint)c[0])<<16) |
		((0xFF*(uint)c[1])<<8) |
		(0xFF*(uint)c[2]);
}

/**
 * Calculate buffer size given the size, tile index (i) and
 * number of tiles (n).
 */
static uint buffer_size(uint size, uint i, uint n)
{
	if (i < n-1)
		return size / n;
	else
		return size - (size / n) * (n-1);

}

/**
 * Russian Roulette kill function
 */
static bool kill(uint ray_depth, uint2* state)
{
	return (ray_depth >= RAY_DEPTH) && (MWC64X(state) % 2);
}

__kernel void path_trace(__global float* output,
		uint buff_w, uint buff_h, uint nx, uint ny,
		__global float* origin,
		__global int* octree, uint depth,
		__global float* transform,
		__global uint2* seeds,
		uint num_samples)
{

	uint ix = get_global_id(0);
	uint iy = get_global_id(1);
	uint2 seed = seeds[ix + iy*nx];
	uint width;
	uint height;
	uint xoff = ix * (buff_w / nx);
	uint yoff = iy * (buff_h / ny);
	
	// calculate buffer width & height
	width = buffer_size(buff_w, ix, nx);
	height = buffer_size(buff_h, iy, ny);
	
	float3 d;
	float3 o;
	float3 rd;
	float3 ro;
	float3 rn;
	float3 n;
	float3 s;
	float3 c;

	float3 t0 = (float3) (transform[0], transform[1], transform[2]);
	float3 t1 = (float3) (transform[3], transform[4], transform[5]);
	float3 t2 = (float3) (transform[6], transform[7], transform[8]);
	
	float fov_tan = tanpi(FOV / 360.f);

	// set sun vector
	s = (float3) (.1f, 1.f, -.5f);
	s = normalize(s);
	
	uint ray_depth;
	
	float sinv = 1.f / (num_samples + 1);
	bool hit;

	for (int x = 0; x < width; ++x) {
		for (int y = 0; y < height; ++y) {
			uint index = ((yoff + y) * buff_w + (xoff + x))*3;

			#ifdef RNGTEST
			output[index] = rand_float(&seed);
			output[index+1] = rand_float(&seed);
			output[index+2] = rand_float(&seed);
			#else
			d.x = fov_tan * (-.5f + (float) (y + yoff) / buff_h);
			d.y = -1;
			d.z = fov_tan * (.5f - (float) (x + xoff) / buff_w);

			d = normalize(d);
			
			d = (float3) (dot(d, t0), dot(d, t1), dot(d, t2));
			o = (float3) (origin[0], origin[1], origin[2]);
			
			ray_depth = 0;
			float light = 0;
			hit = false;
			while (intersect(octree, depth, &d, &o, &n)) {
				if (kill(ray_depth, &seed))
					break;
				ray_depth += 1;
				
				// test sun visibility
				rd = s;
				ro = o + s * RAY_OFFSET;
				rn = n;

				bool sun_visible =
					!intersect(octree, depth, &rd, &ro, &rn);

				if (sun_visible) {
					float direct_light = dot(n, s);
					if (direct_light > 0)
						light += direct_light;
				}

				reflect_diffuse(&o, &d, &n, &seed);
				hit = true;
			}
			if (hit) {
				c = (float3) (light, light, light);
			} else {
				c = (float3) (0, 0, 0);
			}
			output[index] = sinv * (output[index] * num_samples + c.x);
			output[index+1] = sinv * (output[index+1] * num_samples + c.y);
			output[index+2] = sinv * (output[index+2] * num_samples + c.z);
			#endif
		}
	}
	
	seeds[ix + iy*nx] = seed;
}

package se.llbit.chunky.model;

import se.llbit.chunky.resources.Texture;
import se.llbit.math.Color;
import se.llbit.math.Quad;
import se.llbit.math.Ray;
import se.llbit.math.Vector3d;
import se.llbit.math.Vector4d;

@SuppressWarnings("javadoc")
public class RedstoneWireModel {
	private static final Quad[] quads = {
		// no connection
		new Quad(new Vector3d(11/16., 0, 5/16.), new Vector3d(5/16., 0, 5/16.),
			new Vector3d(11/16., 0, 11/16.), new Vector4d(11/16., 5/16., 11/16., 5/16.)),
		
		// EW connection
		new Quad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 0),
			new Vector3d(1, 0, 1), new Vector4d(1, 0, 0, 1)),
		
		// NS connection
		new Quad(new Vector3d(1, 0, 1), new Vector3d(1, 0, 0),
			new Vector3d(0, 0, 1), new Vector4d(1, 0, 1, 0)),
		
		// NSEW connection
		new Quad(new Vector3d(1, 0, 0), new Vector3d(0, 0, 0),
			new Vector3d(1, 0, 1), new Vector4d(1, 0, 0, 1)),
	};
	
	private static final Texture[] tex = {
		Texture.redstoneWireCross,
		Texture.redstoneWire,
		Texture.redstoneWire,
		Texture.redstoneWireCross,
	};
	
	private static final float[][] wireColor = new float[16][3];
	
	static {
		float[] color0 = new float[3];
		float[] color1 = new float[3];
		Color.getRGBComponents(0x4D0000, color0);
		Color.toLinear(color0);
		Color.getRGBComponents(0xFD3100, color1);
		Color.toLinear(color1);
		for (int i = 0; i < 16; ++i) {
			wireColor[i][0] = color0[0] + (i / 15.f) * (color1[0] - color0[0]);
			wireColor[i][1] = color0[1] + (i / 15.f) * (color1[1] - color0[1]);
			wireColor[i][2] = color0[2] + (i / 15.f) * (color1[2] - color0[2]);
		}
	}

	public static boolean intersect(Ray ray) {
		int power = ray.getBlockData();
		int connection = 3 & (ray.currentMaterial >> 12);
		ray.t = Double.POSITIVE_INFINITY;
		Quad quad = quads[connection];
		if (quad.intersect(ray)) {
			float[] color = tex[connection].getColor(ray.u, ray.v);
			if (color[3] > Ray.EPSILON) {
				ray.color.x = color[0] * wireColor[power][0];
				ray.color.y = color[1] * wireColor[power][1];
				ray.color.z = color[2] * wireColor[power][2];
				ray.color.w = color[3];
				ray.n.set(quad.n);
				ray.n.scale(-Math.signum(ray.d.dot(quad.n)));
				ray.distance += ray.tNear;
				ray.x.scaleAdd(ray.tNear, ray.d, ray.x);
				return true;
			}
		}
		return false;
	}
}

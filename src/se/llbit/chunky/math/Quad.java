package se.llbit.chunky.math;

import javax.vecmath.Matrix3d;
import javax.vecmath.Vector3d;

import se.llbit.chunky.meta.Ray;
import se.llbit.chunky.world.Block;

public class Quad {
    

    private Vector3d o = new Vector3d();
    private Vector3d xv = new Vector3d();
    private Vector3d yv = new Vector3d();
    
    private Vector3d n = new Vector3d();
    private double d, xvl, yvl;
    
    public Quad(Quad other, Matrix3d transform) {
        o.set(other.o);
        o.x -= .5;
        o.y -= .5;
        o.z -= .5;
        transform.transform(o);
        o.x += .5;
        o.y += .5;
        o.z += .5;
        xv.set(other.xv);
        yv.set(other.yv);
        n.set(other.n);
        transform.transform(xv);
        transform.transform(yv);
        transform.transform(n);
        xvl = other.xvl;
        yvl = other.yvl;
        d = - n.dot(o);
    }

    public Quad(Vector3d p1, Vector3d p2, Vector3d p3) {
        o.set(p1);
        xv.sub(p2, p1);
        xvl = xv.lengthSquared();
        yv.sub(p3, p1);
        yvl = yv.lengthSquared();
        n.cross(xv, yv);
        n.normalize();
        d = - n.dot(o);
    }
    
    public boolean intersect(Ray ray, double[] tNear, Block block) {
        int x = (int) Math.floor(ray.intersection.x + ray.d.x * Ray.OFFSET);
        int y = (int) Math.floor(ray.intersection.y + ray.d.y * Ray.OFFSET);
        int z = (int) Math.floor(ray.intersection.z + ray.d.z * Ray.OFFSET);
        double ix = ray.intersection.x - x;
        double iy = ray.intersection.y - y;
        double iz = ray.intersection.z - z;
        double denom = ray.d.dot(n);
        double u, v;
        if (denom < Ray.EPSILON) {
            double t = - (ix*n.x + iy*n.y + iz*n.z + d) / denom;
            if (t >= 0 && t < tNear[0]) {
                ix = ix + ray.d.x * t - o.x;
                iy = iy + ray.d.y * t - o.y;
                iz = iz + ray.d.z * t - o.z;
                u = ix*xv.x + iy*xv.y + iz*xv.z;
                u /= xvl;
                v = ix*yv.x + iy*yv.y + iz*yv.z;
                v /= yvl;
                if (u >= 0 && u <= 1 && v >= 0 && v <= 1) {
                    int rgb = Block.WOOD.getFrontColor(u, v);
                    double alpha = (rgb >>> 24) / 255.0;
                    if (alpha > 0) {
                        ray.color[3] = alpha;
                        ray.color[0] = (0xFF & (rgb >>> 16)) / 255.0;
                        ray.color[1] = (0xFF & (rgb >>> 8)) / 255.0;
                        ray.color[2] = (0xFF & rgb) / 255.0;
                        ray.intersectionNormal.set(n);
                        tNear[0] = t;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public Quad getYRotated(double angle) {
        Matrix3d rot = new Matrix3d();
        rot.rotY(angle);
        return new Quad(this, rot);
    }

}

package se.llbit.chunky.meta;

import java.util.LinkedList;
import java.util.Queue;

import javax.vecmath.Vector3f;

public class VectorPool {
    private Queue<Vector3f> pool = new LinkedList<Vector3f>();
    
    public final Vector3f get(Vector3f other) {
        Vector3f vec;
        if (pool.isEmpty()) {
            vec = new Vector3f();
        } else {
            vec = pool.poll();
        }
        vec.set(other);
        return vec;
    }
    
    public final Vector3f get(float x, float y, float z) {
        Vector3f vec;
        if (pool.isEmpty()) {
            vec = new Vector3f();
        } else {
            vec = pool.poll();
        }
        vec.set(x, y, z);
        return vec;
    }
    
    public final Vector3f get() {
        if (pool.isEmpty()) {
            Vector3f vec = new Vector3f();
            return vec;
        } else {
            return pool.poll();
        }
    }
    
    public final void dispose(Vector3f vec) {
        pool.add(vec);
    }
}

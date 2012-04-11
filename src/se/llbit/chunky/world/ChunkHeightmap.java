package se.llbit.chunky.world;

public class ChunkHeightmap {
    
    short[] data = new short[4 * Chunk.X_MAX * Chunk.Z_MAX];
    
    public ChunkHeightmap() {
        for (int i = 0; i < (Chunk.X_MAX * Chunk.Z_MAX); ++i)
            data[i] = World.SEA_LEVEL;
    }

    public void set(int y, int x, int z) {
        data[x + 2 * z * Chunk.X_MAX] = (short) y;
    }
    
    public int get(int x, int z) {
        return data[x + 2 * z * Chunk.X_MAX];
    }

}

package se.llbit.chunky.world;

import java.util.HashMap;
import java.util.Map;

public class Heightmap {
    
    
    private Map<ChunkPosition, ChunkHeightmap> map =
            new HashMap<ChunkPosition, ChunkHeightmap>();

    public void set(int y, int x, int z) {
        ChunkPosition cp = ChunkPosition.get(x >> 4, z >> 4);
        ChunkHeightmap hm = map.get(cp);
        if (hm == null) {
            hm = new ChunkHeightmap();
            map.put(cp, hm);
        }
        hm.set(y, x & 0xF, z & 0xF);
    }

    public int get(int x, int z) {
        ChunkPosition cp = ChunkPosition.get(x >> 4, z >> 4);
        ChunkHeightmap hm = map.get(cp);
        if (hm == null) {
            hm = new ChunkHeightmap();
            map.put(cp, hm);
        }
        return hm.get(x & 0xF, z & 0xF);
    }

}

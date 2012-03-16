package se.llbit.chunky.world;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;

import se.llbit.chunky.world.listeners.ChunkUpdateListener;

public class ChunkUpdateTracker implements ChunkUpdateListener {
    
    private Set<ChunkPosition> updated = new HashSet<ChunkPosition>();

    @Override
    public synchronized void chunksUpdated(Collection<ChunkPosition> chunks) {
        updated.addAll(chunks);
    }
    
    public synchronized Collection<ChunkPosition> pollUpdatedChunks() {
        Collection<ChunkPosition> chunks = new LinkedList<ChunkPosition>(updated);
        updated.clear();
        return chunks;
    }

    public synchronized boolean haveUpdatedChunks() {
        return !updated.isEmpty();
    }

}

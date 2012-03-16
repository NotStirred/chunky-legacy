package se.llbit.chunky.world.listeners;

import java.util.Collection;

import se.llbit.chunky.world.ChunkPosition;

public interface ChunkUpdateListener {

    void chunksUpdated(Collection<ChunkPosition> chunks);

}

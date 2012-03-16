package se.llbit.chunky.main;

import java.util.Collection;

import se.llbit.chunky.world.ChunkPosition;

public interface ChunkUpdateListener {

    void chunksUpdated(Collection<ChunkPosition> chunks);

}

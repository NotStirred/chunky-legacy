package se.llbit.chunky.world.listeners;

import se.llbit.chunky.world.ChunkPosition;

public interface ChunkDeletionListener {

    void chunkDeleted(ChunkPosition chunk);
}

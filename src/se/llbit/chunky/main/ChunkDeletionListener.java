package se.llbit.chunky.main;

import se.llbit.chunky.world.ChunkPosition;

public interface ChunkDeletionListener {

    void chunkDeleted(ChunkPosition chunk);
}

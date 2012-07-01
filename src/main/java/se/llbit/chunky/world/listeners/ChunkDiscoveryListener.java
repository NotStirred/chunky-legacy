package se.llbit.chunky.world.listeners;

import java.util.Collection;

import se.llbit.chunky.world.Chunk;

public interface ChunkDiscoveryListener {
	public void chunksDiscovered(Collection<Chunk> chunks);
}

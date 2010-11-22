package se.llbit.chunky.world;

public class NullChunk extends Chunk {
	
	public static NullChunk instance = new NullChunk();

	private NullChunk() {
		super(new ChunkPosition(0, 0));
		surface = Layer.nullChunk;
		caves = Layer.nullChunk;
		layer = Layer.nullChunk;
	}
	
	private NullChunk(ChunkPosition pos) {
		super(pos);
	}
	
	

}

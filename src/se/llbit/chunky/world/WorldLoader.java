package se.llbit.chunky.world;

public class WorldLoader extends Thread {

	private World world;
	private String worldPath;

	public WorldLoader(World world, String path) {
		this.world = world;
		worldPath = path;
	}
	
	public void run() {
		try {
			while (!isInterrupted()) {
				Chunk next = world.getNextFromLoadQueue();
				next.loadLayer(world.getCurrentLayer(), worldPath, world.quadtree());
				world.setUpdated();
			}
		} catch (InterruptedException e) {
		} finally {
		}
	}

}

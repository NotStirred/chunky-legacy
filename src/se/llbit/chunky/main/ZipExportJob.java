package se.llbit.chunky.main;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import se.llbit.chunky.world.World;

public class ZipExportJob extends Thread {
	
	private World world;
	private File targetFile;
	private ProgressPanel progress;

	public ZipExportJob(World world, File target, ProgressPanel progress) {
		this.world = world;
		this.targetFile = target;
		this.progress = progress;
	}

	public void run() {
		try {
			world.exportZip(targetFile, progress);
		} catch (FileNotFoundException e) {
			// FIXME
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}

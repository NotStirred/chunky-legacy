package se.llbit.chunky.main;

public class Render3DWorker extends Thread {
    
	private int id;
	private RenderBoss boss;

    public Render3DWorker(RenderBoss boss, int id) {
        super("3D Render Worker");
        
        this.boss = boss;
        this.id = id;
    }
    
    public void run() {
    	try {
	    	while (!isInterrupted()) {
	    		boss.workerWait(id);
	    		boss.work(id);
	    		boss.workerDone(id);
	    	}
    	} catch (InterruptedException e) {
    	}
    }

}

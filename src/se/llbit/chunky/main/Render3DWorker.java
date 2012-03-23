package se.llbit.chunky.main;

public class Render3DWorker extends Thread {
    
    private Canvas3D canvas;
	private int value;

    public Render3DWorker(Canvas3D canvas, int i) {
        super("3D Render Worker");
        
        this.value = i;
        this.canvas = canvas;
    }
    
    public void run() {
    	while (!isInterrupted())
    		canvas.refresh(value);
    }

}

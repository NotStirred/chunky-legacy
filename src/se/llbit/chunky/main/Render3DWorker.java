package se.llbit.chunky.main;

public class Render3DWorker extends Thread {
    
    private Canvas3D canvas;

    public Render3DWorker(Canvas3D canvas) {
        super("3D Render Worker");
        
        this.canvas = canvas;
    }
    
    public void run() {
        while (!isInterrupted()) {
            while (!isInterrupted())
                canvas.refresh();
        }
    }

}

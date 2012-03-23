package se.llbit.chunky.main;

import java.awt.image.BufferedImage;

public class Render3DWorker extends Thread {
    
    private Canvas3D canvas;
    private BufferedImage image;
	private int value;
	private boolean second;
	private int x;
	private int width;
    private int height;

    public Render3DWorker(Canvas3D canvas, int i, boolean second) {
        super("3D Render Worker");
        
        this.value = i;
        this.canvas = canvas;
        this.second = second;
        initBufferImage();
    }
    
    private void initBufferImage() {
        width = canvas.getWidth() / 2;
        height = canvas.getHeight();
        if (second) {
        	x = width;
        	width = canvas.getWidth() - width;
        }
        image = new BufferedImage(width, height, BufferedImage.TYPE_4BYTE_ABGR);
    }
    
    public void run() {
    	try {
	    	while (!isInterrupted()) {
	    		if (width != canvas.getWidth() || height != canvas.getHeight())
	    			initBufferImage();
	    		
	    		canvas.refresh(image, value, width, height, x);
	    		if (!second) {
	    			canvas.setFirst(image);
	    			canvas.waitSecond();
	    			canvas.notifySecond();
	    		} else {
	    			canvas.setSecond(image, x);
	    			canvas.notifyFirst();
	    			canvas.waitFirst();
	    		}
	    	}
    	} catch (InterruptedException e) {
    	}
    }

}

package se.llbit.chunky.main;

import java.awt.Dialog;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import javax.swing.JDialog;

@SuppressWarnings("serial")
public class Chunk3DView extends JDialog {
    
    Thread async3DRefresh;
    
    private Canvas3D canvas;

    public Chunk3DView(Chunky chunky, byte[] blockData) {
        super(chunky.frame);

        canvas = new Canvas3D(blockData);
        getContentPane().add(canvas);
        
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setModalityType(Dialog.ModalityType.MODELESS);
        
        setTitle("3D Chunk View");
        pack();
        setLocationRelativeTo(chunky);
        setVisible(true);
        requestFocus();
        
        canvas.init();
        
        async3DRefresh = new Thread() {
            public void run() {
                while (!isInterrupted())
                    canvas.refresh();
            }
        };
        async3DRefresh.start();
        
        addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {
            }
            @Override
            public void windowIconified(WindowEvent e) {
            }
            @Override
            public void windowDeiconified(WindowEvent e) {
            }
            @Override
            public void windowDeactivated(WindowEvent e) {
            }
            @Override
            public void windowClosing(WindowEvent e) {
                async3DRefresh.interrupt();
            }
            @Override
            public void windowClosed(WindowEvent e) {
            }
            @Override
            public void windowActivated(WindowEvent e) {
            }
        });
    }
}

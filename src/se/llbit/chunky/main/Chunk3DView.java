package se.llbit.chunky.main;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.List;

import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

@SuppressWarnings("serial")
public class Chunk3DView extends JDialog {
    
    Thread[] async3DRefresh;
    
    private Canvas3D canvas;
    private JSlider slider;

    public Chunk3DView(Chunky chunky, List<byte[]> blockData) {
        super(chunky.frame);

        JPanel panel = new JPanel(new BorderLayout());
        getContentPane().add(panel);
        
        canvas = new Canvas3D(blockData);
        panel.add(canvas, BorderLayout.CENTER);
        
        slider = new JSlider(0, 100);
//        slider.addChangeListener(new ChangeListener() {
//			@Override
//			public void stateChanged(ChangeEvent e) {
//				JSlider source = (JSlider) e.getSource();
//				if (async3DRefresh != null && async3DRefresh.isAlive())
//					return;
//				System.out.println("rendering " + source.getValue());
//				async3DRefresh = new Render3DWorker(canvas, source.getValue());
//		        async3DRefresh.start();
//			}
//		});
        panel.add(slider, BorderLayout.SOUTH);
        
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setModalityType(Dialog.ModalityType.MODELESS);
        
        setTitle("3D Chunk View");
        pack();
        setLocationRelativeTo(chunky);
        setVisible(true);
        requestFocus();
        
        canvas.init();
        
        
        async3DRefresh = new Thread[2];
        async3DRefresh[0] = new Render3DWorker(canvas, 0, false);
        async3DRefresh[1] = new Render3DWorker(canvas, 0, true);
        async3DRefresh[0].start();
        async3DRefresh[1].start();
        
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
                async3DRefresh[0].interrupt();
                async3DRefresh[1].interrupt();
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

/* Copyright (c) 2012 Jesper Öqvist <jesper@llbit.se>
 *
 * This file is part of Chunky.
 *
 * Chunky is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Chunky is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with Chunky.  If not, see <http://www.gnu.org/licenses/>.
 */
package se.llbit.chunky.renderer.ui;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.LayoutStyle.ComponentPlacement;

import se.llbit.chunky.renderer.BenchmarkManager;
import se.llbit.chunky.renderer.RenderContext;
import se.llbit.chunky.renderer.RenderStatusListener;

/**
 * Benchmark dialog.
 * @author Jesper Öqvist <jesper@llbit.se>
 */
@SuppressWarnings("serial")
public class BenchmarkDialog extends JDialog implements RenderStatusListener {
	
	private JProgressBar progressBar = new JProgressBar();
	private JButton startBtn = new JButton();
	private JButton stopBtn = new JButton();
	private BenchmarkManager benchmark = null;
	private RenderContext context;
	
	/**
	 * Constructor
	 * @param parent 
	 * @param context 
	 */
	public BenchmarkDialog(JFrame parent, RenderContext context) {
		super(parent, "Benchmark");
		
		this.context = context;
		
		setModalityType(ModalityType.MODELESS);
		
		startBtn.setText("Start");
		startBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				startBenchmark();
			}
		});
		
		stopBtn.setText("Stop");
		stopBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				stopBenchmark();
			}
		});
		stopBtn.setEnabled(false);
		
		progressBar.setPreferredSize(new Dimension(400, 25));
		
		JPanel panel = new JPanel();
		GroupLayout layout = new GroupLayout(panel);
		panel.setLayout(layout);
		layout.setHorizontalGroup(layout.createSequentialGroup()
			.addContainerGap()
			.addGroup(layout.createParallelGroup()
				.addGroup(layout.createSequentialGroup()
					.addComponent(startBtn)
					.addPreferredGap(ComponentPlacement.UNRELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
					.addComponent(stopBtn)
				)
				.addComponent(progressBar)
			)
			.addContainerGap()
		);
		layout.setVerticalGroup(layout.createSequentialGroup()
			.addContainerGap()
			.addGroup(layout.createParallelGroup()
				.addComponent(startBtn)
				.addComponent(stopBtn)
			)
			.addPreferredGap(ComponentPlacement.UNRELATED)
			.addComponent(progressBar)
			.addContainerGap()
		);
		setContentPane(panel);
		pack();
		setLocationRelativeTo(parent);
		setVisible(true);
		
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
				stopBenchmark();
				if (benchmark != null)
					benchmark.interrupt();
			}
			@Override
			public void windowClosed(WindowEvent e) {
			}
			@Override
			public void windowActivated(WindowEvent e) {
			}
		});
	}
	
	private synchronized void startBenchmark() {
		if (benchmark == null) {
			benchmark = new BenchmarkManager(context, BenchmarkDialog.this);
			benchmark.start();
			startBtn.setEnabled(false);
			stopBtn.setEnabled(true);
		}
	}

	private synchronized void stopBenchmark() {
		if (benchmark != null) {
			benchmark.interrupt();
			benchmark = null;
			startBtn.setEnabled(true);
			stopBtn.setEnabled(false);
			progressBar.setValue(0);
		}
	}

	@Override
	public synchronized void setProgress(String task, int done, int start, int target) {
		progressBar.setMaximum(target);
		progressBar.setMinimum(start);
		progressBar.setValue(done);
		if (done == target) {
			benchmark = null;
			startBtn.setEnabled(true);
			stopBtn.setEnabled(false);
		}
	}

	@Override
	public void setProgress(String task, int done, int start, int target,
			String eta) {
		setProgress(task, done, start, target);
	}

	@Override
	public void chunksLoaded() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setRenderTime(long time) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setSamplesPerSecond(int sps) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setSPP(int spp) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void sceneSaved() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void sceneLoaded() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void renderStateChanged(boolean pathTrace, boolean paused) {
		// TODO Auto-generated method stub
		
	}
}

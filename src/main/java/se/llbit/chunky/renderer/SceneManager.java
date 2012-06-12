package se.llbit.chunky.renderer;

import java.io.File;
import java.io.IOException;

import javax.swing.JOptionPane;

import se.llbit.chunky.main.SceneLoadingError;
import se.llbit.chunky.renderer.ui.RenderControls;

public class SceneManager extends Thread {
	
	private final RenderController controller;
	private final File scenesDir;
	private String sceneName = "";
	private boolean load;
	private RenderControls controls;
	
	public SceneManager(RenderControls controls, RenderController controller) {
		
		super("Scene Manager");
		
		this.controller = controller;
		this.controls = controls;
		scenesDir = RenderController.createScenesDirectory();
	}
	
	public void run() {
		try {
			while (!isInterrupted()) {
				synchronized (this) {
					while (sceneName.isEmpty())
						wait();
					if (load) {
						try {
							controller.loadScene(controls, new File(scenesDir, sceneName + ".cvf"));
							sceneName = "";
						} catch (IOException e) {
							JOptionPane.showMessageDialog(controls,
									"<html>Could not load scene.<br>Reason: " + e.getMessage());
						} catch (SceneLoadingError e) {
							JOptionPane.showMessageDialog(controls,
									"<html>Could not open scene description.<br>Reason: " + e.getMessage());
						} catch (InterruptedException e) {
							JOptionPane.showMessageDialog(controls,
									"Scene loading was interrupted.");
						}
					} else {
						try {
							controller.saveScene(new File(scenesDir, sceneName + ".cvf"));
							controls.sceneSaved();
							sceneName = "";
						} catch (IOException e1) {
							JOptionPane.showMessageDialog(controls,
									"<html>Could not save scene.<br>Reason: " + e1.getMessage());
						} catch (InterruptedException e1) {
							JOptionPane.showMessageDialog(controls,
									"Scene saving was interrupted.");
						}
					}
				}
			}
		} catch (InterruptedException e) {
		}
	}
	
	public synchronized void loadScene(String name) {
		sceneName = name;
		load = true;
		notify();
	}
	
	public synchronized void saveScene(String name) {
		sceneName = name;
		load = false;
		notify();
	}

}

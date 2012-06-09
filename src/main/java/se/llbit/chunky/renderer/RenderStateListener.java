package se.llbit.chunky.renderer;

public interface RenderStateListener {
	void renderStateChanged(boolean pathTrace, boolean paused);
}

package se.llbit.chunky.quadtree.test;

import se.llbit.chunky.quadtree.Quadtree;

public class TestQuadtree {
	
	public static void main(String[] args) {
		Quadtree quad = new Quadtree(32);
		quad.set(20, -30, -10);
		quad.set(21, 1000, 67);
		System.out.println(""+quad.get(-30, -10));
		System.out.println(""+quad.get(1000, 67));
	}

}

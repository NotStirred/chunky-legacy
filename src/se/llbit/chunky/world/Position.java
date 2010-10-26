package se.llbit.chunky.world;

public class Position {
	public int x, z;
	
	public Position(int x, int z) {
		this.x = x;
		this.z = z;
	}
	
	public boolean equals(Object o) {
		if (o.hashCode() != hashCode())
			return false;
		if (o instanceof Position) {
			Position other = (Position) o;
			return other.x == x && other.z == z;
		}
		return false;
	}

	@Override
	public int hashCode() {
		return new Integer(x+z).hashCode();
	}

	public String getPosPathPart() {
		return "/"+x+"/"+z+"/c."+x+"."+z+".dat";
	}
}

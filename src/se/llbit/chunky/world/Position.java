package se.llbit.chunky.world;

public class Position {
	public int x, z;
	
	public Position(int x, int z) {
		this.x = x;
		this.z = z;
	}
	
	@Override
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
		return "/"+base32(mod64(x))+"/"+base32(mod64(z))+"/c."+base32(x)+"."+base32(z)+".dat";
	}
	
	private static final int mod64(int x) {
		x %= 64;
		x += 64;
		x %= 64;
		return x;
	}

	private static final String base32(int x) {
		String result = "";
		int t = Math.abs(x);
		do {
			int p = t % 36;
			if (p < 10)
				result = ""+p+result;
			else
				result = ""+(char)('a'+(p-10))+result;
			
			t /= 36;
		} while (t > 0);
		if (x < 0)
			result = "-"+result;
		return result;
	}
}

package se.llbit.util;

public class Base36 {

	public static String encode(int x) {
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
	
	public static int decode(String x) {
		byte[] bytes = x.toLowerCase().getBytes();
		int result = 0;
		for (int i = 0; i < bytes.length; ++i) {
			result *= 32;
			int b = bytes[i] & 0xFF;
			if (b >= 'a' && b <= 'z') {
				result += 10 + b - 'a';
			} else if (b >= '0' && b <= '9') {
				result += b - '0';
			}
		}
		return result;
	}

}

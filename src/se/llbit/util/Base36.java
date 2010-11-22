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
		boolean signed = false;
		if (bytes.length > 0 && bytes[0] == '-')
			signed = true;
		for (int i = signed ? 1 : 0; i < bytes.length; ++i) {
			result *= 32;
			int b = bytes[i] & 0xFF;
			if (b >= 'a' && b <= 'z') {
				result += 10 + b - 'a';
			} else if (b >= '0' && b <= '9') {
				result += b - '0';
			}
		}
		return signed ? -result : result;
	}

	public static boolean validate(String x) {
		byte[] bytes = x.toLowerCase().getBytes();
		boolean signed = false;
		if (bytes.length > 0 && bytes[0] == '-')
			signed = true;
		if (signed && bytes.length == 1 || (!signed && bytes.length == 0))
			return false;
		for (int i = signed ? 1 : 0; i < bytes.length; ++i) {
			int b = bytes[i] & 0xFF;
			if (!(b >= 'a' && b <= 'z') &&
					!(b >= '0' && b <= '9'))
				return false;
		}
		return true;
	}

}

public class AuxMethods {
	public static int byteToInteger(byte b) {
		if (b < 0) {
			int output = -(int)b;
			output |= 128;
			
			return output;
		}
		
		return (int)b;
	}
}

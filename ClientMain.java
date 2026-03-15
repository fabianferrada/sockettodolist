import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.UnknownHostException;
import java.net.Socket;
import java.util.Scanner;

public class ClientMain {
	public static void main(String[] args) {
		if (args.length != 2) {
			System.out.println("Usage: java client <ip> <port>");
			return;
		}
		
		try {
			Socket socket = new Socket(args[0], Integer.parseInt(args[1]));
			
			OutputStream os = socket.getOutputStream();
			InputStream is = socket.getInputStream();
			Scanner scanner = new Scanner(System.in);
			String command;
			
			do {
				command = scanner.nextLine();
				
				if (command.equals("LIST")) {
					os.write(command.getBytes());
					
					byte[] length = new byte[4];
					is.read(length);
					
					Integer l1 = AuxMethods.byteToInteger(length[0]) << 24;
					Integer l2 = AuxMethods.byteToInteger(length[1]) << 16;
					Integer l3 = AuxMethods.byteToInteger(length[2]) << 8;
					Integer l4 = AuxMethods.byteToInteger(length[3]);
					
					byte[] buff = new byte[l1 + l2 + l3 + l4];
					is.read(buff);
					
					System.out.println("Tasks:" + new String(buff));
				} else if (command.substring(0, 4).equals("ADD ")) {
					os.write(command.substring(0, 4).getBytes());
					
					Integer length3 = command.substring(4).length() >> 24;
					Integer length2 = command.substring(4).length() >> 16;
					Integer length1 = command.substring(4).length() >> 8;
					Integer length0 = command.substring(4).length();
					
					byte[] length = {
						length3.byteValue(),
						length2.byteValue(),
						length1.byteValue(),
						length0.byteValue()
					};
					
					os.write(length);
					
					os.write(command.substring(4).getBytes());
				}
				else if (!command.equals("EXIT")) {
					System.out.println("Invalid command!");
				}
			} while (!command.equals("EXIT"));
			
			os.write(command.substring(0, 4).getBytes());
			socket.close();
		} catch (UnknownHostException e) {
			System.out.println("Unknown host");
		} catch (IOException e) {
			System.out.println("Error creating the socket");
		}
	}
}

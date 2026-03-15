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
					
					byte[] buff = new byte[
						length[0] << 24 + length[1] << 16 + length[2] << 8 + length[3]
					];
					is.read(buff);
					
					System.out.println("Tasks:" + new String(buff));
				} else if (!command.equals("EXIT")) {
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

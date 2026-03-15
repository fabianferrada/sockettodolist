import java.lang.Runnable;
import java.lang.Runtime;
import java.lang.Thread;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.FileNotFoundException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

class Task implements Serializable {
	String description;
	Long timestamp;
	
	public Task(String description, long timestamp) {
		this.description = description;
		this.timestamp = timestamp;
	}
	
	public String toString() {
		return description + " " + timestamp.toString();
	}
	
	public String getDescription() {
		return this.description;
	}
	
	public void setDescription(String description) {
		this.description = description;
	}
	
	public long getTimestamp() {
		return this.timestamp;
	}
	
	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}
}

class ClientHandler implements Runnable {
	List<Task> tasks;
	Socket socket;
	
	public ClientHandler(List<Task> tasks, Socket socket) {
		this.tasks = tasks;
		this.socket = socket;
	}
	
	@Override
	public void run() {
		try {
			InputStream is = this.socket.getInputStream();
			String command;
			
			do {
				byte[] b = new byte[4];
				is.read(b, 0, 4);
				
				command = new String(b);
				
				if (command.equals("ADD ")) {
					byte[] length = new byte[4];
					is.read(length);
					
					Integer l1 = AuxMethods.byteToInteger(length[0]) << 24;
					Integer l2 = AuxMethods.byteToInteger(length[1]) << 16;
					Integer l3 = AuxMethods.byteToInteger(length[2]) << 8;
					Integer l4 = AuxMethods.byteToInteger(length[3]);
					
					byte[] description = new byte[l1 + l2 + l3 + l4];
					is.read(description);

					System.out.println("Adding new task: " + new String(description));

					this.tasks.add(new Task(new String(description), (new Date()).getTime()));
				} else if (command.equals("LIST")) {
					synchronized (this.tasks) {
						System.out.println("Listing tasks");
						
						String descriptions = "";
						Iterator i = this.tasks.iterator();
						OutputStream os = this.socket.getOutputStream();
						
						while (i.hasNext()) {
							descriptions += ((Task)i.next()).toString();
							descriptions += "\n";
						}
						
						Integer len3 = descriptions.length() >> 24;
						Integer len2 = descriptions.length() >> 16;
						Integer len1 = descriptions.length() >> 8;
						Integer len0 = descriptions.length();
						byte[] length = {
							len3.byteValue(),
							len2.byteValue(),
							len1.byteValue(),
							len0.byteValue()
						};
						
						os.write(length);
						os.write(descriptions.getBytes());
					}
				}
			} while (!command.equals("EXIT"));
			
			System.out.println("EXIT Received from client");
			this.socket.close();
		} catch (IOException e) {
			System.out.println("Error handling client socket: " + e.getMessage());
		}
	}
}

class Server {
	ServerSocket serverSocket;
	List<Task> tasks;
	
	public Server() throws IOException, ClassNotFoundException {
		serverSocket = new ServerSocket(12345);
		
		try {
			FileInputStream fis = new FileInputStream("list.ser");
			ObjectInputStream ois = new ObjectInputStream(fis);
			
			tasks = (List<Task>) ois.readObject();
			
			ois.close();
		} catch(FileNotFoundException e) {
			tasks = Collections.synchronizedList(new ArrayList<>());
		}
	}
	
	public void shutdown() {
		System.out.println("Shutdown detected. Saving tasks list");
		
		try {
			FileOutputStream fos = new FileOutputStream("list.ser");
			ObjectOutputStream oos = new ObjectOutputStream(fos);
			
			oos.writeObject(this.tasks);
			oos.close();
		} catch (FileNotFoundException e) {
			System.out.println("Error opening list file");
		} catch (IOException e) {
			System.out.println("Error obtaining file stream");
		}
	}
	
	public void accept() throws IOException {
		while (true) {
			Thread connection = new Thread(new ClientHandler(
				this.tasks, this.serverSocket.accept()
			));
			
			connection.start();
		}
	}
}

public class ServerMain {
	public static void main(String[] args) throws IOException, ClassNotFoundException {
		Server server = new Server();

		Runtime.getRuntime().addShutdownHook(new Thread(() -> server.shutdown()));

		server.accept();
	}
}

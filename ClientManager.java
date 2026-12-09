import java.io.*;
import java.net.Socket; //accesses network enpoints (IP addresses and such), allowing messages to transmit from one machine to another
public class ClientManager implements Runnable{
	
	private Socket socket;
	private WhiteboardMemory memory;
	private PrintWriter out; //works similar to system.out.println, but a unqiue object centered on formatting text, so out.println()
	private String name; //the client's name
	
	public ClientManager(Socket socket, WhiteboardMemory memory) {
		this.socket = socket;
		this.memory = memory;
	}
	
	@Override 
	public void run() {
		
		try{
			BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			out = new PrintWriter(socket.getOutputStream(), true);
			
			name = serverIn.readLine(); //reads the user's name
			memory.addUser(this); //adds user 
			
			String sentInLine;
			while ((sentInLine = serverIn.readLine()) != null){
				if (sentInLine.startsWith("LINE ")) { //each line message starts with LINE
					memory.addingLine(sentInLine, this);
				}
				else if (sentInLine.equals("CLEARED")){
					memory.reset(this);
				}
				else {
					System.out.println("Unrecognized Message from [" + name + "], " + sentInLine);
				}
			}
		}
		catch (IOException iE) {
			System.out.println("The Client [" + name + "] has disconnected.");
		}
		finally {
			memory.removeUser(this); //removes user
			try  {
				socket.close();
			} 
			catch (IOException iE) {
				
			}
		}
	}
	
	public void send(String message) {
		out.println(message);
	}
}

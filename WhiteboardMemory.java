import java.util.*;
import java.util.concurrent.Semaphore;

public class WhiteboardMemory {

	private Semaphore mutex = new Semaphore(1); 
	private List <String> history = new ArrayList<>();
	private List <ClientManager> users = new ArrayList<>();
	
	public void addingLine(String line, ClientManager from) {
        mutex.acquireUninterruptibly(); //Wait until permit for Semaphore (count = 1)
        try { //protected block
            history.add(line); // add a line on the whiteboard based on the memory
            sendMessage(line, from); //sends info of the line to other users
        } 
        
        finally {
            mutex.release(); //mutex is released and data is protected
        }
    }
	
	public void addUser(ClientManager user) { //for each user added, they are sent the message to then replay the history on their backend
		mutex.acquireUninterruptibly(); //the user getting the history is uninterrupted to always allow the history to be viewed on their end
		try {
			for (int i = 0; i < history.size(); i++) {
				String historicLine = history.get(i);
				user.send(historicLine); //user is sent all the visible lines on the whiteboard
			}
			users.add(user);
		}
		finally {
            mutex.release(); //mutex is released and data is protected
        }
	}
	
	public void removeUser(ClientManager user) {
		mutex.acquireUninterruptibly();
		try {
			users.remove(user); // removes the user from the list of users
		}
		finally {
            mutex.release(); //mutex is released and data is protected
        }
	}
	
	public void reset(ClientManager from) {
		mutex.acquireUninterruptibly();
		try {
			history.clear();
			sendMessage("CLEARED", from);
		}
		finally {
            mutex.release(); //mutex is released and data is protected
        }
	}
	
	
	private void sendMessage(String message, ClientManager exclude) {
		for (int i = 0; i < users.size(); i++) {
			ClientManager currUser = users.get(i);
			if (currUser != exclude) {
				currUser.send(message);
			}
		}
	}
}
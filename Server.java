// Server.java
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Server {
    private final int port;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final WhiteboardMemory memory = new WhiteboardMemory();

    public Server(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port);
            while (true) {
                Socket sock = serverSocket.accept();
                pool.execute(new ClientManager(sock, memory));
            }
        } finally {
            pool.shutdown();
        }
    }

    public static void main(String[] args) throws IOException {
        int port = 5555;
        if (args.length > 0) port = Integer.parseInt(args[0]);
        new Server(port).start();
    }
}
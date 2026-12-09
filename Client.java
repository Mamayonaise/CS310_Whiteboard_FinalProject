// Client.java
import java.io.*;
import java.net.*;
import javax.swing.*;
import java.awt.BorderLayout;

public class Client {
    public static void main(String[] args) throws IOException{
        String host = "localhost";
        int port = 5555;
        String name = "Client";

        if (args.length > 0) name = args[0];
        if (args.length > 1) host = args[1];
        if (args.length > 2) port = Integer.parseInt(args[2]);

        Socket socket = new Socket(host, port);
             BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Send name first
        	out.println(name);

            Canvas canvas = new Canvas();
            canvas.setOut(out);
            
            JButton reset = new JButton("Reset");
            reset.addActionListener(e -> {
                canvas.clear();
                out.println("CLEARED");
            });
            
            JFrame frame = new JFrame("Whiteboard - " + name);
            frame.add(canvas, BorderLayout.CENTER);
            frame.add(reset, BorderLayout.SOUTH);
            frame.setSize(600, 600);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
            
            // Thread to read messages from server and print them
            Thread reader = new Thread(() -> {
                try {
                    String s;
                    while ((s = serverIn.readLine()) != null) {
                        if (s.startsWith("LINE ")) {
                            String[] p = s.split(" ");
                            final int x1 = Integer.parseInt(p[1]);
                            final int y1 = Integer.parseInt(p[2]);
                            final int x2 = Integer.parseInt(p[3]);
                            final int y2 = Integer.parseInt(p[4]);
                            SwingUtilities.invokeLater(() -> canvas.addRemoteLine(x1, y1, x2, y2));
                        } else if (s.startsWith("CLEARED")) {
                            SwingUtilities.invokeLater(() -> canvas.clear());
                        }
                    }
                } catch (IOException ignored) {}
            });
            reader.setDaemon(true);
            reader.start();

            
        }
    
}
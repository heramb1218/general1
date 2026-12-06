import java.io.*;
import java.net.*;
import java.util.*;

// Q18: TCP Multithreaded Chat - Server
public class TcpChatServer {
    static final Set<PrintWriter> clients = Collections.synchronizedSet(new HashSet<>());

    static class ClientHandler extends Thread {
        Socket socket;
        ClientHandler(Socket s) { this.socket = s; }

        public void run() {
            PrintWriter out = null;
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                out = new PrintWriter(socket.getOutputStream(), true);
                clients.add(out);
                String msg;
                while ((msg = in.readLine()) != null) {
                    System.out.println("Broadcast: " + msg);
                    synchronized (clients) {
                        for (PrintWriter w : clients) {
                            if (w != out) w.println(msg);
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Client disconnected.");
            } finally {
                if (out != null) clients.remove(out);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        try (ServerSocket ss = new ServerSocket(5018)) {
            System.out.println("TCP Multithreaded Chat Server listening on port 5018...");
            while (true) {
                new ClientHandler(ss.accept()).start();
            }
        }
    }
}


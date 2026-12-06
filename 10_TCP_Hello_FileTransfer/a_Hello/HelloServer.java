import java.io.*;
import java.net.*;

// Q10(a): TCP Say Hello - Server
public class HelloServer {
    public static void main(String[] args) throws Exception {
        try (ServerSocket ss = new ServerSocket(5010)) {
            System.out.println("Hello Server listening on port 5010...");
            try (Socket s = ss.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                 PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {

                String msg = in.readLine();
                System.out.println("Client says: " + msg);
                out.println("Hello from Server! Nice to meet you.");
            }
        }
    }
}


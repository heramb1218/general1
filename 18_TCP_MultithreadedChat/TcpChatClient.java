import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q18: TCP Multithreaded Chat - Client
public class TcpChatClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Server IP (e.g. 127.0.0.1): ");
        String ip = sc.nextLine();
        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        try (Socket s = new Socket(ip, 5018);
             PrintWriter out = new PrintWriter(s.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {

            // Receiver thread
            new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        System.out.println("\n" + line);
                        System.out.print("> ");
                    }
                } catch (IOException ignored) {}
            }).start();

            System.out.println("Connected! Type messages (or 'exit' to quit):");
            while (true) {
                System.out.print("> ");
                String msg = sc.nextLine();
                if (msg.equalsIgnoreCase("exit")) break;
                out.println(name + ": " + msg);
            }
        }
    }
}


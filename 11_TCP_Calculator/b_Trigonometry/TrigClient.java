import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q11(b): TCP Trigonometry Calculator - Client
public class TrigClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Server IP (e.g. 127.0.0.1): ");
        String ip = sc.nextLine();

        try (Socket s = new Socket(ip, 5013);
             PrintWriter out = new PrintWriter(s.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {

            System.out.println("Enter queries like 'sin 30', 'cos 60', 'tan 45' (or 'exit'):");
            while (true) {
                System.out.print("> ");
                String expr = sc.nextLine();
                out.println(expr);
                if (expr.equalsIgnoreCase("exit")) break;
                System.out.println(in.readLine());
            }
        }
    }
}


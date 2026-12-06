import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q10(a): TCP Say Hello - Client
public class HelloClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Server IP (e.g. 127.0.0.1): ");
        String ip = sc.nextLine();

        try (Socket s = new Socket(ip, 5010);
             PrintWriter out = new PrintWriter(s.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {

            out.println("Hello from Client!");
            System.out.println("Server says: " + in.readLine());
        }
    }
}


import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q6: Go-Back-N ARQ - Peer-to-Peer Receiver
public class GbnReceiver {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Simulate loss of which frame? (-1 for none): ");
        int dropFrame = sc.nextInt();

        try (ServerSocket ss = new ServerSocket(5006)) {
            System.out.println("Go-Back-N Receiver listening on port 5006...");
            try (Socket s = ss.accept();
                 DataInputStream in = new DataInputStream(s.getInputStream());
                 DataOutputStream out = new DataOutputStream(s.getOutputStream())) {

                int total = in.readInt();
                int expected = 0;
                boolean droppedOnce = false;

                while (expected < total) {
                    int seq = in.readInt();
                    if (seq == dropFrame && !droppedOnce) {
                        System.out.println("Simulated LOSS of Frame " + seq);
                        droppedOnce = true;
                        continue;
                    }

                    if (seq == expected) {
                        System.out.println("Accepted Frame " + seq + " -> Sending ACK " + (expected + 1));
                        expected++;
                        out.writeInt(expected);
                        out.flush();
                    } else {
                        System.out.println("Out-of-order Frame " + seq + " discarded (expected " + expected + ")");
                    }
                }
                System.out.println("All frames received.");
            }
        }
    }
}


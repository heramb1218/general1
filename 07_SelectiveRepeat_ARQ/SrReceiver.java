import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q7: Selective Repeat ARQ - Peer-to-Peer Receiver
public class SrReceiver {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Simulate loss of which frame? (-1 for none): ");
        int dropFrame = sc.nextInt();

        try (ServerSocket ss = new ServerSocket(5007)) {
            System.out.println("Selective Repeat Receiver listening on port 5007...");
            try (Socket s = ss.accept();
                 DataInputStream in = new DataInputStream(s.getInputStream());
                 DataOutputStream out = new DataOutputStream(s.getOutputStream())) {

                int total = in.readInt();
                int win = in.readInt();
                boolean[] received = new boolean[total];
                boolean droppedOnce = false;
                int base = 0;

                while (base < total) {
                    int seq = in.readInt();
                    if (seq == dropFrame && !droppedOnce) {
                        System.out.println("Simulated LOSS of Frame " + seq + " -> Sending NACK " + seq);
                        droppedOnce = true;
                        out.writeUTF("NACK " + seq);
                    } else {
                        received[seq] = true;
                        System.out.println("Buffered Frame " + seq + " -> Sending ACK " + seq);
                        out.writeUTF("ACK " + seq);
                    }
                    out.flush();

                    while (base < total && received[base]) {
                        System.out.println("Delivered Frame " + base + " to upper layer.");
                        base++;
                    }
                }
                System.out.println("All frames received.");
            }
        }
    }
}


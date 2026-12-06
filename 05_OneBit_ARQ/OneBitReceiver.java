import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q5: One-Bit Sliding Window (Stop-and-Wait ARQ) - Peer-to-Peer Receiver
public class OneBitReceiver {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Simulate loss of which frame index? (-1 for none): ");
        int dropIdx = sc.nextInt();

        try (ServerSocket ss = new ServerSocket(5005)) {
            System.out.println("One-Bit ARQ Receiver listening on port 5005...");
            try (Socket s = ss.accept();
                 DataInputStream in = new DataInputStream(s.getInputStream());
                 DataOutputStream out = new DataOutputStream(s.getOutputStream())) {

                int total = in.readInt();
                int expected = 0;
                int count = 0;
                boolean droppedOnce = false;

                while (count < total) {
                    int seq = in.readInt();
                    String data = in.readUTF();

                    if (count == dropIdx && !droppedOnce) {
                        System.out.println("Simulated LOSS of " + data + " [Seq=" + seq + "] (no ACK sent)");
                        droppedOnce = true;
                        continue;
                    }

                    if (seq == expected) {
                        System.out.println("Accepted " + data + " [Seq=" + seq + "] -> Sending ACK " + (1 - expected));
                        expected = 1 - expected;
                        count++;
                    } else {
                        System.out.println("Duplicate " + data + " [Seq=" + seq + "] -> Resending ACK " + expected);
                    }
                    out.writeInt(expected);
                    out.flush();
                }
                System.out.println("All frames received.");
            }
        }
    }
}


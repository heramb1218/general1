import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q6: Go-Back-N ARQ - Peer-to-Peer Sender
public class GbnSender {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Receiver IP (e.g. 127.0.0.1): ");
        String ip = sc.nextLine();
        System.out.print("Enter total number of frames: ");
        int total = sc.nextInt();
        System.out.print("Enter window size (N): ");
        int win = sc.nextInt();

        try (Socket s = new Socket(ip, 5006);
             DataOutputStream out = new DataOutputStream(s.getOutputStream());
             DataInputStream in = new DataInputStream(s.getInputStream())) {

            s.setSoTimeout(2000);
            out.writeInt(total);

            int base = 0;
            while (base < total) {
                int end = Math.min(base + win, total);
                for (int i = base; i < end; i++) {
                    System.out.println("Sending Frame " + i);
                    out.writeInt(i);
                }
                out.flush();

                try {
                    while (base < end) {
                        int ack = in.readInt(); // Receiver sends next expected frame
                        System.out.println("Received ACK for up to Frame " + (ack - 1) + " (next expected=" + ack + ")");
                        if (ack > base) {
                            base = ack;
                        }
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("Timeout! Go-Back-N: retransmitting from Frame " + base + "\n");
                }
            }
            System.out.println("All frames sent successfully.");
        }
    }
}


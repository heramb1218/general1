import java.io.*;
import java.net.*;
import java.util.*;

// Q7: Selective Repeat ARQ - Peer-to-Peer Sender
public class SrSender {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Receiver IP (e.g. 127.0.0.1): ");
        String ip = sc.nextLine();
        System.out.print("Enter total number of frames: ");
        int total = sc.nextInt();
        System.out.print("Enter window size: ");
        int win = sc.nextInt();

        try (Socket s = new Socket(ip, 5007);
             DataOutputStream out = new DataOutputStream(s.getOutputStream());
             DataInputStream in = new DataInputStream(s.getInputStream())) {

            out.writeInt(total);
            out.writeInt(win);

            boolean[] acked = new boolean[total];
            int base = 0;

            while (base < total) {
                int end = Math.min(base + win, total);
                for (int i = base; i < end; i++) {
                    if (!acked[i]) {
                        System.out.println("Sending Frame " + i);
                        out.writeInt(i);
                    }
                }
                out.flush();

                // Read responses for this round
                for (int i = base; i < end; i++) {
                    if (acked[i]) continue;
                    String resp = in.readUTF(); // "ACK <id>" or "NACK <id>"
                    String[] parts = resp.split(" ");
                    int id = Integer.parseInt(parts[1]);
                    if (parts[0].equals("ACK")) {
                        System.out.println("Received ACK " + id);
                        acked[id] = true;
                    } else {
                        System.out.println("Received NACK " + id + " -> will retransmit ONLY Frame " + id);
                    }
                }
                while (base < total && acked[base]) base++;
            }
            System.out.println("All frames sent successfully.");
        }
    }
}


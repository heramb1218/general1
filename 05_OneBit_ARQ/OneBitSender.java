import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q5: One-Bit Sliding Window (Stop-and-Wait ARQ) - Peer-to-Peer Sender
public class OneBitSender {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Receiver IP (e.g. 127.0.0.1): ");
        String ip = sc.nextLine();
        System.out.print("Enter number of frames to send: ");
        int total = sc.nextInt();

        try (Socket s = new Socket(ip, 5005);
             DataOutputStream out = new DataOutputStream(s.getOutputStream());
             DataInputStream in = new DataInputStream(s.getInputStream())) {

            s.setSoTimeout(2000);
            out.writeInt(total);

            int seq = 0;
            for (int i = 0; i < total; i++) {
                String data = "Frame-" + i;
                while (true) {
                    System.out.println("Sending " + data + " [Seq=" + seq + "]");
                    out.writeInt(seq);
                    out.writeUTF(data);
                    out.flush();

                    try {
                        int ack = in.readInt();
                        if (ack == (1 - seq)) {
                            System.out.println("Received ACK " + ack + "\n");
                            seq = 1 - seq;
                            break;
                        }
                    } catch (SocketTimeoutException e) {
                        System.out.println("Timeout! Retransmitting " + data + " [Seq=" + seq + "]");
                    }
                }
            }
            System.out.println("All frames sent successfully.");
        }
    }
}


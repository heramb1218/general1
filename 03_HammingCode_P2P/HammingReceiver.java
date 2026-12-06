import java.io.*;
import java.net.*;

// Q3: Hamming Code (7-bit or 8-bit ASCII) - Peer-to-Peer Receiver
public class HammingReceiver {
    public static void main(String[] args) throws Exception {
        try (ServerSocket ss = new ServerSocket(5003)) {
            System.out.println("Hamming Receiver listening on port 5003...");
            try (Socket s = ss.accept();
                 DataInputStream in = new DataInputStream(s.getInputStream())) {

                int bits = in.readInt();
                String received = in.readUTF();
                int n = received.length();
                int[] code = new int[n + 1];
                for (int i = 1; i <= n; i++) code[i] = received.charAt(i - 1) - '0';

                System.out.println("Received (" + bits + "-bit mode): " + received);

                // Compute syndrome
                int r = 0;
                while ((1 << r) <= n) r++;
                int errorPos = 0;
                for (int p = 0; p < r; p++) {
                    int pos = 1 << p;
                    int parity = 0;
                    for (int i = 1; i <= n; i++) {
                        if ((i & pos) != 0) parity ^= code[i];
                    }
                    if (parity != 0) errorPos += pos;
                }

                if (errorPos == 0) {
                    System.out.println("No error detected.");
                } else {
                    System.out.println("Error detected at bit position: " + errorPos);
                    code[errorPos] ^= 1;
                    System.out.println("Error corrected!");
                }

                // Extract data bits
                StringBuilder dataBits = new StringBuilder();
                for (int i = 1; i <= n; i++) {
                    if ((i & (i - 1)) != 0) dataBits.append(code[i]);
                }
                char ch = (char) Integer.parseInt(dataBits.toString(), 2);
                System.out.println("Decoded ASCII Binary: " + dataBits + " -> '" + ch + "'");
            }
        }
    }
}


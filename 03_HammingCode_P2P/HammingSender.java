import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q3: Hamming Code (7-bit or 8-bit ASCII) - Peer-to-Peer Sender
public class HammingSender {
    static int[] encodeHamming(String dataBits) {
        int m = dataBits.length();
        int r = 0;
        while ((1 << r) < (m + r + 1)) r++;

        int n = m + r;
        int[] code = new int[n + 1]; // 1-indexed

        // Place data bits (MSB first in positions that are not powers of 2)
        int j = 0;
        for (int i = 1; i <= n; i++) {
            if ((i & (i - 1)) != 0) {
                code[i] = dataBits.charAt(j++) - '0';
            }
        }

        // Calculate even parity bits at powers of 2
        for (int p = 0; p < r; p++) {
            int pos = 1 << p;
            int parity = 0;
            for (int i = 1; i <= n; i++) {
                if ((i & pos) != 0) parity ^= code[i];
            }
            code[pos] = parity;
        }
        return code;
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Server IP (e.g. 127.0.0.1): ");
        String ip = sc.nextLine();
        System.out.print("Enter a character: ");
        char ch = sc.nextLine().charAt(0);
        System.out.print("Bit mode (7 or 8): ");
        int bits = sc.nextInt();

        String bin = String.format("%" + bits + "s", Integer.toBinaryString(ch & ((1 << bits) - 1))).replace(' ', '0');
        System.out.println("ASCII Binary (" + bits + "-bit): " + bin);

        int[] code = encodeHamming(bin);
        System.out.print("Encoded Hamming Code: ");
        for (int i = 1; i < code.length; i++) System.out.print(code[i]);
        System.out.println();

        System.out.print("Inject 1-bit error? Enter bit position (1-" + (code.length - 1) + ", or 0 for none): ");
        int errPos = sc.nextInt();
        if (errPos >= 1 && errPos < code.length) {
            code[errPos] ^= 1;
            System.out.println("Flipped bit at position " + errPos);
        }

        StringBuilder payload = new StringBuilder();
        for (int i = 1; i < code.length; i++) payload.append(code[i]);

        try (Socket s = new Socket(ip, 5003);
             DataOutputStream out = new DataOutputStream(s.getOutputStream())) {
            out.writeInt(bits);
            out.writeUTF(payload.toString());
            System.out.println("Sent Hamming frame to receiver.");
        }
    }
}


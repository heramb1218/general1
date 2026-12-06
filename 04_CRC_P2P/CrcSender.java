import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q4: CRC Error Detection - Peer-to-Peer Sender
public class CrcSender {
    static String xorDivide(String dividend, String divisor) {
        char[] rem = dividend.toCharArray();
        int n = divisor.length();
        for (int i = 0; i <= rem.length - n; i++) {
            if (rem[i] == '1') {
                for (int j = 0; j < n; j++) {
                    rem[i + j] = (rem[i + j] == divisor.charAt(j)) ? '0' : '1';
                }
            }
        }
        return new String(rem).substring(rem.length - (n - 1));
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Server IP (e.g. 127.0.0.1): ");
        String ip = sc.nextLine();
        System.out.print("Enter binary data (e.g. 1101011011): ");
        String data = sc.nextLine();
        System.out.print("Enter generator polynomial (e.g. 10011): ");
        String gen = sc.nextLine();

        String padded = data + "0".repeat(gen.length() - 1);
        String crc = xorDivide(padded, gen);
        String codeword = data + crc;
        System.out.println("CRC Remainder: " + crc);
        System.out.println("Transmitted Codeword: " + codeword);

        System.out.print("Flip a bit to simulate error? (1-based index, 0 for none): ");
        int pos = sc.nextInt();
        if (pos >= 1 && pos <= codeword.length()) {
            char[] arr = codeword.toCharArray();
            arr[pos - 1] = (arr[pos - 1] == '0') ? '1' : '0';
            codeword = new String(arr);
            System.out.println("Corrupted Codeword: " + codeword);
        }

        try (Socket s = new Socket(ip, 5004);
             DataOutputStream out = new DataOutputStream(s.getOutputStream())) {
            out.writeUTF(gen);
            out.writeUTF(codeword);
            System.out.println("Sent CRC frame to receiver.");
        }
    }
}


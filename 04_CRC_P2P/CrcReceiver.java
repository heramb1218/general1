import java.io.*;
import java.net.*;

// Q4: CRC Error Detection - Peer-to-Peer Receiver
public class CrcReceiver {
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
        try (ServerSocket ss = new ServerSocket(5004)) {
            System.out.println("CRC Receiver listening on port 5004...");
            try (Socket s = ss.accept();
                 DataInputStream in = new DataInputStream(s.getInputStream())) {

                String gen = in.readUTF();
                String codeword = in.readUTF();
                System.out.println("Received Codeword: " + codeword);
                System.out.println("Generator: " + gen);

                String rem = xorDivide(codeword, gen);
                System.out.println("Remainder: " + rem);

                if (rem.contains("1")) {
                    System.out.println("Status: ERROR DETECTED in received frame!");
                } else {
                    String data = codeword.substring(0, codeword.length() - (gen.length() - 1));
                    System.out.println("Status: No error. Original data: " + data);
                }
            }
        }
    }
}


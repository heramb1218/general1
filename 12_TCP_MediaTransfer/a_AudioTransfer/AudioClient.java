import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q12(a): TCP Audio File Transfer - Client
public class AudioClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Server IP (e.g. 127.0.0.1): ");
        String ip = sc.nextLine();
        System.out.print("Enter audio file path (e.g. song.mp3 / sample.wav): ");
        File file = new File(sc.nextLine());

        try (Socket s = new Socket(ip, 5014);
             DataOutputStream out = new DataOutputStream(s.getOutputStream());
             FileInputStream fis = new FileInputStream(file)) {

            out.writeUTF(file.getName());
            out.writeLong(file.length());

            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            out.flush();
            System.out.println("Audio file sent: " + file.getName());
        }
    }
}


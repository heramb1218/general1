import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q10(b): TCP File Transfer - Client (Sender)
public class FileClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Server IP (e.g. 127.0.0.1): ");
        String ip = sc.nextLine();
        System.out.print("Enter file path to send: ");
        File file = new File(sc.nextLine());

        try (Socket s = new Socket(ip, 5011);
             DataOutputStream out = new DataOutputStream(s.getOutputStream());
             FileInputStream fis = new FileInputStream(file)) {

            out.writeUTF(file.getName());
            out.writeLong(file.length());

            byte[] buf = new byte[4096];
            int read;
            while ((read = fis.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
            out.flush();
            System.out.println("File sent: " + file.getName());
        }
    }
}


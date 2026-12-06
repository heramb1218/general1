import java.io.*;
import java.net.*;

// Q12(a): TCP Audio File Transfer - Server
public class AudioServer {
    public static void main(String[] args) throws Exception {
        try (ServerSocket ss = new ServerSocket(5014)) {
            System.out.println("Audio Transfer Server listening on port 5014...");
            try (Socket s = ss.accept();
                 DataInputStream in = new DataInputStream(s.getInputStream())) {

                String fileName = "received_audio_" + in.readUTF();
                long size = in.readLong();
                try (FileOutputStream fos = new FileOutputStream(fileName)) {
                    byte[] buf = new byte[4096];
                    long rem = size;
                    while (rem > 0) {
                        int n = in.read(buf, 0, (int) Math.min(buf.length, rem));
                        if (n == -1) break;
                        fos.write(buf, 0, n);
                        rem -= n;
                    }
                }
                System.out.println("Audio file received: " + fileName + " (" + size + " bytes)");
            }
        }
    }
}


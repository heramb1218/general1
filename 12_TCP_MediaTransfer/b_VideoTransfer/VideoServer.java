import java.io.*;
import java.net.*;

// Q12(b): TCP Video File Transfer - Server
public class VideoServer {
    public static void main(String[] args) throws Exception {
        try (ServerSocket ss = new ServerSocket(5015)) {
            System.out.println("Video Transfer Server listening on port 5015...");
            try (Socket s = ss.accept();
                 DataInputStream in = new DataInputStream(s.getInputStream())) {

                String fileName = "received_video_" + in.readUTF();
                long size = in.readLong();
                try (FileOutputStream fos = new FileOutputStream(fileName)) {
                    byte[] buf = new byte[8192];
                    long rem = size;
                    while (rem > 0) {
                        int n = in.read(buf, 0, (int) Math.min(buf.length, rem));
                        if (n == -1) break;
                        fos.write(buf, 0, n);
                        rem -= n;
                    }
                }
                System.out.println("Video file received: " + fileName + " (" + size + " bytes)");
            }
        }
    }
}


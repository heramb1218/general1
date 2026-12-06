import java.io.*;
import java.net.*;

// Q10(b): TCP File Transfer - Server (Receiver)
public class FileServer {
    public static void main(String[] args) throws Exception {
        try (ServerSocket ss = new ServerSocket(5011)) {
            System.out.println("File Server listening on port 5011...");
            try (Socket s = ss.accept();
                 DataInputStream in = new DataInputStream(s.getInputStream())) {

                String fileName = "received_" + in.readUTF();
                long size = in.readLong();
                try (FileOutputStream fos = new FileOutputStream(fileName)) {
                    byte[] buf = new byte[4096];
                    long remaining = size;
                    while (remaining > 0) {
                        int read = in.read(buf, 0, (int) Math.min(buf.length, remaining));
                        if (read == -1) break;
                        fos.write(buf, 0, read);
                        remaining -= read;
                    }
                }
                System.out.println("File saved as: " + fileName + " (" + size + " bytes)");
            }
        }
    }
}


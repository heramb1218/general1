import java.io.*;
import java.net.*;

// Q13: UDP File Transfer (Script, Text, Audio, Video) - Server
public class UdpFileServer {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket ds = new DatagramSocket(5013)) {
            System.out.println("UDP File Server listening on port 5013...");
            byte[] buf = new byte[4096];

            while (true) {
                // 1. Receive filename
                DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                ds.receive(pkt);
                String header = new String(pkt.getData(), 0, pkt.getLength());
                if (header.equals("DONE")) {
                    System.out.println("All files received. Server exiting.");
                    break;
                }

                String outName = "received_" + header;
                System.out.println("Receiving: " + outName);
                try (FileOutputStream fos = new FileOutputStream(outName)) {
                    while (true) {
                        pkt = new DatagramPacket(buf, buf.length);
                        ds.receive(pkt);
                        if (pkt.getLength() == 3 && new String(pkt.getData(), 0, 3).equals("EOF")) {
                            break;
                        }
                        fos.write(pkt.getData(), 0, pkt.getLength());
                    }
                }
                System.out.println("Saved: " + outName);
            }
        }
    }
}


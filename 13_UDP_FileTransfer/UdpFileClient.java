import java.io.*;
import java.net.*;
import java.util.Scanner;

// Q13: UDP File Transfer (Script, Text, Audio, Video) - Client
public class UdpFileClient {
    static void sendFile(DatagramSocket ds, InetAddress addr, int port, File file) throws Exception {
        byte[] nameBytes = file.getName().getBytes();
        ds.send(new DatagramPacket(nameBytes, nameBytes.length, addr, port));

        byte[] buf = new byte[4096];
        try (FileInputStream fis = new FileInputStream(file)) {
            int n;
            while ((n = fis.read(buf)) != -1) {
                ds.send(new DatagramPacket(buf, n, addr, port));
                Thread.sleep(2); // small pacing to avoid UDP buffer overflow
            }
        }
        byte[] eof = "EOF".getBytes();
        ds.send(new DatagramPacket(eof, eof.length, addr, port));
        System.out.println("Sent: " + file.getName());
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Server IP (e.g. 127.0.0.1): ");
        InetAddress addr = InetAddress.getByName(sc.nextLine());

        String[] types = {"Script (.sh/.py)", "Text (.txt)", "Audio (.mp3/.wav)", "Video (.mp4)"};
        try (DatagramSocket ds = new DatagramSocket()) {
            for (String type : types) {
                System.out.print("Enter path for " + type + " file: ");
                File f = new File(sc.nextLine());
                sendFile(ds, addr, 5013, f);
            }
            byte[] done = "DONE".getBytes();
            ds.send(new DatagramPacket(done, done.length, addr, 5013));
            System.out.println("All 4 files transferred over UDP.");
        }
    }
}


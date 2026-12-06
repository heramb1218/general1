import java.net.*;
import java.util.Scanner;

// Q19: UDP Multithreaded Chat - Client
public class UdpChatClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Server IP (e.g. 127.0.0.1): ");
        InetAddress ip = InetAddress.getByName(sc.nextLine());
        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        try (DatagramSocket ds = new DatagramSocket()) {
            // Receiver thread
            new Thread(() -> {
                byte[] buf = new byte[1024];
                while (!ds.isClosed()) {
                    try {
                        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                        ds.receive(pkt);
                        System.out.println("\n" + new String(pkt.getData(), 0, pkt.getLength()));
                        System.out.print("> ");
                    } catch (Exception ignored) {}
                }
            }).start();

            System.out.println("Connected! Type messages (or 'exit' to quit):");
            while (true) {
                System.out.print("> ");
                String msg = sc.nextLine();
                if (msg.equalsIgnoreCase("exit")) break;
                byte[] data = (name + ": " + msg).getBytes();
                ds.send(new DatagramPacket(data, data.length, ip, 5019));
            }
        }
    }
}


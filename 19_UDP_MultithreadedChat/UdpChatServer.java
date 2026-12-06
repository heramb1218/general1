import java.net.*;
import java.util.*;

// Q19: UDP Multithreaded Chat - Server
public class UdpChatServer {
    static final Set<SocketAddress> clients = Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) throws Exception {
        try (DatagramSocket ds = new DatagramSocket(5019)) {
            System.out.println("UDP Multithreaded Chat Server listening on port 5019...");
            byte[] buf = new byte[1024];

            while (true) {
                DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                ds.receive(pkt);
                SocketAddress sender = pkt.getSocketAddress();
                clients.add(sender);

                byte[] data = Arrays.copyOf(pkt.getData(), pkt.getLength());
                String msg = new String(data);
                System.out.println("Broadcast: " + msg);

                // Spawn a thread to broadcast without blocking receive loop
                new Thread(() -> {
                    synchronized (clients) {
                        for (SocketAddress c : clients) {
                            if (!c.equals(sender)) {
                                try {
                                    ds.send(new DatagramPacket(data, data.length, c));
                                } catch (Exception ignored) {}
                            }
                        }
                    }
                }).start();
            }
        }
    }
}


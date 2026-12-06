import java.io.*;
import java.util.Scanner;

// Q17: Packet Format Analyzer (Ethernet, IPv4, TCP, UDP)
// Parses either a Wireshark .pcap file or a hex byte string of a captured frame.
public class PacketAnalyzer {
    static int u8(byte[] b, int i) { return b[i] & 0xFF; }
    static int u16(byte[] b, int i) { return (u8(b, i) << 8) | u8(b, i + 1); }
    static long u32(byte[] b, int i) {
        return ((long) u16(b, i) << 16) | u16(b, i + 2);
    }

    static String mac(byte[] b, int off) {
        return String.format("%02x:%02x:%02x:%02x:%02x:%02x",
                u8(b, off), u8(b, off+1), u8(b, off+2), u8(b, off+3), u8(b, off+4), u8(b, off+5));
    }

    static String ip(byte[] b, int off) {
        return u8(b, off) + "." + u8(b, off+1) + "." + u8(b, off+2) + "." + u8(b, off+3);
    }

    static void analyzePacket(byte[] pkt) {
        System.out.println("=== 1. ETHERNET HEADER (14 bytes) ===");
        System.out.println("Destination MAC : " + mac(pkt, 0));
        System.out.println("Source MAC      : " + mac(pkt, 6));
        int etherType = u16(pkt, 12);
        System.out.printf("EtherType       : 0x%04X%n", etherType);
        if (etherType != 0x0800) {
            System.out.println("Not an IPv4 packet.");
            return;
        }

        int ipOff = 14;
        int ihl = (u8(pkt, ipOff) & 0x0F) * 4;
        int proto = u8(pkt, ipOff + 9);
        System.out.println("\n=== 2. IPv4 HEADER (" + ihl + " bytes) ===");
        System.out.println("Version         : " + (u8(pkt, ipOff) >> 4));
        System.out.println("Total Length    : " + u16(pkt, ipOff + 2));
        System.out.println("TTL             : " + u8(pkt, ipOff + 8));
        System.out.println("Protocol        : " + proto + (proto == 6 ? " (TCP)" : proto == 17 ? " (UDP)" : ""));
        System.out.println("Source IP       : " + ip(pkt, ipOff + 12));
        System.out.println("Destination IP  : " + ip(pkt, ipOff + 16));

        int trOff = ipOff + ihl;
        if (proto == 6) {
            System.out.println("\n=== 3. TCP HEADER ===");
            System.out.println("Source Port     : " + u16(pkt, trOff));
            System.out.println("Destination Port: " + u16(pkt, trOff + 2));
            System.out.println("Sequence Number : " + u32(pkt, trOff + 4));
            System.out.println("Ack Number      : " + u32(pkt, trOff + 8));
            System.out.printf("Flags           : 0x%02X%n", u8(pkt, trOff + 13));
        } else if (proto == 17) {
            System.out.println("\n=== 4. UDP HEADER ===");
            System.out.println("Source Port     : " + u16(pkt, trOff));
            System.out.println("Destination Port: " + u16(pkt, trOff + 2));
            System.out.println("Length          : " + u16(pkt, trOff + 4));
            System.out.printf("Checksum        : 0x%04X%n", u16(pkt, trOff + 6));
        }
    }

    static byte[] hexToBytes(String hex) {
        hex = hex.replaceAll("\\s+", "");
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }
        return out;
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter .pcap file path (or press Enter to use sample TCP packet): ");
        String path = sc.nextLine().trim();

        if (path.isEmpty()) {
            // Sample Ethernet + IPv4 + TCP SYN packet
            String sample = "00112233445566778899aabb0800"
                    + "450000280001000040067ccee0a80102c0a80101"
                    + "c3500050000000010000000050027210abcd0000";
            analyzePacket(hexToBytes(sample));
        } else {
            try (DataInputStream in = new DataInputStream(new FileInputStream(path))) {
                in.skipBytes(24); // PCAP global header
                in.skipBytes(8);  // ts_sec + ts_usec
                int inclLen = Integer.reverseBytes(in.readInt());
                in.skipBytes(4);  // orig_len
                byte[] pkt = new byte[inclLen];
                in.readFully(pkt);
                analyzePacket(pkt);
            }
        }
    }
}


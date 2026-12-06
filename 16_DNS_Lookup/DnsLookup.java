import java.net.*;
import java.util.Scanner;

// Q16: DNS Lookup (IP -> URL/Host and URL/Host -> IP)
public class DnsLookup {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter IP address or URL/Hostname: ");
        String input = sc.nextLine().trim();

        // Strip protocol and path if user enters a full URL
        String host = input.replaceFirst("^https?://", "").split("/")[0];

        try {
            InetAddress addr = InetAddress.getByName(host);
            System.out.println("Host Name / URL : " + addr.getHostName());
            System.out.println("IP Address      : " + addr.getHostAddress());
        } catch (UnknownHostException e) {
            System.out.println("Could not resolve: " + input);
        }
    }
}


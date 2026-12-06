import java.io.*;
import java.net.*;

// Q11(b): TCP Trigonometry Calculator - Server
public class TrigServer {
    public static void main(String[] args) throws Exception {
        try (ServerSocket ss = new ServerSocket(5013)) {
            System.out.println("Trigonometry Calculator Server listening on port 5013...");
            try (Socket s = ss.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                 PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {

                String line;
                while ((line = in.readLine()) != null && !line.equalsIgnoreCase("exit")) {
                    String[] p = line.trim().split("\\s+");
                    if (p.length != 2) {
                        out.println("Error: Use format <sin|cos|tan> <angle_in_degrees>");
                        continue;
                    }
                    String fn = p[0].toLowerCase();
                    double deg = Double.parseDouble(p[1]);
                    double rad = Math.toRadians(deg);
                    double res;
                    switch (fn) {
                        case "sin": res = Math.sin(rad); break;
                        case "cos": res = Math.cos(rad); break;
                        case "tan": res = Math.tan(rad); break;
                        default: out.println("Unknown function: " + fn); continue;
                    }
                    out.printf("%s(%.2f deg) = %.6f%n", fn, deg, res);
                }
            }
        }
    }
}


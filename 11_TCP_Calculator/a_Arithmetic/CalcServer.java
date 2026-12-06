import java.io.*;
import java.net.*;

// Q11(a): TCP Arithmetic Calculator - Server
public class CalcServer {
    public static void main(String[] args) throws Exception {
        try (ServerSocket ss = new ServerSocket(5012)) {
            System.out.println("Arithmetic Calculator Server listening on port 5012...");
            try (Socket s = ss.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                 PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {

                String line;
                while ((line = in.readLine()) != null && !line.equalsIgnoreCase("exit")) {
                    String[] p = line.trim().split("\\s+");
                    if (p.length != 3) {
                        out.println("Error: Use format <num1> <op> <num2>");
                        continue;
                    }
                    double a = Double.parseDouble(p[0]);
                    String op = p[1];
                    double b = Double.parseDouble(p[2]);
                    double res;
                    switch (op) {
                        case "+": res = a + b; break;
                        case "-": res = a - b; break;
                        case "*": res = a * b; break;
                        case "/": res = (b != 0) ? a / b : Double.NaN; break;
                        case "%": res = (b != 0) ? a % b : Double.NaN; break;
                        default: out.println("Unknown operator: " + op); continue;
                    }
                    out.println("Result = " + res);
                }
            }
        }
    }
}


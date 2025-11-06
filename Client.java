
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Client {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 4000;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            // Simulate local time offset randomly between -1s to +1s
            long offsetMs = (long) (Math.random() * 2000 - 1000);
            long localTime = System.currentTimeMillis() + offsetMs;

            System.out.println("Local Time before sync: " + formatTime(localTime) +
                               " (Offset: " + formatOffset(offsetMs) + ")");

            // Send local time to server
            out.println(localTime);

            // Receive adjustment from server
            String adjustmentStr = in.readLine();
            long adjustmentMs = Long.parseLong(adjustmentStr);
            double adjustmentSec = adjustmentMs / 1000.0;

            long newTime = localTime + adjustmentMs;

            System.out.println("Adjustment received: " + formatOffset(adjustmentMs));
            System.out.println("New synchronized time: " + formatTime(newTime));

        } catch (Exception e) {
            System.out.println("Connection error: " + e.getMessage());
        }
    }

    // Format time as HH:mm:ss
    public static String formatTime(long ms) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        return sdf.format(new Date(ms));
    }

    // Format offset with sign and seconds
    public static String formatOffset(long offsetMs) {
        double sec = offsetMs / 1000.0;
        String sign = sec >= 0 ? "+" : "";
        return sign + String.format("%.1f sec", sec);
    }
}

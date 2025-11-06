
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Server {
    private static final int PORT = 4000;
    private static final int EXPECTED_CLIENTS = 4; // number of clients
    private static final List<ClientHandler> clientHandlers = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        System.out.println("Berkeley Server started on port " + PORT);
        ServerSocket serverSocket = new ServerSocket(PORT);

        // Wait for all clients to connect
        while (clientHandlers.size() < EXPECTED_CLIENTS) {
            Socket socket = serverSocket.accept();
            ClientHandler handler = new ClientHandler(socket);
            clientHandlers.add(handler);
            new Thread(handler).start();
        }

        // Wait until all clients send time
        while (true) {
            if (clientHandlers.stream().allMatch(h -> h.hasSentTime)) {
                synchronizeClocks();
                break;
            }
        }

        serverSocket.close();
    }

    // Synchronize client clocks
    private static void synchronizeClocks() {
        List<Long> times = new ArrayList<>();
        for (ClientHandler ch : clientHandlers) {
            times.add(ch.clientTime);
        }

        // Compute average
        long sum = 0;
        for (long t : times) sum += t;
        long avg = sum / times.size();

        System.out.println("\n--------------------------------------------------");
        System.out.println(" Before Synchronization ");
        System.out.println("--------------------------------------------------");
        for (int i = 0; i < times.size(); i++) {
            System.out.println("Client " + (i + 1) + " Time: " + formatTime(times.get(i)));
        }

        System.out.println("--------------------------------------------------");
        System.out.println("Average (Reference) Time: " + formatTime(avg));
        System.out.println("--------------------------------------------------");

        // Send adjustments
        System.out.println("\n Adjustments sent to clients: ");
        for (ClientHandler ch : clientHandlers) {
            long adjustmentMs = avg - ch.clientTime;
            ch.sendAdjustment(adjustmentMs);
            double adjustmentSec = adjustmentMs / 1000.0;
            String sign = adjustmentSec >= 0 ? "+" : "";
            System.out.printf("Client %d Adjustment: %s%.1f sec%n",
                    clientHandlers.indexOf(ch) + 1, sign, adjustmentSec);
        }

        System.out.println("--------------------------------------------------");
        System.out.println(" After Synchronization ");
        System.out.println("--------------------------------------------------");
        for (int i = 0; i < times.size(); i++) {
            System.out.println("Client " + (i + 1) + " adjusted to " + formatTime(avg));
        }
        System.out.println("--------------------------------------------------");
    }

    // Format time (HH:mm:ss)
    public static String formatTime(long ms) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        return sdf.format(new Date(ms));
    }

    // Inner class for handling client connections
    static class ClientHandler implements Runnable {
        Socket socket;
        BufferedReader in;
        PrintWriter out;
        long clientTime;
        boolean hasSentTime = false;

        ClientHandler(Socket socket) throws IOException {
            this.socket = socket;
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        }

        public void run() {
            try {
                String timeStr = in.readLine();
                clientTime = Long.parseLong(timeStr);
                hasSentTime = true;
                System.out.println("Received from " + socket.getInetAddress() + " -> " + formatTime(clientTime));
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        void sendAdjustment(long adjust) {
            out.println(adjust);
        }
    }
}

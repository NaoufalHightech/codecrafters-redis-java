import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
    public static void main(String[] args) {
        System.out.println("Logs from your program will appear here!");

        ServerSocket serverSocket = null;
        int port = 6379;

        try {
            serverSocket = new ServerSocket(port);
            // Reuse address to avoid "Address already in use"
            serverSocket.setReuseAddress(true);

            System.out.println("Server listening on port " + port);

            while (true) {
                // Accept a new client
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getRemoteSocketAddress());
                new Thread(() -> {
                try (
                        BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))
                ) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        // Remove CRLF / whitespace if needed
                        String command = line.trim();

                        if ("PING".equals(command)) {
                            writer.write("+PONG\r\n");
                            writer.flush();
                        }
                    }
                } catch (IOException e) {
                    System.out.println("IOException on client: " + e.getMessage());
                } finally {
                    try {
                        if (clientSocket != null && !clientSocket.isClosed()) {
                            clientSocket.close();
                        }
                    } catch (IOException e) {
                        System.out.println("IOException closing client: " + e.getMessage());
                    }
                }
                }).start();

            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        } finally {
            try {
                if (serverSocket != null && !serverSocket.isClosed()) {
                    serverSocket.close();
                }
            } catch (IOException e) {
                System.out.println("IOException closing serverSocket: " + e.getMessage());
            }
        }
    }
}
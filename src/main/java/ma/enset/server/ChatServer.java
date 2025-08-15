package ma.enset.server;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class ChatServer {

    private static List<PrintWriter> clients = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(1234);
        System.out.println("Server started on port 1234");

        while (true) {
            Socket client = serverSocket.accept();
            System.out.println("New client connected");

            PrintWriter out = new PrintWriter(client.getOutputStream(), true);
            clients.add(out);

            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));

            Thread t = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg); // print on server console
                        broadcast(msg);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            t.setDaemon(true);
            t.start();
        }
    }

    private static void broadcast(String message) {
        for (PrintWriter writer : clients) {
            writer.println("Server: " + message);
        }
    }
}

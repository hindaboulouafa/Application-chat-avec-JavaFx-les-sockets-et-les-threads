package ma.enset.server;

import java.io.*;
import java.net.Socket;
import java.util.Set;

public class ClientHandler extends Thread {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Set<PrintWriter> clients;
    private java.util.function.Consumer<String> broadcaster;

    public ClientHandler(Socket socket, Set<PrintWriter> clients, java.util.function.Consumer<String> broadcaster) {
        this.socket = socket;
        this.clients = clients;
        this.broadcaster = broadcaster;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            clients.add(out);

            String message;
            while ((message = in.readLine()) != null) {
                System.out.println("Message reçu : " + message);
                broadcaster.accept(message);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                clients.remove(out);
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}

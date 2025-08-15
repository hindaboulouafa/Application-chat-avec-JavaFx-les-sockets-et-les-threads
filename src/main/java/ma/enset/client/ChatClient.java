package ma.enset.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient extends Application {

    private TextArea messagesArea;
    private TextField messageField;
    private Button sendButton;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load FXML
        FXMLLoader loader = new FXMLLoader(getClass().getResource("chat-view.fxml"));
        VBox root = loader.load();

        // Set padding programmatically
        root.setPadding(new Insets(10));

        // Connect FXML controls
        messagesArea = (TextArea) loader.getNamespace().get("messagesArea");
        messageField = (TextField) loader.getNamespace().get("messageField");
        sendButton = (Button) loader.getNamespace().get("sendButton");

        // Connect to server
        socket = new Socket("localhost", 1234);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Start a thread to listen to server messages
        Thread readerThread = new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {
                    String finalMsg = msg;
                    javafx.application.Platform.runLater(() -> messagesArea.appendText(finalMsg + "\n"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        readerThread.setDaemon(true);
        readerThread.start();

        // Send message when button clicked
        sendButton.setOnAction(event -> sendMessage());

        // Send message when Enter pressed
        messageField.setOnAction(event -> sendMessage());

        primaryStage.setScene(new Scene(root, 500, 500));
        primaryStage.setTitle("Chat Client");
        primaryStage.show();
    }

    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty()) {
            out.println(message);          // send to server
            messagesArea.appendText("Me: " + message + "\n"); // display in client
            messageField.clear();
        }
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        if (socket != null && !socket.isClosed()) socket.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

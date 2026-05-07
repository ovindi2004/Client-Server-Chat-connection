package lk.ijse.clientserver.Controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientController {

    @FXML
    private TextArea chatArea;

    @FXML
    private TextField messageField;

    @FXML
    private Button sendButton;

    @FXML
    private Button emoji;

    private Socket remoteSocket;
    private DataOutputStream dataOutputStream;
    private DataInputStream dataInputStream;

    public void initialize() {
        try {
            remoteSocket = new Socket("127.0.0.1", 4000);
            dataOutputStream = new DataOutputStream(remoteSocket.getOutputStream());
            dataInputStream = new DataInputStream(remoteSocket.getInputStream());
            chatArea.appendText("Connected to server...\n");

            Thread receiverThread = new Thread(() -> {
                try {
                    while (!remoteSocket.isClosed()) {
                        String message = dataInputStream.readUTF();

                        Platform.runLater(() -> {
                            // Server  message  directly send

                            chatArea.appendText(message + "\n");
                        });

                        if (message.equalsIgnoreCase("exit")) {
                            remoteSocket.close();
                            break;
                        }
                    }
                } catch (IOException e) {
                    Platform.runLater(() ->
                            chatArea.appendText("Connection closed.\n"));
                }
            });

            receiverThread.setDaemon(true);
            receiverThread.start();

            sendButton.setOnAction(event -> sendMessage());
            emoji.setOnAction(event -> {
            String emoji = "\uD83E\uDD8A";
            
            messageField.setText(emoji);
            sendMessage();
        });
            messageField.setOnAction(event -> sendMessage());

        } catch (IOException e) {
            chatArea.appendText("Cannot connect to server.\n");
        }
    }

    private void sendMessage() {
        String message = messageField.getText().trim();
        if (message.isEmpty()) return;

        try {
            dataOutputStream.writeUTF(message);
            dataOutputStream.flush();

            chatArea.appendText("Me : " + message + "\n");
            messageField.clear();

            if (message.equalsIgnoreCase("exit")) {
                remoteSocket.close();
            }

        } catch (IOException e) {
            chatArea.appendText("Failed to send message.\n");
        }
    }

}
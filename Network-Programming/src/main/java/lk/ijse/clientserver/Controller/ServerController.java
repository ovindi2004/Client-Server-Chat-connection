package lk.ijse.clientserver.Controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ServerController {

    @FXML
    private TextArea chatArea;

    @FXML
    private TextField messageField;

    @FXML
    private Button sendButton;

    private ServerSocket serverSocket;

    //  clients list
    private final List<DataOutputStream> clientOutputStreams = new ArrayList<>();
    private int clientCount = 0;

    public void initialize() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(4000);
                Platform.runLater(() ->
                        chatArea.appendText("Server started on port 4000\n"));

                // Loop  clients accept
                while (!serverSocket.isClosed()) {
                    Socket clientSocket = serverSocket.accept();
                    clientCount++;
                    int thisClientNumber = clientCount;

                    DataInputStream dis = new DataInputStream(clientSocket.getInputStream());
                    DataOutputStream dos = new DataOutputStream(clientSocket.getOutputStream());

                    synchronized (clientOutputStreams) {
                        clientOutputStreams.add(dos);
                    }

                    Platform.runLater(() ->
                            chatArea.appendText("Client " + thisClientNumber + " connected! Total: " + clientOutputStreams.size() + "\n"));

                    //  client  thread
                    new Thread(() ->
                            handleClient(clientSocket, dis, dos, thisClientNumber)).start();
                }

            } catch (IOException e) {
                Platform.runLater(() ->
                        chatArea.appendText("Server closed\n"));
            }
        }).start();

        sendButton.setOnAction(event -> sendMessage());
        messageField.setOnAction(event -> sendMessage());
    }

    private void handleClient(Socket socket, DataInputStream dis, DataOutputStream dos, int clientNumber) {
        try {
            while (!socket.isClosed()) {
                String message = dis.readUTF();

                if (message.equalsIgnoreCase("exit")) {
                    Platform.runLater(() ->
                            chatArea.appendText("Client " + clientNumber + " disconnected\n"));
                    removeClient(dos);
                    socket.close();
                    break;
                }

                String formatted = "Client " + clientNumber + " : " + message;

                Platform.runLater(() ->
                        chatArea.appendText(formatted + "\n"));

                // clients  broadcast
                broadcast(formatted, dos);
            }
        } catch (IOException e) {
            removeClient(dos);
            Platform.runLater(() ->
                    chatArea.appendText("Client " + clientNumber + " lost connection\n"));
        }
    }

    // ✅ Sender හැර සියල්ලන්ටම යවනවා
    private void broadcast(String message, DataOutputStream sender) {
        synchronized (clientOutputStreams) {
            for (DataOutputStream dos : clientOutputStreams) {
                if (dos != sender) {
                    try {
                        dos.writeUTF(message);
                        dos.flush();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    // ✅ Server එකෙන් සියලුම clients වලට message යවනවා
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (message.isEmpty()) return;

        chatArea.appendText("Me (Server) : " + message + "\n");
        messageField.clear();

        synchronized (clientOutputStreams) {
            for (DataOutputStream dos : clientOutputStreams) {
                try {
                    dos.writeUTF("Server : " + message);
                    dos.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void removeClient(DataOutputStream dos) {
        synchronized (clientOutputStreams) {
            clientOutputStreams.remove(dos);
        }
    }
}
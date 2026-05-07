package lk.ijse.clientserver;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientInitializer extends Application {

    @Override
    public void start(Stage stage) throws Exception {


        for (int i = 1; i <= 4; i++) {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/lk/ijse/clientserver/client.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            Stage clientStage = new Stage();
            clientStage.setTitle("Client " + i);
            clientStage.setScene(scene);


            clientStage.setX(100 + (i - 1) * 420);
            clientStage.setY(100);

            clientStage.show();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
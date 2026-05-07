module lk.ijse.clientserver {
    requires javafx.controls;
    requires javafx.fxml;


    opens lk.ijse.clientserver to javafx.fxml;
    exports lk.ijse.clientserver;
    exports lk.ijse.clientserver.Controller;
    opens lk.ijse.clientserver.Controller to javafx.fxml;
}
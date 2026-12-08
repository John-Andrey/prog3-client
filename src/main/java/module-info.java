module com.progetto.client {
    requires javafx.controls;
    requires javafx.fxml;

    opens client to javafx.fxml;
    opens classes to javafx.fxml;

    exports client;
    exports classes;
}
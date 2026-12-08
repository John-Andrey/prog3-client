package client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class MatteoMail extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        var fxmlLoader = new FXMLLoader(getClass().getResource("/mail-box.fxml"));
        Pane root = fxmlLoader.load();
        MailBoxController controller = fxmlLoader.getController();
        controller.set(new MailBoxModel("matteo@gmail.com"));
        stage.setScene(new Scene(root, 824, 600));
        stage.setTitle("MailBox — Matteo");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
package client;

import classes.Email;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

import java.io.IOException;

public class MailBoxController {
    private MailBoxModel model;

    @FXML private Pane mainPanel;
    @FXML private TextField statusServer;
    @FXML private TextField mailBoxEmail;
    @FXML private ListView<Email> emailList;

    public void set(MailBoxModel model) throws IOException {
        this.model = model;
        model.refresh();
        emailList.setItems(model.getReceived());
        mailBoxEmail.textProperty().bindBidirectional(model.emailProperty());
        statusServer.textProperty().bindBidirectional(model.statusProperty());
    }

    @FXML
    public void newEmail() throws IOException {
        var loader = new FXMLLoader(getClass().getResource("/send_email.fxml"));
        Pane panel = loader.load();
        NewEmailController controller = loader.getController();
        controller.set(model);
        mainPanel.getChildren().setAll(panel);
    }

    @FXML
    public void readEmail() throws IOException {
        var selected = emailList.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        var loader = new FXMLLoader(getClass().getResource("/ReadMail.fxml"));
        Pane panel = loader.load();
        ReadEmailController controller = loader.getController();
        controller.set(model, selected.getID(), mainPanel);
        mainPanel.getChildren().setAll(panel);
    }

    @FXML
    public void refresh() {
        model.refresh();
    }
}
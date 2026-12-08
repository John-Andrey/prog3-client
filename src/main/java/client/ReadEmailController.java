package client;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

import java.io.IOException;

public class ReadEmailController {
    private MailBoxModel model;
    private long id;
    private Pane pane;

    @FXML public TextArea readTextArea;
    @FXML public TextField readTitle;
    @FXML public TextField readReceivers;
    @FXML public TextField readSender;

    public void set(MailBoxModel model, long id, Pane pane) {
        if (this.model != null) throw new IllegalStateException("Model can only be initialized once");
        this.model = model;
        this.id = id;
        this.pane = pane;
        model.mailTextProperty().unbind();
        model.mailTitleProperty().unbind();
        model.sendersProperty().unbind();
        model.receiversTextProperty().unbind();
        model.mailTextProperty().bindBidirectional(readTextArea.textProperty());
        model.mailTitleProperty().bindBidirectional(readTitle.textProperty());
        model.sendersProperty().bindBidirectional(readSender.textProperty());
        model.receiversTextProperty().bindBidirectional(readReceivers.textProperty());
        model.loadEmail(id);
    }

    @FXML public void readRemove() {
        model.remove(id);
        pane.getChildren().clear();
    }

    @FXML public void readReply() throws IOException {
        loadSendPanel();
        model.loadMailToReply(id);
    }

    @FXML public void readReplyAll() throws IOException {
        loadSendPanel();
        model.loadMailToReplyAll(id);
    }

    @FXML public void readForward() throws IOException {
        loadSendPanel();
        model.loadMailToForward(id);
    }

    private void loadSendPanel() throws IOException {
        var loader = new FXMLLoader(getClass().getResource("/send_email.fxml"));
        Pane panel = loader.load();
        NewEmailController controller = loader.getController();
        controller.set(model);
        pane.getChildren().setAll(panel);
    }
}
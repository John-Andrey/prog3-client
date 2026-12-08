package client;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class NewEmailController {
    private MailBoxModel model;

    @FXML public TextArea sendEmailText;
    @FXML public TextField sendTitle;
    @FXML public TextField sendReceivers;

    public void set(MailBoxModel model) {
        if (this.model != null) throw new IllegalStateException("Model can only be initialized once");
        this.model = model;
        model.mailTextProperty().unbind();
        model.mailTitleProperty().unbind();
        model.receiversTextProperty().unbind();
        model.mailTextProperty().bindBidirectional(sendEmailText.textProperty());
        model.mailTitleProperty().bindBidirectional(sendTitle.textProperty());
        model.receiversTextProperty().bindBidirectional(sendReceivers.textProperty());
    }

    @FXML
    public void sendEmail() {
        model.sendEmail();
    }
}
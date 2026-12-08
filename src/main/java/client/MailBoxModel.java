package client;

import classes.Email;
import classes.RefreshRequest;
import classes.Request;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.Pattern;

public class MailBoxModel {
    private final SimpleStringProperty mailText    = new SimpleStringProperty();
    private final SimpleStringProperty senders     = new SimpleStringProperty();
    private final SimpleStringProperty receivers   = new SimpleStringProperty();
    private final SimpleStringProperty mailTitle   = new SimpleStringProperty();
    private final SimpleStringProperty status      = new SimpleStringProperty();
    private final SimpleStringProperty email       = new SimpleStringProperty();
    private final String userEmail;
    private long lastID = -1;
    private final ObservableList<Email> received = FXCollections.observableArrayList();

    public MailBoxModel(String userEmail) {
        this.userEmail = userEmail;
        this.email.set(userEmail);
        this.status.set("offline");
        // Prima connessione dopo 20s, poi ogni 30s
        new Timer(true).schedule(new TimerTask() {
            @Override public void run() { refresh(); }
        }, 20_000, 30_000);
    }

    public void refresh() {
        Thread t = new Thread(() -> {
            try (var socket = new Socket("127.0.0.1", 12394);
                 var out = new ObjectOutputStream(socket.getOutputStream());
                 var in  = new ObjectInputStream(socket.getInputStream())) {

                out.writeObject(new Request("refresh", new Email(userEmail, lastID)));
                var response = (RefreshRequest) in.readObject();

                Platform.runLater(() -> {
                    if (response.getLastID() > lastID) {
                        lastID = response.getLastID();
                        received.addAll(0, response.getEmailList());
                        var count = response.getLastRead();
                        if (count == 1)
                            new Alert(Alert.AlertType.INFORMATION, "Hai 1 nuova email").showAndWait();
                        else if (count > 1)
                            new Alert(Alert.AlertType.INFORMATION, "Hai " + count + " nuove email").showAndWait();
                    }
                });

            } catch (IOException | ClassNotFoundException e) {
                Platform.runLater(() -> status.set("offline"));
            }
        });
        t.setDaemon(true);
        t.start();
    }

    public void sendEmail() {
        var emailRegex = "^\\w+([\\.-]?\\w+)*@\\w+([\\.-]?\\w+)*(\\.\\w{2,3})+";
        var recipientList = receivers.get().split(";");
        var recipientArray = new ArrayList<>(Arrays.asList(recipientList));

        for (var r : recipientList) {
            if (!Pattern.matches(emailRegex, r)) {
                new Alert(Alert.AlertType.WARNING, "Email non valida: " + r).showAndWait();
                return;
            }
        }
        if (receivers.get().equals(";") || receivers.get().isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Destinatario mancante").showAndWait();
            return;
        }
        if (mailText.get() == null || mailText.get().isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Testo dell'email mancante!").showAndWait();
            return;
        }
        if (mailTitle.get() == null || mailTitle.get().isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Titolo dell'email mancante!").showAndWait();
            return;
        }

        // Sostituisce le virgole con § per non rompere il formato CSV
        var emailToSend = new Email(recipientArray, userEmail, lastID, "0",
                mailText.get().replace(",", " §"),
                mailTitle.get().replace(",", " §"));

        Thread t = new Thread(() -> {
            try (var socket = new Socket("127.0.0.1", 12394);
                 var out = new ObjectOutputStream(socket.getOutputStream());
                 var in  = new ObjectInputStream(socket.getInputStream())) {

                out.writeObject(new Request("send", emailToSend));
                var response = (Request) in.readObject();

                Platform.runLater(() -> {
                    if (response.getMethod().equals("fail"))
                        new Alert(Alert.AlertType.WARNING, "Uno o più destinatari non esistono").showAndWait();
                    else
                        new Alert(Alert.AlertType.INFORMATION, "Email spedita con successo!").showAndWait();
                });

            } catch (IOException | ClassNotFoundException e) {
                Platform.runLater(() -> {
                    status.set("offline");
                    new Alert(Alert.AlertType.ERROR, "Server non disponibile, riprovare più tardi").showAndWait();
                });
            }
        });
        t.setDaemon(true);
        t.start();
    }

    public void remove(long selectedID) {
        received.stream()
                .filter(e -> e.getID() == selectedID)
                .findFirst()
                .ifPresent(target -> {
                    Thread t = new Thread(() -> {
                        try (var socket = new Socket("127.0.0.1", 12394);
                             var out = new ObjectOutputStream(socket.getOutputStream());
                             var in  = new ObjectInputStream(socket.getInputStream())) {

                            out.writeObject(new Request("delete", userEmail, target));
                            var response = (Request) in.readObject();

                            if (response.getMethod().equals("success"))
                                Platform.runLater(() -> received.remove(target));

                        } catch (IOException | ClassNotFoundException e) {
                            Platform.runLater(() -> {
                                status.set("offline");
                                new Alert(Alert.AlertType.ERROR, "Server non disponibile, riprovare più tardi").showAndWait();
                            });
                        }
                    });
                    t.setDaemon(true);
                    t.start();
                });
    }

    public void loadEmail(long id) {
        received.stream().filter(e -> e.getID() == id).findFirst().ifPresent(e -> {
            mailTitle.set(e.getTitle());
            senders.set(e.getSender());
            mailText.set(e.getContent().replace("<<", System.lineSeparator()) + "\n\nSpedita alle: " + e.getTime());
            var r = e.getReceiver().toString().replace("[", "").replace("]", "")
                     .replace(" ", "").replace(",", ";");
            receivers.set(r);
        });
    }

    public void loadMailToReply(long id) {
        received.stream().filter(e -> e.getID() == id).findFirst().ifPresent(e -> {
            mailTitle.set("Re: " + e.getTitle());
            receivers.set(e.getSender());
        });
    }

    public void loadMailToReplyAll(long id) {
        received.stream().filter(e -> e.getID() == id).findFirst().ifPresent(e -> {
            mailTitle.set("Re: " + e.getTitle());
            receivers.set(e.getAllSenders(userEmail));
        });
    }

    public void loadMailToForward(long id) {
        received.stream().filter(e -> e.getID() == id).findFirst().ifPresent(e -> {
            mailTitle.set("Forward: " + e.getTitle());
            mailText.set("Mittente: \"" + e.getSender() + "\"\n"
                    + "Contenuto email: \"" + e.getContent().replace("<<", System.lineSeparator())
                    + "\"\n=======================\n");
        });
    }

    // Proprietà esposte per il binding nei controller
    public SimpleStringProperty mailTitleProperty()     { return mailTitle; }
    public SimpleStringProperty mailTextProperty()      { return mailText; }
    public SimpleStringProperty receiversTextProperty() { return receivers; }
    public SimpleStringProperty sendersProperty()       { return senders; }
    public SimpleStringProperty statusProperty()        { return status; }
    public SimpleStringProperty emailProperty()         { return email; }
    public ObservableList<Email> getReceived()          { return received; }
}
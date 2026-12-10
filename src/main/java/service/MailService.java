package service;

import classes.Email;
import classes.RefreshRequest;
import classes.Request;

import java.io.*;
import java.net.Socket;

public class MailService {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 12394;

    public RefreshRequest refresh(String userEmail, long lastID) throws IOException, ClassNotFoundException {
        try (Socket socket = new Socket(HOST, PORT);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in   = new ObjectInputStream(socket.getInputStream())) {
            out.writeObject(new Request("refresh", new Email(userEmail, lastID)));
            return (RefreshRequest) in.readObject();
        }
    }

    public Request send(Email email) throws IOException, ClassNotFoundException {
        try (Socket socket = new Socket(HOST, PORT);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in   = new ObjectInputStream(socket.getInputStream())) {
            out.writeObject(new Request("send", email));
            return (Request) in.readObject();
        }
    }

    public Request delete(String userEmail, Email target) throws IOException, ClassNotFoundException {
        try (Socket socket = new Socket(HOST, PORT);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in   = new ObjectInputStream(socket.getInputStream())) {
            out.writeObject(new Request("delete", userEmail, target));
            return (Request) in.readObject();
        }
    }
}
package classes;

import java.io.Serializable;
import java.util.ArrayList;

public class Email implements Serializable {
    private final ArrayList<String> Receiver;
    private final String Sender;
    private long ID;
    private String time;
    private final String content;
    private final String title;

    public Email(ArrayList<String> receiver, String sender, long id, String time, String content, String title) {
        Receiver = receiver;
        Sender = sender;
        ID = id;
        this.time = time;
        this.content = content;
        this.title = title;
    }

    public Email(String email, long ID) {
        Receiver = null;
        Sender = email;
        this.ID = ID;
        this.time = null;
        this.content = null;
        this.title = null;
    }

    public ArrayList<String> getReceiver() {
        return Receiver;
    }

    public String getSender() {
        return Sender;
    }

    public String getAllSenders(String Email) {
        String all = "";
        for (String a : Receiver) {
            if (!a.equals(Email)) {
                all = all + a + ";";
            }
        }
        all = all + Sender;
        return all;
    }

    public long getID() {
        return ID;
    }

    public String getTime() { return time; }

    public String getContent() {
        return content;
    }

    public String getTitle() {
        return title;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setID(long id) {
        this.ID = id;
    }

    @Override
    public String toString() {
        return title;
    }

    @Override
    public boolean equals(Object obj) {
        Email s = (Email) obj;
        if (obj != null && this.getClass() == obj.getClass()) {
            return this.getID() == s.getID();
        }
        return false;
    }

    public String toCsv() {
        StringBuilder builder = new StringBuilder();
        String receiverString = String.join(";", getReceiver());
        String content = getContent().replaceAll("\\r\\n|\\r|\\n", "<<");
        builder.append(receiverString);
        builder.append(",");
        builder.append(getSender());
        builder.append(",");
        builder.append(getID());
        builder.append(",");
        builder.append(getTime());
        builder.append(",");
        builder.append(content);
        builder.append(",");
        builder.append(getTitle());
        builder.append("\n");
        return builder.toString();
    }
}
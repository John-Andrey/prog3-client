package classes;

import java.io.Serializable;
import java.util.ArrayList;

public class RefreshRequest implements Serializable {
    private final long lastID;
    private final ArrayList<Email> emailList;
    private final long lastReadId;

    public RefreshRequest(long lastID, ArrayList<Email> emailList, long lastReadId) {
        this.lastID = lastID;
        this.emailList = emailList;
        this.lastReadId = lastReadId;
    }

    public long getLastID() {
        return lastID;
    }

    public ArrayList<Email> getEmailList() {
        return emailList;
    }

    public long getLastRead() {
        return lastReadId;
    }
}
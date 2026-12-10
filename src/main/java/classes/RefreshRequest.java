package classes;

import java.io.Serializable;
import java.util.ArrayList;

public class RefreshRequest implements Serializable {
    private final long maxNewEmailID;
    private final ArrayList<Email> emailList;
    private final long lastReadId;

    public RefreshRequest(long maxNewEmailID, ArrayList<Email> emailList, long lastReadId) {
        this.maxNewEmailID = maxNewEmailID;
        this.emailList = emailList;
        this.lastReadId = lastReadId;
    }

    public long getMaxNewEmailID() {
        return maxNewEmailID;
    }

    public ArrayList<Email> getEmailList() {
        return emailList;
    }

    public long getLastRead() {
        return lastReadId;
    }
}
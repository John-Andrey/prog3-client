package classes;

import java.io.Serializable;

public class Request implements Serializable {
    private final String method;
    private final Email email;
    private final String requester;

    public Request(String method, Email email) {
        this.method = method;
        this.email = email;
        this.requester = null;
    }

    public Request(String method, String requester, Email e) {
        this.method = method;
        this.email = e;
        this.requester = requester;
    }

    public String getMethod() {
        return method;
    }

    public Email getEmail() {
        return email;
    }

    public String getRequester() {
        return requester;
    }
}
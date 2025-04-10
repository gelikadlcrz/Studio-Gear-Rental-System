package model;

import java.io.Serializable;

public class LogEntry implements Serializable {
    private String timestamp;
    private String user;
    private String transaction;
    private String data;

    public LogEntry(String timestamp, String user, String transaction, String data) {
        this.timestamp = timestamp;
        this.user = user;
        this.transaction = transaction;
        this.data = data;
    }
}


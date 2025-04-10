package model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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
    public static void logAct(String user, String transaction, String data) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logEntryText = String.format("[%s] User: %s | Transaction: %s | Data: %s%n", timestamp, user, transaction, data);
        System.out.println(logEntryText);

        LogEntry logEntry = new LogEntry(timestamp, user, transaction, data);
        writeLogToFile(logEntry);
    }
    private static void writeLogToFile(LogEntry newLog) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        List<LogEntry> logs = new ArrayList<>();

        String path = "server/src/main/resources/logs.json";

        try (FileReader reader = new FileReader(path)) {
            Type logListType = new TypeToken<List<LogEntry>>(){}.getType();
            logs = gson.fromJson(reader, logListType);
            if (logs == null) {
                logs = new ArrayList<>();
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        logs.add(newLog);

        try (FileWriter writer = new FileWriter(path)) {
            gson.toJson(logs, writer);
        } catch (IOException e) {
            System.err.println("Failed to write log to file: " + e.getMessage());
        }
    }
}


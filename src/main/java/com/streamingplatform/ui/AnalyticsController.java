package com.streamingplatform.ui;

import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

import com.streamingplatform.persistence.DatabaseManager;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class AnalyticsController implements Initializable {

    @FXML private TableView<LogEntry> logsTable;
    @FXML private TableColumn<LogEntry, String> colTime;
    @FXML private TableColumn<LogEntry, String> colTopic;
    @FXML private TableColumn<LogEntry, String> colProducer;
    @FXML private TableColumn<LogEntry, String> colContent;

    private final ObservableList<LogEntry> data = FXCollections.observableArrayList();
    private final Timer timer = new Timer(true);

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("AnalyticsController initialized!");
        
        colTime.setCellValueFactory(cell -> cell.getValue().timeProperty());
        colTopic.setCellValueFactory(cell -> cell.getValue().topicProperty());
        colProducer.setCellValueFactory(cell -> cell.getValue().producerProperty());
        colContent.setCellValueFactory(cell -> cell.getValue().contentProperty());

        logsTable.setItems(data);

        // Initial load
        refreshLogs();

        // Auto-refresh every 2 seconds
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() { refreshLogs(); }
        }, 2000, 2000);
    }

    private void refreshLogs() {
        System.out.println("Refreshing logs...");
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement()) {
            
            ResultSet rs = st.executeQuery("SELECT timestamp, topic, producer_id, content FROM messages ORDER BY timestamp DESC LIMIT 50");
            
            ObservableList<LogEntry> snapshot = FXCollections.observableArrayList();
            while (rs.next()) {
                snapshot.add(new LogEntry(
                    rs.getTimestamp("timestamp").toString(),
                    rs.getString("topic"),
                    rs.getString("producer_id"),
                    rs.getString("content")
                ));
            }
            
            Platform.runLater(() -> {
                data.setAll(snapshot);
                System.out.println("Logs updated: " + snapshot.size() + " entries.");
            });
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

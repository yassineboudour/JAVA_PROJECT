package com.streamingplatform.ui;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

import com.streamingplatform.analysis.DataExporter;
import com.streamingplatform.persistence.DatabaseManager;
import com.streamingplatform.service.ServerControlService;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import java.io.File;

public class MainController implements Initializable {
    
    // Charts & KPI
    @FXML private LineChart<String, Number> chartMps;
    @FXML private LineChart<String, Number> chartTopics;
    @FXML private Label lblTotalMessages;
    @FXML private Label lblActiveTopics;
    @FXML private Label lblMsgPerSec;
    
    // Toolbar & Navigation
    @FXML private Label lblStatus;
    @FXML private Button btnStartServer;
    @FXML private Button btnStopServer;
    @FXML private Button navDashboard;
    @FXML private Button navAnalytics;
    @FXML private Button navSettings;
    
    // Views
    @FXML private StackPane contentArea;
    @FXML private VBox dashboardView;
    @FXML private HBox notificationPanel;
    @FXML private Label lblNotification;
    private Parent analyticsView;
    private Parent settingsView;

    private final XYChart.Series<String, Number> mpsSeries = new XYChart.Series<>();
    private final Timer timer = new Timer(true);
    private int tick = 0;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize Charts
        chartMps.setAnimated(false);
        chartTopics.setAnimated(true);
        chartMps.getData().add(mpsSeries);
        
        // Load other views lazily
        loadViews();

        // Start background tasks
        scheduleUpdates();
        updateStatus();
    }

    private void loadViews() {
        try {
            System.out.println("Loading AnalyticsView...");
            URL analyticsUrl = getClass().getResource("/ui/AnalyticsView.fxml");
            if (analyticsUrl == null) System.err.println("ERROR: AnalyticsView.fxml not found!");
            else analyticsView = FXMLLoader.load(analyticsUrl);

            System.out.println("Loading SettingsView...");
            URL settingsUrl = getClass().getResource("/ui/SettingsView.fxml");
            if (settingsUrl == null) System.err.println("ERROR: SettingsView.fxml not found!");
            else settingsView = FXMLLoader.load(settingsUrl);
            
        } catch (IOException e) {
            System.err.println("FAILED TO LOAD VIEWS:");
            e.printStackTrace();
        }
    }

    // --- Navigation Actions ---

    @FXML
    private void showDashboard(ActionEvent event) {
        System.out.println("Navigating to Dashboard");
        setActiveView(dashboardView, navDashboard);
    }

    @FXML
    private void showAnalytics(ActionEvent event) {
        System.out.println("Navigating to Analytics. View loaded? " + (analyticsView != null));
        if (analyticsView != null) {
            setActiveView(analyticsView, navAnalytics);
        }
    }

    @FXML
    private void showSettings(ActionEvent event) {
        System.out.println("Navigating to Settings. View loaded? " + (settingsView != null));
        if (settingsView != null) {
            setActiveView(settingsView, navSettings);
        }
    }

    private void setActiveView(Parent view, Button activeNav) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(view);
        
        // Update nav styles
        navDashboard.getStyleClass().remove("nav-active");
        navAnalytics.getStyleClass().remove("nav-active");
        navSettings.getStyleClass().remove("nav-active");
        
        activeNav.getStyleClass().add("nav-active");
    }

    // --- Server Actions ---

    @FXML
    private void startServer() {
        ServerControlService.start();
        updateStatus();
    }

    @FXML
    private void stopServer() {
        ServerControlService.stop();
        updateStatus();
    }

    @FXML
    private void clearDatabase() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM messages");
            st.executeUpdate("DELETE FROM message_stats");
            updateChartsOnce();
        } catch (Exception ignored) {}
    }

    @FXML
    private void exportLogs() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Logs");
        fileChooser.setInitialFileName("logs_" + System.currentTimeMillis() + ".csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        
        File file = fileChooser.showSaveDialog(lblStatus.getScene().getWindow());
        
        if (file != null) {
            try {
                DataExporter.exportCSV(file.getAbsolutePath());
                showNotification("Export Successful: " + file.getName(), false);
            } catch (Exception e) {
                e.printStackTrace();
                showNotification("Export Failed: " + e.getMessage(), true);
            }
        }
    }

    private void showNotification(String message, boolean isError) {
        lblNotification.setText(message);
        
        notificationPanel.getStyleClass().removeAll("notification-success", "notification-error");
        notificationPanel.getStyleClass().add(isError ? "notification-error" : "notification-success");
        
        notificationPanel.setVisible(true);
        notificationPanel.setOpacity(1);

        // Auto-hide after 3 seconds
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(e -> {
            FadeTransition fade = new FadeTransition(Duration.seconds(0.5), notificationPanel);
            fade.setFromValue(1);
            fade.setToValue(0);
            fade.setOnFinished(event -> notificationPanel.setVisible(false));
            fade.play();
        });
        pause.play();
    }

    private void updateStatus() {
        boolean running = ServerControlService.isRunning();
        if (running) {
            lblStatus.setText("Server: RUNNING");
            lblStatus.getStyleClass().removeAll("status-stopped");
            lblStatus.getStyleClass().add("status-running");
        } else {
            lblStatus.setText("Server: STOPPED");
            lblStatus.getStyleClass().removeAll("status-running");
            lblStatus.getStyleClass().add("status-stopped");
        }
    }

    // --- Real-time Updates ---

    private void scheduleUpdates() {
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() { updateChartsOnce(); }
        }, 0, 1000);
    }

    private void updateChartsOnce() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement()) {
            
            // Metrics Queries
            ResultSet rsMps = st.executeQuery("SELECT COUNT(*) AS c FROM messages WHERE timestamp > DATEADD('SECOND', -1, CURRENT_TIMESTAMP)");
            rsMps.next();
            int mps = rsMps.getInt("c");
            rsMps.close();

            ResultSet rsTopics = st.executeQuery("SELECT topic, COUNT(*) AS cnt FROM messages GROUP BY topic ORDER BY cnt DESC LIMIT 5");
            XYChart.Series<String, Number> traffic = new XYChart.Series<>();
            while (rsTopics.next()) {
                traffic.getData().add(new XYChart.Data<>(rsTopics.getString("topic"), rsTopics.getInt("cnt")));
            }
            rsTopics.close();

            ResultSet rsTotal = st.executeQuery("SELECT COUNT(*) AS t FROM messages");
            rsTotal.next();
            int total = rsTotal.getInt("t");
            rsTotal.close();

            ResultSet rsTopicCount = st.executeQuery("SELECT COUNT(DISTINCT topic) AS k FROM messages");
            rsTopicCount.next();
            int topicCount = rsTopicCount.getInt("k");
            rsTopicCount.close();

            // UI Update
            Platform.runLater(() -> {
                tick++;
                mpsSeries.getData().add(new XYChart.Data<>(String.valueOf(tick), mps));
                chartTopics.getData().setAll(traffic);
                
                if (mpsSeries.getData().size() > 60) mpsSeries.getData().remove(0);
                
                lblTotalMessages.setText(String.valueOf(total));
                lblActiveTopics.setText(String.valueOf(topicCount));
                lblMsgPerSec.setText(String.valueOf(mps));
                
                addTooltips();
            });
        } catch (Exception ignored) {}
    }

    private void addTooltips() {
        if (!mpsSeries.getData().isEmpty()) {
            XYChart.Data<String, Number> last = mpsSeries.getData().get(mpsSeries.getData().size() - 1);
            if (last.getNode() != null) Tooltip.install(last.getNode(), new Tooltip("mps: " + last.getYValue()));
        }
        for (XYChart.Series<String, Number> s : chartTopics.getData()) {
            for (XYChart.Data<String, Number> d : s.getData()) {
                if (d.getNode() != null) Tooltip.install(d.getNode(), new Tooltip(d.getXValue() + ": " + d.getYValue()));
            }
        }
    }
}

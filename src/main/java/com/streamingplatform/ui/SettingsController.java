package com.streamingplatform.ui;

import com.streamingplatform.service.ArchiveService;
import com.streamingplatform.service.ConfigManager;
import com.streamingplatform.service.ServerControlService;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

public class SettingsController {

    @FXML private TextField txtPort;
    @FXML private TextField txtRetention;
    
    @FXML private HBox notificationPanel;
    @FXML private Label lblNotification;

    @FXML
    public void initialize() {
        System.out.println("SettingsController initialized!");
        ConfigManager config = ConfigManager.getInstance();
        if (txtPort != null) txtPort.setText(String.valueOf(config.getServerPort()));
        if (txtRetention != null) txtRetention.setText(String.valueOf(config.getRetentionMinutes()));
    }

    @FXML
    private void saveConfiguration() {
        try {
            int port = Integer.parseInt(txtPort.getText());
            int retention = Integer.parseInt(txtRetention.getText());
            
            ConfigManager config = ConfigManager.getInstance();
            boolean portChanged = config.getServerPort() != port;
            boolean retentionChanged = config.getRetentionMinutes() != retention;

            config.setServerPort(port);
            config.setRetentionMinutes(retention);

            StringBuilder message = new StringBuilder("Settings updated.");

            if (portChanged) {
                message.append(" Port: ").append(port).append(" (restarted).");
                if (ServerControlService.isRunning()) {
                    ServerControlService.stop();
                    ServerControlService.start();
                }
            }

            if (retentionChanged) {
                message.append(" Retention: ").append(retention).append(" min.");
            }
            
            showNotification(message.toString(), false);

        } catch (NumberFormatException e) {
            showNotification("Invalid input: Port and Retention must be numbers.", true);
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
}

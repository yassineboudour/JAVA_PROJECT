package com.streamingplatform.service;

public class ConfigManager {
    private static ConfigManager instance;
    private int serverPort = 8080;
    private int retentionMinutes = 5;
    private boolean autoStart = true;
    private boolean detailedLogging = false;

    private ConfigManager() {}

    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    public int getServerPort() { return serverPort; }
    public void setServerPort(int serverPort) { this.serverPort = serverPort; }

    public int getRetentionMinutes() { return retentionMinutes; }
    public void setRetentionMinutes(int retentionMinutes) { this.retentionMinutes = retentionMinutes; }

    public boolean isAutoStart() { return autoStart; }
    public void setAutoStart(boolean autoStart) { this.autoStart = autoStart; }

    public boolean isDetailedLogging() { return detailedLogging; }
    public void setDetailedLogging(boolean detailedLogging) { this.detailedLogging = detailedLogging; }
}
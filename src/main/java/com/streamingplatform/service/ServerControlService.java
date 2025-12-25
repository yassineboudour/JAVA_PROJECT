package com.streamingplatform.service;

import com.streamingplatform.net.SocketServer;

public class ServerControlService {
    private static SocketServer server;

    public static synchronized void start() {
        if (server == null) {
            int port = ConfigManager.getInstance().getServerPort();
            server = new SocketServer(port);
        }
        server.start();
    }

    public static synchronized void stop() {
        if (server != null) {
            server.stop();
            server = null; // Reset instance to allow fresh start
        }
    }

    public static synchronized boolean isRunning() {
        return server != null && server.isRunning();
    }
}

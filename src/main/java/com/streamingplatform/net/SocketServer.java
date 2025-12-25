package com.streamingplatform.net;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import com.streamingplatform.service.BrokerService;

public class SocketServer {
    private final int port;
    private final BrokerService brokerService;
    private ServerSocket serverSocket;
    private volatile boolean running;

    public SocketServer(int port) {
        this.port = port;
        this.brokerService = new BrokerService();
    }

    public void start() {
        if (running) return;
        running = true;
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                this.serverSocket = serverSocket;
                System.out.println("[Server] Broker listening on port " + port);
                while (running) {
                    Socket client = serverSocket.accept();
                    new Thread(new ClientWorker(client, brokerService)).start();
                }
            } catch (IOException e) {
                System.out.println("[Server] Stopped: " + e.getMessage());
            }
            finally {
                running = false;
            }
        }).start();
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) { }
    }

    public boolean isRunning() {
        return running;
    }
}

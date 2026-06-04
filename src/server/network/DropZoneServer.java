package server.network;

import common.util.Protocol;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Main server class. Singleton. Accepts client connections and spawns one
 * thread per client.
 */
public class DropZoneServer {

    private static DropZoneServer instance;

    private ServerSocket serverSocket;
    private boolean running;
    private final List<ClientHandler> activeClients;
    private final AtomicInteger clientCounter;

    private DropZoneServer() {
        this.activeClients = Collections.synchronizedList(new ArrayList<>());
        this.clientCounter = new AtomicInteger(0);
        this.running = false;
    }

    public static DropZoneServer getInstance() {
        if (instance == null) {
            synchronized (DropZoneServer.class) {
                if (instance == null) {
                    instance = new DropZoneServer();
                }
            }
        }
        return instance;
    }

    /**
     * Starts the server and blocks listening for incoming connections.
     *
     * @param port the TCP port to listen on
     */
    public void start(int port) {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            System.out.println("╔══════════════════════════════════╗");
            System.out.println("║   DropZone Server iniciado       ║");
            System.out.println("║   Puerto: " + port + "                   ║");
            System.out.println("╚══════════════════════════════════╝");

            while (running) {
                Socket clientSocket = serverSocket.accept();
                String clientId = "CLIENT-" + clientCounter.incrementAndGet();

                ClientHandler handler = new ClientHandler(clientSocket, clientId);
                activeClients.add(handler);

                Thread thread = new Thread(handler);
                thread.setName("Thread-" + clientId);
                thread.start();

                System.out.println("[Servidor] Clientes activos: " + activeClients.size());
            }

        } catch (IOException e) {
            if (running) {
                System.out.println("[Servidor] Error: " + e.getMessage());
            }
        }
    }

    /**
     * Stops the server and closes all connections.
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("[Servidor] Error al detener: " + e.getMessage());
        }
        System.out.println("[Servidor] Servidor detenido.");
    }

    /**
     * Broadcasts a notification message to all active clients.
     *
     * @param message the message to send
     */
    public void broadcast(String message) {
        synchronized (activeClients) {
            for (ClientHandler client : activeClients) {
                if (client.isActive()) {
                    client.sendMessage(Protocol.NOTIFICATION + Protocol.SEP + message);
                }
            }
        }
    }

    public List<ClientHandler> getActiveClients() {
        return activeClients;
    }
}

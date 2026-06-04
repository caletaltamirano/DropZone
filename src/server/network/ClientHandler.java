package server.network;

import common.util.FileTransferUtil;
import common.util.Protocol;
import server.service.AuthService;
import server.service.FileService;
import server.service.RoomService;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Handles communication with a single connected client. Each instance runs on
 * its own thread and owns a {@link ClientSession}. Acts as an Observer:
 * receives server events and forwards them.
 */
public class ClientHandler implements Runnable, Observer {

    private final Socket socket;
    private final String clientId;
    private BufferedReader input;
    private PrintWriter output;
    private boolean active;

    private final FileService fileService;
    private final AuthService authService;
    private final RoomService roomService;
    private final ClientSession session;

    public ClientHandler(Socket socket, String clientId) {
        this.socket = socket;
        this.clientId = clientId;
        this.active = true;
        this.fileService = new FileService();
        this.authService = new AuthService();
        this.roomService = new RoomService();
        this.session = new ClientSession();
    }

    @Override
    public void run() {
        try {
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);

            System.out.println("[Servidor] Cliente conectado: " + clientId
                    + " | IP: " + socket.getInetAddress().getHostAddress());

            NotificationCenter.getInstance().addObserver(this);

            sendMessage(Protocol.NOTIFICATION + Protocol.SEP
                    + "Bienvenido a DropZone. Identificador: " + clientId);

            String line;
            while (active && (line = input.readLine()) != null) {
                handleMessage(line);
            }

        } catch (IOException e) {
            System.out.println("[Servidor] Cliente desconectado: " + clientId);
        } finally {
            close();
        }
    }

    private void handleMessage(String message) {
        System.out.println("[" + clientId + "] -> " + message);

        String[] parts = message.split("\\" + Protocol.SEP, -1);
        String command = parts[0].trim().toUpperCase();

        CommandHandler handler = CommandFactory.getInstance().getHandler(command);

        if (handler != null) {
            handler.handle(parts, this);
        } else {
            sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Comando desconocido: " + command);
        }
    }

    /**
     * Observer callback. Forwards a server event to this client. The message
     * already includes its protocol prefix, so it is sent as-is.
     *
     * @param event the full message including its protocol prefix
     */
    @Override
    public void update(String event) {
        sendMessage(event);
    }

    public void sendMessage(String message) {
        if (output != null && !socket.isClosed()) {
            output.println(message);
        }
    }

    /**
     * Creates a LineReader bound to this client's input stream.
     */
    public FileTransferUtil.LineReader createLineReader() {
        return () -> {
            try {
                return input.readLine();
            } catch (IOException e) {
                return null;
            }
        };
    }

    public void deactivate() {
        this.active = false;
    }

    public String getClientId() {
        return clientId;
    }

    public boolean isActive() {
        return active;
    }

    public PrintWriter getOutput() {
        return output;
    }

    public FileService getFileService() {
        return fileService;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public RoomService getRoomService() {
        return roomService;
    }

    public ClientSession getSession() {
        return session;
    }

    private void close() {
        active = false;
        NotificationCenter.getInstance().removeObserver(this);

        // Mark the user as disconnected if they were logged in
        if (session.isAuthenticated()) {
            NotificationCenter.getInstance()
                    .userDisconnected(session.getUser().getName());
        }

        try {
            if (input != null) {
                input.close();
            }
            if (output != null) {
                output.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("[Servidor] Error al cerrar cliente: " + clientId);
        }
    }
}

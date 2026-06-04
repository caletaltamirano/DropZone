package client.network;

import common.util.Protocol;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Manages the client-side socket connection to the server. Uses a BlockingQueue
 * to safely share incoming messages between the background reader thread and
 * the main thread.
 */
public class ClientConnection {

    private Socket socket;
    private InputStream rawInput;
    private OutputStream rawOutput;
    private PrintWriter textWriter;
    private boolean connected;
    private final String host;
    private final int port;

    private final BlockingQueue<String> messageQueue;
    private Thread readerThread;

    public ClientConnection(String host, int port) {
        this.host = host;
        this.port = port;
        this.connected = false;
        this.messageQueue = new LinkedBlockingQueue<>();
    }

    /**
     * Establishes the connection and starts the background reader.
     */
    public boolean connect() {
        try {
            socket = new Socket(host, port);
            rawInput = socket.getInputStream();
            rawOutput = socket.getOutputStream();
            textWriter = new PrintWriter(rawOutput, true);
            connected = true;
            startReaderThread();
            System.out.println("[Cliente] Conectado a " + host + ":" + port);
            return true;
        } catch (IOException e) {
            System.out.println("[Cliente] No se pudo conectar: " + e.getMessage());
            return false;
        }
    }

    /**
     * Background thread: reads lines from socket into the queue.
     */
    private void startReaderThread() {
        readerThread = new Thread(() -> {
            try {
                StringBuilder sb = new StringBuilder();
                int c;
                while (connected && (c = rawInput.read()) != -1) {
                    if (c == '\n') {
                        String line = sb.toString().trim();
                        if (!line.isEmpty()) {
                            messageQueue.put(line);
                        }
                        sb.setLength(0);
                    } else if (c != '\r') {
                        sb.append((char) c);
                    }
                }
            } catch (IOException | InterruptedException e) {
                connected = false;
            }
        });
        readerThread.setDaemon(true);
        readerThread.setName("SocketReader");
        readerThread.start();
    }

    /**
     * Sends a text command to the server.
     */
    public void sendCommand(String command) {
        if (connected && textWriter != null) {
            textWriter.println(command);
        }
    }

    /**
     * Takes the next message from the queue. Blocks up to 10 seconds.
     */
    public String receiveResponse() {
        try {
            return messageQueue.poll(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            return null;
        }
    }

    /**
     * Takes the next message from the queue with a custom timeout.
     *
     * @param seconds how long to wait
     */
    public String receiveResponse(int seconds) {
        try {
            return messageQueue.poll(seconds, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            return null;
        }
    }

    /**
     * Clears all pending messages from the queue.
     */
    public void clearQueue() {
        messageQueue.clear();
    }

    /**
     * Returns the PrintWriter for sending text lines.
     */
    public PrintWriter getTextWriter() {
        return textWriter;
    }

    /**
     * Sends LOGOUT and closes all streams.
     */
    public void disconnect() {
        connected = false;
        sendCommand(Protocol.LOGOUT);
        try {
            if (rawInput != null) {
                rawInput.close();
            }
            if (rawOutput != null) {
                rawOutput.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("[Cliente] Error al desconectar: " + e.getMessage());
        }
        System.out.println("[Cliente] Desconectado.");
    }

    /**
     * Retrieves a notification without waiting, or null if none is pending.
     *
     * @return the next queued message, or null if the queue is empty
     */
    /**
     * Retrieves the next message only if it is a notification. Non-notification
     * messages are left in the queue for other readers.
     *
     * @return a notification message, or null if none is at the head
     */
    /**
     * Retrieves the next message only if it is an asynchronous server message
     * (notification, chat, or user list). Other messages are left in the queue
     * for the command-response readers.
     *
     * @return an async message, or null if none is at the head
     */
    public String pollNotification() {
        String head = messageQueue.peek();
        if (head != null && (head.startsWith(Protocol.NOTIFICATION)
                || head.startsWith(Protocol.CHAT_MSG)
                || head.startsWith(Protocol.USER_LIST))) {
            return messageQueue.poll();
        }
        return null;
    }

    public InputStream getInputStream() {
        return rawInput;
    }

    public OutputStream getOutputStream() {
        return rawOutput;
    }

    public boolean isConnected() {
        return connected;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}

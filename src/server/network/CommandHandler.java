package server.network;

/**
 * Strategy/Command interface for handling a single protocol command.
 * Each concrete command implements its own logic.
 */
public interface CommandHandler {

    /**
     * Executes the command logic.
     *
     * @param parts   the message split by the protocol separator
     * @param context the client handler that received the command,
     *                used to send responses back
     */
    void handle(String[] parts, ClientHandler context);
}
package server.network;

import common.util.Protocol;

/**
 * Handles the LOGOUT command.
 */
public class LogoutCommand implements CommandHandler {

    @Override
    public void handle(String[] parts, ClientHandler context) {
        context.deactivate();
        context.sendMessage(Protocol.OK + Protocol.SEP + "Sesión cerrada");
    }
}

package server.network;

import common.util.Protocol;

/**
 * Handles the CHAT command. Broadcasts a chat message from the sender to all
 * connected clients. Expected format: CHAT|message
 */
public class ChatCommand implements CommandHandler {

    @Override
    public void handle(String[] parts, ClientHandler context) {
        if (!context.getSession().isAuthenticated()) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Debe iniciar sesión para chatear.");
            return;
        }
        if (parts.length < 2) {
            return; // empty message, ignore
        }

        String sender = context.getSession().getUser().getName();
        String text = parts[1];

        NotificationCenter.getInstance().broadcastChat(sender, text);
    }
}

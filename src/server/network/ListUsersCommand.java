package server.network;

import common.util.Protocol;

/**
 * Handles the LIST_USERS command. Sends the current connected-user list to the
 * requesting client.
 */
public class ListUsersCommand implements CommandHandler {

    @Override
    public void handle(String[] parts, ClientHandler context) {
        NotificationCenter.getInstance().broadcastUserList();
    }
}

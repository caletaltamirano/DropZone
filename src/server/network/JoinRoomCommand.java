package server.network;

import common.model.Sala;
import common.util.Protocol;
import common.util.Response;

/**
 * Handles the JOIN_ROOM command. Requires an authenticated session. Expected
 * format: JOIN_ROOM|roomIdOrName
 */
public class JoinRoomCommand implements CommandHandler {

    @Override
    public void handle(String[] parts, ClientHandler context) {
        if (!context.getSession().isAuthenticated()) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Debe iniciar sesión primero.");
            return;
        }
        if (parts.length < 2) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Formato: JOIN_ROOM|salaIdOnombre");
            return;
        }

        String userId = context.getSession().getUserId();
        Response<Sala> result = context.getRoomService().joinRoom(parts[1], userId);

        if (result.isSuccess()) {
            Sala room = result.getData();
            context.getSession().setCurrentRoomId(room.getId());
            context.sendMessage(Protocol.OK + Protocol.SEP
                    + "Unido a sala: " + room.getName()
                    + " | ID: " + room.getId());
        } else {
            context.sendMessage(Protocol.ERROR + Protocol.SEP + result.getMessage());
        }
    }
}

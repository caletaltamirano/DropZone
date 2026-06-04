package server.network;

import common.model.Sala;
import common.util.Protocol;
import common.util.Response;

/**
 * Handles the CREATE_ROOM command. Requires an authenticated session. Expected
 * format: CREATE_ROOM|roomName
 */
public class CreateRoomCommand implements CommandHandler {

    @Override
    public void handle(String[] parts, ClientHandler context) {
        if (!context.getSession().isAuthenticated()) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Debe iniciar sesión primero.");
            return;
        }
        if (parts.length < 2) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Formato: CREATE_ROOM|nombre");
            return;
        }

        Response<Sala> result = context.getRoomService().createRoom(parts[1]);

        if (result.isSuccess()) {
            Sala room = result.getData();

            // Automatically join the room just created
            String userId = context.getSession().getUserId();
            context.getRoomService().joinRoom(room.getId(), userId);
            context.getSession().setCurrentRoomId(room.getId());

            context.sendMessage(Protocol.OK + Protocol.SEP
                    + "Sala creada y unido: " + room.getName()
                    + " | ID: " + room.getId());

            NotificationCenter.getInstance().notifyObservers(
                    "Nueva sala creada: " + room.getName()
                    + " (por " + context.getSession().getUser().getName() + ")");
        } else {
            context.sendMessage(Protocol.ERROR + Protocol.SEP + result.getMessage());
        }
    }
}

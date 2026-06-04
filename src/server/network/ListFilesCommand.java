package server.network;

import common.model.Archivo;
import common.util.Protocol;
import common.util.Response;
import java.util.List;

/**
 * Handles the LIST_FILES command. Lists the files in the client's current room.
 */
public class ListFilesCommand implements CommandHandler {

    @Override
    public void handle(String[] parts, ClientHandler context) {
        if (!context.getSession().isAuthenticated()) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Debe iniciar sesión primero.");
            return;
        }

        String roomId = context.getSession().getCurrentRoomId();
        if (roomId == null) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Debe unirse a una sala primero (opción Unirse a sala).");
            return;
        }

        Response<List<Archivo>> response
                = context.getFileService().listFilesByRoom(roomId);

        sendFileList(context, response.getData());
    }

    /**
     * Builds and sends a single-line file list.
     */
    static void sendFileList(ClientHandler context, List<Archivo> files) {
        if (files.isEmpty()) {
            context.sendMessage(Protocol.RESPONSE + Protocol.SEP
                    + "No hay archivos disponibles.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (Archivo f : files) {
            sb.append(f.getId())
                    .append(" | ").append(f.getName())
                    .append(" | ").append(f.getSize()).append(" bytes")
                    .append(" ;; ");
        }
        context.sendMessage(Protocol.RESPONSE + Protocol.SEP + sb.toString());
    }
}

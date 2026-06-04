package server.network;

import common.model.Archivo;
import common.util.FileTransferUtil;
import common.util.Protocol;
import common.util.Response;

/**
 * Handles the UPLOAD_FILE command. Requires authentication and an active room.
 * Expected format: UPLOAD_FILE|fileName|fileSize|checksum
 */
public class UploadCommand implements CommandHandler {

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
                    + "Debe unirse a una sala primero.");
            return;
        }

        if (parts.length < 4) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Formato: UPLOAD_FILE|nombre|tamano|checksum");
            return;
        }

        String fileName = parts[1];
        long fileSize;

        try {
            fileSize = Long.parseLong(parts[2]);
        } catch (NumberFormatException e) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP + "Tamaño inválido.");
            return;
        }

        String checksum = parts[3];
        String ownerId = context.getSession().getUserId();

        context.sendMessage(Protocol.READY + Protocol.SEP
                + "Listo para recibir: " + fileName);

        FileTransferUtil.LineReader reader = context.createLineReader();

        Response<Archivo> result = context.getFileService()
                .receiveUpload(reader, fileName, fileSize, checksum, ownerId, roomId);

        if (result.isSuccess()) {
            context.sendMessage(Protocol.OK + Protocol.SEP
                    + result.getMessage() + Protocol.SEP
                    + result.getData().getId());

            NotificationCenter.getInstance().notifyObservers(
                    "Nuevo archivo disponible: " + fileName
                    + " (subido por " + context.getSession().getUser().getName() + ")");
        } else {
            context.sendMessage(Protocol.ERROR + Protocol.SEP + result.getMessage());
        }
    }
}

package server.network;

import common.model.Archivo;
import common.util.Protocol;
import common.util.Response;
import java.util.List;

/**
 * Handles the LIST_ALL_FILES command. Lists every file in the system,
 * regardless of room.
 */
public class ListAllFilesCommand implements CommandHandler {

    @Override
    public void handle(String[] parts, ClientHandler context) {
        if (!context.getSession().isAuthenticated()) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Debe iniciar sesión primero.");
            return;
        }

        Response<List<Archivo>> response
                = context.getFileService().listAllFiles();

        ListFilesCommand.sendFileList(context, response.getData());
    }
}

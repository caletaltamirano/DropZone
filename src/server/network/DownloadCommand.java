package server.network;

import common.model.Archivo;
import common.util.Protocol;
import common.util.Response;
import server.repository.RepositoryManager;

/**
 * Handles the DOWNLOAD_FILE command. Expected format: DOWNLOAD_FILE|fileId
 */
public class DownloadCommand implements CommandHandler {

    @Override
    public void handle(String[] parts, ClientHandler context) {
        if (!context.getSession().isAuthenticated()) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Debe iniciar sesión primero.");
            return;
        }
        if (parts.length < 2) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Formato: DOWNLOAD_FILE|fileId");
            return;
        }

        String fileId = parts[1];
        server.repository.RepositoryManager rm
                = server.repository.RepositoryManager.getInstance();

        rm.getFileRepository().findById(fileId).ifPresentOrElse(file -> {
            context.sendMessage(Protocol.READY + Protocol.SEP
                    + file.getName() + Protocol.SEP
                    + file.getSize() + Protocol.SEP
                    + file.getChecksum());

            Response<Archivo> result = context.getFileService()
                    .sendDownload(fileId, context.getOutput());

            System.out.println("[Servidor] " + result.getMessage()
                    + ": " + file.getName());

        }, () -> context.sendMessage(Protocol.ERROR + Protocol.SEP
                + "Archivo no encontrado: " + fileId));
    }
}

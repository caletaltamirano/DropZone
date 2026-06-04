package server.service;

import common.model.Archivo;
import common.util.FileTransferUtil;
import common.util.FileTransferUtil.LineReader;
import common.util.Response;
import server.repository.RepositoryManager;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.UUID;

/**
 * Handles all file-related business logic on the server side. Uses a
 * {@link ChecksumStrategy} for integrity validation.
 */
public class FileService {

    private static final String STORAGE_DIR = "dropzone_storage";

    private final RepositoryManager repositoryManager;
    private ChecksumStrategy checksumStrategy;

    public FileService() {
        this.repositoryManager = RepositoryManager.getInstance();
        this.checksumStrategy = new Md5ChecksumStrategy();
        createStorageDirectory();
    }

    public void setChecksumStrategy(ChecksumStrategy strategy) {
        this.checksumStrategy = strategy;
        System.out.println("[FileService] Algoritmo de checksum: "
                + strategy.getAlgorithmName());
    }

    private void createStorageDirectory() {
        File dir = new File(STORAGE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
            System.out.println("[FileService] Directorio creado: "
                    + dir.getAbsolutePath());
        }
    }

    /**
     * Receives a Base64-encoded file from the client.
     *
     * @param reader reads Base64 lines from the client
     * @param originalName original file name
     * @param fileSize expected file size in bytes
     * @param expectedChecksum checksum provided by the client
     * @param ownerId ID of the uploading user
     * @param roomId ID of the room the file belongs to
     * @return response with the saved Archivo on success
     */
    public Response<Archivo> receiveUpload(LineReader reader, String originalName,
            long fileSize, String expectedChecksum,
            String ownerId, String roomId) {
        String fileId = UUID.randomUUID().toString();
        String destPath = STORAGE_DIR + File.separator + fileId + "_" + originalName;

        try {
            FileTransferUtil.receiveFile(reader, destPath, fileSize,
                    "Recibiendo " + originalName);

            String actualChecksum = checksumStrategy.compute(destPath);

            if (!actualChecksum.equalsIgnoreCase(expectedChecksum)) {
                new File(destPath).delete();
                return Response.error("Checksum inválido. Transferencia rechazada.");
            }

            Archivo file = new Archivo(fileId, originalName, fileSize,
                    ownerId, roomId, destPath);
            file.setChecksum(actualChecksum);
            repositoryManager.getFileRepository().save(file);

            System.out.println("[FileService] Guardado: " + originalName
                    + " | sala: " + roomId
                    + " | " + checksumStrategy.getAlgorithmName() + " OK");

            return Response.ok("Archivo recibido correctamente", file);

        } catch (IOException e) {
            return Response.error("Error durante la transferencia: " + e.getMessage());
        }
    }

    /**
     * Sends a file as Base64-encoded lines to the client.
     */
    public Response<Archivo> sendDownload(String fileId, PrintWriter writer) {
        return repositoryManager.getFileRepository()
                .findById(fileId)
                .<Response<Archivo>>map(file -> {
                    try {
                        FileTransferUtil.sendFile(file.getPath(), writer,
                                "Enviando " + file.getName());
                        return Response.ok("Archivo enviado correctamente", file);
                    } catch (IOException e) {
                        return Response.error("Error al enviar: " + e.getMessage());
                    }
                })
                .orElse(Response.error("Archivo no encontrado: " + fileId));
    }

    /**
     * Returns all files in the system.
     */
    public Response<List<Archivo>> listAllFiles() {
        List<Archivo> files = repositoryManager.getFileRepository().findAll();
        return Response.ok("Archivos: " + files.size(), files);
    }

    /**
     * Returns all files belonging to a specific room.
     */
    public Response<List<Archivo>> listFilesByRoom(String roomId) {
        List<Archivo> files = repositoryManager.getFileRepository().findByRoom(roomId);
        return Response.ok("Archivos en sala: " + files.size(), files);
    }
}

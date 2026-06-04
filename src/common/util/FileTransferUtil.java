package common.util;

import client.ui.ProgressBar;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Base64;
import java.util.Scanner;

/**
 * Utility class for file transfers encoded in Base64. Files are sent as text
 * lines so they travel safely through the same text protocol channel.
 */
public final class FileTransferUtil {

    /**
     * Number of raw bytes per Base64 chunk (~6KB decoded).
     */
    public static final int CHUNK_SIZE = 6144;

    private FileTransferUtil() {
    }

    /**
     * Sends a file as Base64-encoded text lines.
     *
     * @param filePath path to the file to send
     * @param writer PrintWriter connected to the socket output
     * @param label label shown in the progress bar
     * @throws IOException if the file cannot be read
     */
    public static void sendFile(String filePath, PrintWriter writer,
            String label) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("Archivo no encontrado: " + filePath);
        }

        long fileSize = file.length();
        long totalBytesRead = 0;
        ProgressBar bar = new ProgressBar(label);

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[CHUNK_SIZE];
            int bytesRead;

            while ((bytesRead = fis.read(buffer)) != -1) {
                // Encode chunk to Base64 and send as one line
                byte[] chunk = new byte[bytesRead];
                System.arraycopy(buffer, 0, chunk, 0, bytesRead);
                String encoded = Base64.getEncoder().encodeToString(chunk);
                writer.println(encoded);

                totalBytesRead += bytesRead;
                bar.update(totalBytesRead, fileSize);
            }

            // Signal end of file
            writer.println("EOF");
            writer.flush();
        }
    }

    /**
     * Receives a Base64-encoded file from a Scanner reading text lines.
     *
     * @param reader Scanner connected to the socket input (via queue)
     * @param destPath destination path where the file will be saved
     * @param fileSize total expected file size for progress tracking
     * @param label label shown in the progress bar
     * @throws IOException if the file cannot be written
     */
    public static void receiveFile(LineReader reader, String destPath,
            long fileSize, String label) throws IOException {
        File dest = new File(destPath);
        if (dest.getParentFile() != null) {
            dest.getParentFile().mkdirs();
        }

        long totalBytesWritten = 0;
        ProgressBar bar = new ProgressBar(label);

        try (FileOutputStream fos = new FileOutputStream(dest)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.equals("EOF")) {
                    break;
                }

                byte[] decoded = Base64.getDecoder().decode(line);
                fos.write(decoded);
                totalBytesWritten += decoded.length;
                bar.update(totalBytesWritten, fileSize);
            }
        }
    }

    /**
     * Functional interface for reading lines from any source. Allows both
     * ClientConnection queue and direct stream reading.
     */
    @FunctionalInterface
    public interface LineReader {

        String readLine();
    }
}

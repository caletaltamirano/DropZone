package common.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for computing file checksums. Supports MD5 and SHA-256
 * algorithms.
 */
public final class ChecksumUtil {

    public static final String MD5 = "MD5";
    public static final String SHA256 = "SHA-256";

    private ChecksumUtil() {
    }

    /**
     * Computes the checksum of a file using the given algorithm.
     *
     * @param filePath path to the file
     * @param algorithm {@link #MD5} or {@link #SHA256}
     * @return hex string of the checksum
     * @throws IOException if the file cannot be read
     */
    public static String compute(String filePath, String algorithm) throws IOException {
        try (InputStream is = new FileInputStream(filePath)) {
            return compute(is, algorithm);
        }
    }

    /**
     * Computes the checksum of an input stream using the given algorithm.
     *
     * @param is the input stream to read
     * @param algorithm {@link #MD5} or {@link #SHA256}
     * @return hex string of the checksum
     * @throws IOException if the stream cannot be read
     */
    public static String compute(InputStream is, String algorithm) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = is.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }

            return bytesToHex(digest.digest());

        } catch (NoSuchAlgorithmException e) {
            throw new IOException("Algoritmo no soportado: " + algorithm, e);
        }
    }

    /**
     * Verifies that a file matches an expected checksum.
     *
     * @param filePath path to the file
     * @param expectedChecksum the expected hex checksum string
     * @param algorithm {@link #MD5} or {@link #SHA256}
     * @return true if the checksum matches
     * @throws IOException if the file cannot be read
     */
    public static boolean verify(String filePath, String expectedChecksum,
            String algorithm) throws IOException {
        String actual = compute(filePath, algorithm);
        return actual.equalsIgnoreCase(expectedChecksum);
    }

    /**
     * Converts a byte array to a lowercase hex string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

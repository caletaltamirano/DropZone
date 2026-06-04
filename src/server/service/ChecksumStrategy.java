package server.service;

import java.io.IOException;

/**
 * Strategy interface for file checksum validation. Allows switching between
 * MD5, SHA-256 or any future algorithm without modifying the calling code.
 */
public interface ChecksumStrategy {

    /**
     * Computes the checksum of a file.
     *
     * @param filePath path to the file
     * @return hex string of the computed checksum
     * @throws IOException if the file cannot be read
     */
    String compute(String filePath) throws IOException;

    /**
     * Verifies a file against an expected checksum.
     *
     * @param filePath path to the file
     * @param expectedChecksum the expected hex string
     * @return true if the checksum matches
     * @throws IOException if the file cannot be read
     */
    boolean verify(String filePath, String expectedChecksum) throws IOException;

    /**
     * Returns the algorithm name, e.g. "MD5" or "SHA-256".
     */
    String getAlgorithmName();
}

package server.service;

import common.util.ChecksumUtil;
import java.io.IOException;

/**
 * Checksum strategy implementation using the SHA-256 algorithm.
 */
public class Sha256ChecksumStrategy implements ChecksumStrategy {

    @Override
    public String compute(String filePath) throws IOException {
        return ChecksumUtil.compute(filePath, ChecksumUtil.SHA256);
    }

    @Override
    public boolean verify(String filePath, String expectedChecksum) throws IOException {
        return ChecksumUtil.verify(filePath, expectedChecksum, ChecksumUtil.SHA256);
    }

    @Override
    public String getAlgorithmName() {
        return ChecksumUtil.SHA256;
    }
}

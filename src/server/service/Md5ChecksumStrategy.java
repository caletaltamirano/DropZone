package server.service;

import common.util.ChecksumUtil;
import java.io.IOException;

/**
 * Checksum strategy implementation using the MD5 algorithm.
 */
public class Md5ChecksumStrategy implements ChecksumStrategy {

    @Override
    public String compute(String filePath) throws IOException {
        return ChecksumUtil.compute(filePath, ChecksumUtil.MD5);
    }

    @Override
    public boolean verify(String filePath, String expectedChecksum) throws IOException {
        return ChecksumUtil.verify(filePath, expectedChecksum, ChecksumUtil.MD5);
    }

    @Override
    public String getAlgorithmName() {
        return ChecksumUtil.MD5;
    }
}

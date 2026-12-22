package com.uce.brainForge.backEnd.common.application.port.out;

import java.io.InputStream;

public interface FileStoragePort {
    String uploadFile(String bucket, String folder, String filename, InputStream inputStream, long contentLength, String contentType);

    void deleteFile(String bucket, String fileUrl);
}

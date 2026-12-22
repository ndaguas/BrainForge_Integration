package com.uce.brainForge.backEnd.common.infrastructure.out.storage;

import com.uce.brainForge.backEnd.common.application.port.out.FileStoragePort;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.InputStream;
import java.net.URI;
import java.util.UUID;

@Component
public class RustFsStorageAdapter implements FileStoragePort {

    private static final Logger log = LoggerFactory.getLogger(RustFsStorageAdapter.class);

    private final S3Client s3Client;
    private final String publicBaseUrl;

    public RustFsStorageAdapter(@Value("${rustfs.url:http://localhost:9000}") String endpointUrl,
                                @Value("${rustfs.access-key:admin}") String accessKey,
                                @Value("${rustfs.secret-key:password}") String secretKey,
                                @Value("${rustfs.public-url:http://localhost:9000}") String publicBaseUrl) {
        this.publicBaseUrl = publicBaseUrl.endsWith("/")
                ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1)
                : publicBaseUrl;
        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(endpointUrl))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .forcePathStyle(true)
                .build();
    }

    @Override
    public String uploadFile(String bucket,
                             String folder,
                             String filename,
                             InputStream inputStream,
                             long contentLength,
                             String contentType) {
        ensureBucketExists(bucket);
        String sanitizedFilename = (filename == null || filename.isBlank()) ? "file" : filename.replaceAll("[^a-zA-Z0-9._-]", "_");
        String prefix = (folder == null || folder.isBlank()) ? "" : folder.replaceAll("^/+|/+$", "") + "/";
        String objectKey = prefix + UUID.randomUUID() + "_" + sanitizedFilename;

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(objectKey)
                .contentType(contentType != null ? contentType : "application/octet-stream")
                .build();

        s3Client.putObject(request, RequestBody.fromInputStream(inputStream, contentLength));
        return publicBaseUrl + "/" + bucket + "/" + objectKey;
    }

    @Override
    public void deleteFile(String bucket, String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return;
        }
        String key = extractObjectKey(bucket, fileUrl);
        if (key.isBlank()) {
            return;
        }
        s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
    }

    private void ensureBucketExists(String bucket) {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
        } catch (NoSuchBucketException ex) {
            log.info("Creating missing storage bucket: {}", bucket);
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
        }
    }

    private String extractObjectKey(String bucket, String fileUrl) {
        String withoutQuery = fileUrl.contains("?") ? fileUrl.substring(0, fileUrl.indexOf('?')) : fileUrl;
        String marker = "/" + bucket + "/";
        int idx = withoutQuery.indexOf(marker);
        if (idx >= 0) {
            return withoutQuery.substring(idx + marker.length());
        }
        return withoutQuery;
    }

    @PreDestroy
    public void close() {
        s3Client.close();
    }
}

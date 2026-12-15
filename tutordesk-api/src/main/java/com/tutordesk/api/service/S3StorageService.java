package com.tutordesk.api.service;

import com.tutordesk.api.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "tutordesk.storage.mode", havingValue = "s3")
public class S3StorageService implements StorageService {

    private final String bucket;
    private final Region region;
    private final long presignMinutes;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    public S3StorageService(
            @Value("${tutordesk.storage.s3-bucket}") String bucket,
            @Value("${tutordesk.storage.s3-region:ap-south-1}") String region,
            @Value("${tutordesk.storage.presign-minutes:15}") long presignMinutes
    ) {
        if (bucket == null || bucket.isBlank()) {
            throw new IllegalStateException("tutordesk.storage.s3-bucket must be configured when storage.mode=s3");
        }
        this.bucket = bucket.trim();
        this.region = Region.of(region);
        this.presignMinutes = presignMinutes;
        this.s3Client = S3Client.builder().region(this.region).build();
        this.s3Presigner = S3Presigner.builder().region(this.region).build();
    }

    @Override
    public StoredFile upload(String folder, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("Uploaded file cannot be empty");
        }
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String safeName = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String key = folder + "/" + UUID.randomUUID() + "_" + safeName;

        try {
            PutObjectRequest putReq = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .contentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream")
                    .build();
            s3Client.putObject(putReq, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to S3", e);
        }

        String s3Uri = "https://" + bucket + ".s3." + region.id() + ".amazonaws.com/" + key;
        return new StoredFile(key, s3Uri);
    }

    @Override
    public String generatePresignedDownloadUrl(String s3Key) {
        GetObjectRequest getReq = GetObjectRequest.builder()
                .bucket(bucket)
                .key(s3Key)
                .build();
        GetObjectPresignRequest presignReq = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(presignMinutes))
                .getObjectRequest(getReq)
                .build();
        return s3Presigner.presignGetObject(presignReq).url().toString();
    }

    @Override
    public void delete(String s3Key) {
        if (s3Key == null || s3Key.isBlank()) {
            return;
        }
        s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(s3Key).build());
    }
}

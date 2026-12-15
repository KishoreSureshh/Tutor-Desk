package com.tutordesk.api.service;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    record StoredFile(String s3Key, String fileUrl) {}

    StoredFile upload(String folder, MultipartFile file);

    String generatePresignedDownloadUrl(String s3Key);

    void delete(String s3Key);
}

package com.tutordesk.api.service;

import com.tutordesk.api.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Local disk storage fallback used in localhost development when AWS S3 is not configured.
 * Generates short-lived HMAC-signed download URLs so the flow mirrors AWS S3 pre-signed URLs.
 */
@Service
@ConditionalOnProperty(name = "tutordesk.storage.mode", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private final Path rootDir;
    private final String signingSecret;
    private final long presignMinutes;

    public LocalStorageService(
            @Value("${tutordesk.storage.local-dir:uploads}") String localDir,
            @Value("${jwt.secret}") String signingSecret,
            @Value("${tutordesk.storage.presign-minutes:15}") long presignMinutes
    ) {
        this.rootDir = Paths.get(localDir).toAbsolutePath().normalize();
        this.signingSecret = signingSecret;
        this.presignMinutes = presignMinutes;
    }

    @Override
    public StoredFile upload(String folder, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("Uploaded file cannot be empty");
        }
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String safeName = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String key = folder + "/" + UUID.randomUUID() + "_" + safeName;

        Path target = resolveSafe(key);
        try {
            Files.createDirectories(target.getParent());
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file locally", e);
        }

        String baseUrl = currentBaseUrl();
        return new StoredFile(key, baseUrl + "/api/files/download?key=" + encode(key));
    }

    @Override
    public String generatePresignedDownloadUrl(String s3Key) {
        long expires = Instant.now().plusSeconds(presignMinutes * 60).getEpochSecond();
        String sig = sign(s3Key, expires);
        return currentBaseUrl() + "/api/files/download?key=" + encode(s3Key)
                + "&expires=" + expires + "&sig=" + sig;
    }

    @Override
    public void delete(String s3Key) {
        if (s3Key == null || s3Key.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(resolveSafe(s3Key));
        } catch (IOException ignored) {
        }
    }

    public Path loadVerifiedFile(String key, long expires, String sig) {
        if (Instant.now().getEpochSecond() > expires) {
            throw ApiException.forbidden("Download link expired");
        }
        if (!sign(key, expires).equals(sig)) {
            throw ApiException.forbidden("Invalid download signature");
        }
        Path file = resolveSafe(key);
        if (!Files.exists(file)) {
            throw ApiException.notFound("File not found");
        }
        return file;
    }

    private Path resolveSafe(String key) {
        Path resolved = rootDir.resolve(key).normalize();
        if (!resolved.startsWith(rootDir)) {
            throw ApiException.badRequest("Invalid file key");
        }
        return resolved;
    }

    private String sign(String key, long expires) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signingSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal((key + ":" + expires).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (Exception e) {
            throw new RuntimeException("Failed to sign download URL", e);
        }
    }

    private String currentBaseUrl() {
        try {
            return ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        } catch (Exception e) {
            return "http://localhost:8085";
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

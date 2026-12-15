package com.tutordesk.api.controller;

import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.service.LocalStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/files")
public class FileDownloadController {

    private final LocalStorageService localStorageService;

    public FileDownloadController(@Autowired(required = false) LocalStorageService localStorageService) {
        this.localStorageService = localStorageService;
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> download(
            @RequestParam String key,
            @RequestParam long expires,
            @RequestParam String sig
    ) throws Exception {
        if (localStorageService == null) {
            throw ApiException.notFound("Local file download is disabled in S3 mode");
        }
        Path file = localStorageService.loadVerifiedFile(key, expires, sig);
        Resource resource = new UrlResource(file.toUri());
        String contentType = Files.probeContentType(file);
        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
        String fileName = file.getFileName().toString();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }
}

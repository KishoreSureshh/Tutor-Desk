package com.tutordesk.api.service;

import com.tutordesk.api.dto.ContentDtos.StudyMaterialResponse;
import com.tutordesk.api.entity.StudyMaterial;
import com.tutordesk.api.entity.Subject;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.StudyMaterialRepository;
import com.tutordesk.api.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyMaterialService {

    private final StudyMaterialRepository studyMaterialRepository;
    private final SubjectRepository subjectRepository;
    private final CurrentUserService currentUserService;
    private final StorageService storageService;

    @Transactional(readOnly = true)
    public List<StudyMaterialResponse> list(Long subjectId, Byte classLevel) {
        List<StudyMaterial> list;
        if (subjectId != null) {
            list = studyMaterialRepository.findBySubjectIdOrderByCreatedAtDesc(subjectId);
        } else if (classLevel != null) {
            list = studyMaterialRepository.findByClassLevelOrderByCreatedAtDesc(classLevel);
        } else {
            list = studyMaterialRepository.findAllByOrderByCreatedAtDesc();
        }
        return list.stream().map(StudyMaterialResponse::from).toList();
    }

    @Transactional
    public StudyMaterialResponse upload(Long subjectId, Byte classLevel, String title, MultipartFile file) {
        if (title == null || title.isBlank()) {
            throw ApiException.badRequest("Title is required");
        }
        if (classLevel == null || classLevel < 1 || classLevel > 12) {
            throw ApiException.badRequest("Class level must be between 1 and 12");
        }
        User uploader = currentUserService.requireUser();
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> ApiException.notFound("Subject not found"));

        StorageService.StoredFile stored = storageService.upload("study-materials", file);

        StudyMaterial material = StudyMaterial.builder()
                .subject(subject)
                .classLevel(classLevel)
                .title(title.trim())
                .s3Key(stored.s3Key())
                .fileUrl(stored.fileUrl())
                .uploadedBy(uploader)
                .build();
        return StudyMaterialResponse.from(studyMaterialRepository.save(material));
    }

    @Transactional(readOnly = true)
    public String getDownloadUrl(Long id) {
        StudyMaterial material = studyMaterialRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Study material not found"));
        return storageService.generatePresignedDownloadUrl(material.getS3Key());
    }

    @Transactional
    public void delete(Long id) {
        StudyMaterial material = studyMaterialRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Study material not found"));
        storageService.delete(material.getS3Key());
        studyMaterialRepository.delete(material);
    }
}

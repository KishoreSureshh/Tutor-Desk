package com.tutordesk.api.service;

import com.tutordesk.api.dto.ContentDtos.MasterTestResponse;
import com.tutordesk.api.entity.MasterTest;
import com.tutordesk.api.entity.Subject;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.MasterTestRepository;
import com.tutordesk.api.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MasterTestService {

    private final MasterTestRepository masterTestRepository;
    private final SubjectRepository subjectRepository;
    private final CurrentUserService currentUserService;
    private final StorageService storageService;

    @Transactional(readOnly = true)
    public List<MasterTestResponse> list(Long subjectId) {
        List<MasterTest> tests = (subjectId != null)
                ? masterTestRepository.findBySubjectIdOrderByCreatedAtDesc(subjectId)
                : masterTestRepository.findAllByOrderByCreatedAtDesc();
        return tests.stream().map(MasterTestResponse::from).toList();
    }

    @Transactional
    public MasterTestResponse create(Long subjectId, Byte classLevel, String title, Integer totalMarks, MultipartFile file) {
        if (title == null || title.isBlank()) {
            throw ApiException.badRequest("Title is required");
        }
        if (classLevel == null || classLevel < 1 || classLevel > 12) {
            throw ApiException.badRequest("Class level must be between 1 and 12");
        }
        if (totalMarks == null || totalMarks <= 0) {
            throw ApiException.badRequest("Total marks must be positive");
        }
        User creator = currentUserService.requireUser();
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> ApiException.notFound("Subject not found"));

        String s3Key = null;
        if (file != null && !file.isEmpty()) {
            s3Key = storageService.upload("master-tests", file).s3Key();
        }

        MasterTest test = MasterTest.builder()
                .subject(subject)
                .classLevel(classLevel)
                .title(title.trim())
                .totalMarks(totalMarks)
                .s3Key(s3Key)
                .createdBy(creator)
                .build();
        return MasterTestResponse.from(masterTestRepository.save(test));
    }

    @Transactional(readOnly = true)
    public String getDownloadUrl(Long id) {
        MasterTest test = masterTestRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Master test not found"));
        if (test.getS3Key() == null || test.getS3Key().isBlank()) {
            throw ApiException.notFound("No question paper file attached to this master test");
        }
        return storageService.generatePresignedDownloadUrl(test.getS3Key());
    }

    @Transactional
    public void delete(Long id) {
        MasterTest test = masterTestRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Master test not found"));
        storageService.delete(test.getS3Key());
        masterTestRepository.delete(test);
    }
}

package com.tutordesk.api.service;

import com.tutordesk.api.dto.SubjectDtos.SubjectRequest;
import com.tutordesk.api.dto.SubjectDtos.SubjectResponse;
import com.tutordesk.api.entity.Subject;
import com.tutordesk.api.exception.ApiException;
import com.tutordesk.api.repository.BatchRepository;
import com.tutordesk.api.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final BatchRepository batchRepository;

    public List<SubjectResponse> getAll() {
        return subjectRepository.findAllByOrderByClassLevelAscNameAsc().stream()
                .map(SubjectResponse::from)
                .toList();
    }

    @Transactional
    public SubjectResponse create(SubjectRequest req) {
        String code = req.code().trim().toUpperCase();
        if (subjectRepository.existsByCodeIgnoreCase(code)) {
            throw ApiException.conflict("Subject code already exists: " + code);
        }
        Subject subject = Subject.builder()
                .code(code)
                .name(req.name().trim())
                .classLevel(req.classLevel())
                .build();
        return SubjectResponse.from(subjectRepository.save(subject));
    }

    @Transactional
    public SubjectResponse update(Long id, SubjectRequest req) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Subject not found"));

        String code = req.code().trim().toUpperCase();
        if (!code.equalsIgnoreCase(subject.getCode()) && subjectRepository.existsByCodeIgnoreCase(code)) {
            throw ApiException.conflict("Subject code already exists: " + code);
        }
        subject.setCode(code);
        subject.setName(req.name().trim());
        subject.setClassLevel(req.classLevel());
        return SubjectResponse.from(subjectRepository.save(subject));
    }

    @Transactional
    public void delete(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Subject not found"));
        if (batchRepository.existsBySubjectIdAndActiveTrue(id)) {
            throw ApiException.conflict("Cannot delete subject with active batches");
        }
        subjectRepository.delete(subject);
    }
}

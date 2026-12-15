package com.tutordesk.api.dto;

import com.tutordesk.api.entity.MasterTest;
import com.tutordesk.api.entity.StudyMaterial;

import java.time.LocalDateTime;

public final class ContentDtos {
    private ContentDtos() {}

    public record StudyMaterialResponse(
            Long id,
            Long subjectId,
            String subjectCode,
            String subjectName,
            Byte classLevel,
            String title,
            String s3Key,
            String uploadedByName,
            LocalDateTime createdAt
    ) {
        public static StudyMaterialResponse from(StudyMaterial m) {
            return new StudyMaterialResponse(
                    m.getId(),
                    m.getSubject().getId(),
                    m.getSubject().getCode(),
                    m.getSubject().getName(),
                    m.getClassLevel(),
                    m.getTitle(),
                    m.getS3Key(),
                    m.getUploadedBy().getFullName(),
                    m.getCreatedAt()
            );
        }
    }

    public record MasterTestResponse(
            Long id,
            Long subjectId,
            String subjectCode,
            String subjectName,
            Byte classLevel,
            String title,
            Integer totalMarks,
            boolean hasPaperFile,
            String createdByName,
            LocalDateTime createdAt
    ) {
        public static MasterTestResponse from(MasterTest mt) {
            return new MasterTestResponse(
                    mt.getId(),
                    mt.getSubject().getId(),
                    mt.getSubject().getCode(),
                    mt.getSubject().getName(),
                    mt.getClassLevel(),
                    mt.getTitle(),
                    mt.getTotalMarks(),
                    mt.getS3Key() != null && !mt.getS3Key().isBlank(),
                    mt.getCreatedBy().getFullName(),
                    mt.getCreatedAt()
            );
        }
    }
}

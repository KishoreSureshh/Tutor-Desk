package com.tutordesk.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "student_marks")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentMark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "batch_test_id", nullable = false)
    private BatchTest batchTest;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "marks_obtained", nullable = false, precision = 5, scale = 2)
    private BigDecimal marksObtained;

    @Column(name = "is_passed", nullable = false)
    private boolean passed;

    @Column(length = 255)
    private String remarks;
}

package com.tutordesk.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "batch_tests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BatchTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private Batch batch;

    @ManyToOne
    @JoinColumn(name = "master_test_id")
    private MasterTest masterTest;

    @ManyToOne(optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "test_date", nullable = false)
    private LocalDate testDate;

    @Column(name = "total_marks", nullable = false)
    private Integer totalMarks;
}

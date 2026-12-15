package com.tutordesk.api.entity;

import com.tutordesk.api.enums.SalaryStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "teacher_salaries")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TeacherSalary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @ManyToOne(optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @Column(name = "salary_month", nullable = false, columnDefinition = "CHAR(7)")
    private String salaryMonth;

    @Builder.Default
    @Column(name = "days_present", nullable = false)
    private Integer daysPresent = 0;

    @Column(name = "net_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal netAmount;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SalaryStatus status = SalaryStatus.PENDING;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;
}

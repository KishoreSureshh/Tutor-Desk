package com.tutordesk.api.entity;

import com.tutordesk.api.enums.ShareType;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "branches")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    private String address;

    @OneToOne
    @JoinColumn(name = "manager_id", unique = true)
    private User manager;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "share_type", nullable = false)
    private ShareType shareType = ShareType.PERCENTAGE;

    @Builder.Default
    @Column(name = "share_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal shareValue = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;
}
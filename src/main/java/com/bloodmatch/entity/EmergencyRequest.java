package com.bloodmatch.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "emergency_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id", nullable = false)
    private Hospital hospital;

    private String patientName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BloodGroup requiredBloodGroup;

    @Column(nullable = false)
    private Integer unitsNeeded;

    @Builder.Default
    private Integer unitsFulfilled = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UrgencyLevel urgencyLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EmergencyStatus status = EmergencyStatus.PENDING;
}

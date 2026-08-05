package com.bloodmatch.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "donors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Donor extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String fullName;

    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private BloodGroup bloodGroup;

    private Double latitude;
    
    private Double longitude;

    @Builder.Default
    private boolean isAvailable = true;
}

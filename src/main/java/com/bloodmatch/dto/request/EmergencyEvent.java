package com.bloodmatch.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EmergencyEvent implements Serializable {
    private Long emergencyId;
    private Long donorId;
    private String donorEmail;
    private String donorName;
    private String donorPhone;
    private String hospitalName;
    private String requiredBloodGroup;
    private double distanceKm;
}

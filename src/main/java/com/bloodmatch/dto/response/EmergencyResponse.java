package com.bloodmatch.dto.response;

import com.bloodmatch.entity.BloodGroup;
import com.bloodmatch.entity.EmergencyStatus;
import com.bloodmatch.entity.UrgencyLevel;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmergencyResponse {
    private Long id;
    private String hospitalName;
    private String patientName;
    private BloodGroup requiredBloodGroup;
    private Integer unitsNeeded;
    private Integer unitsFulfilled;
    private UrgencyLevel urgencyLevel;
    private EmergencyStatus status;
}

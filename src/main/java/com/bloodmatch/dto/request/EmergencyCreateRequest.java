package com.bloodmatch.dto.request;

import com.bloodmatch.entity.BloodGroup;
import com.bloodmatch.entity.UrgencyLevel;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EmergencyCreateRequest {

    @NotBlank(message = "Patient name is required")
    private String patientName;

    @NotNull(message = "Required blood group is required")
    private BloodGroup requiredBloodGroup;

    @NotNull(message = "Units needed is required")
    @Min(value = 1, message = "At least 1 unit is required")
    private Integer unitsNeeded;

    @NotNull(message = "Urgency level is required")
    private UrgencyLevel urgencyLevel;
}

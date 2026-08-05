package com.bloodmatch.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class HospitalProfileRequest {
    
    @NotBlank(message = "Hospital name is required")
    private String hospitalName;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Contact number is required")
    private String contactNumber;
}

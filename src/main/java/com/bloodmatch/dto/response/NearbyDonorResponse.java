package com.bloodmatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NearbyDonorResponse {
    private Long donorId;
    private String fullName;
    private String donorEmail;
    private String bloodGroup;
    private String phoneNumber;
    private double distanceKm;
}

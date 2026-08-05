package com.bloodmatch.service;

import com.bloodmatch.dto.request.EmergencyCreateRequest;
import com.bloodmatch.dto.response.EmergencyResponse;
import com.bloodmatch.entity.EmergencyStatus;

public interface EmergencyService {
    EmergencyResponse createEmergency(String hospitalEmail, EmergencyCreateRequest request);
    EmergencyResponse getEmergency(Long emergencyId);
    EmergencyResponse updateStatus(Long emergencyId, EmergencyStatus status);
}

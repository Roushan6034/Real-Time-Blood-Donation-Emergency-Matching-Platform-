package com.bloodmatch.service;

import com.bloodmatch.dto.request.DonorProfileRequest;
import com.bloodmatch.dto.request.LocationUpdateRequest;
import com.bloodmatch.entity.Donor;

public interface DonorService {
    Donor updateProfile(String userEmail, DonorProfileRequest request);
    Donor updateLocation(String userEmail, LocationUpdateRequest request);
    Donor toggleAvailability(String userEmail, boolean isAvailable);
    Donor getProfile(String userEmail);
    void streamLocation(String userEmail, Long emergencyId, LocationUpdateRequest request);
}

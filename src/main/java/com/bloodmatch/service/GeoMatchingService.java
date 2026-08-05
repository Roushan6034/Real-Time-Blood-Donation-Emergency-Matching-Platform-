package com.bloodmatch.service;

import com.bloodmatch.dto.response.NearbyDonorResponse;
import com.bloodmatch.entity.BloodGroup;

import java.util.List;

public interface GeoMatchingService {
    void updateDonorLocation(Long donorId, String bloodGroup, double latitude, double longitude);
    void removeDonorLocation(Long donorId, String bloodGroup);
    List<NearbyDonorResponse> findNearbyDonors(BloodGroup bloodGroup, double latitude, double longitude, double radiusInKm);
}

package com.bloodmatch.service.impl;

import com.bloodmatch.dto.request.DonorProfileRequest;
import com.bloodmatch.dto.request.LocationUpdateRequest;
import com.bloodmatch.entity.Donor;
import com.bloodmatch.entity.EmergencyRequest;
import com.bloodmatch.entity.User;
import com.bloodmatch.repository.DonorRepository;
import com.bloodmatch.repository.EmergencyRequestRepository;
import com.bloodmatch.repository.UserRepository;
import com.bloodmatch.service.DonorService;
import com.bloodmatch.service.GeoMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class DonorServiceImpl implements DonorService {

    private final DonorRepository donorRepository;
    private final UserRepository userRepository;
    private final GeoMatchingService geoMatchingService;
    private final EmergencyRequestRepository emergencyRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @CachePut(value = "donors", key = "#userEmail")
    public Donor updateProfile(String userEmail, DonorProfileRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Donor donor = donorRepository.findByUserId(user.getId())
                .orElse(Donor.builder().user(user).build());

        donor.setFullName(request.getFullName());
        donor.setPhoneNumber(request.getPhoneNumber());
        donor.setBloodGroup(request.getBloodGroup());
        
        return donorRepository.save(donor);
    }

    @Override
    @CachePut(value = "donors", key = "#userEmail")
    public Donor updateLocation(String userEmail, LocationUpdateRequest request) {
        Donor donor = getDonorByUserEmail(userEmail);
        donor.setLatitude(request.getLatitude());
        donor.setLongitude(request.getLongitude());
        
        // Push to MySQL
        donor = donorRepository.save(donor);

        // Push to Redis GEO index
        if (donor.getBloodGroup() != null) {
            geoMatchingService.updateDonorLocation(
                    donor.getId(), 
                    donor.getBloodGroup().name(), 
                    request.getLatitude(), 
                    request.getLongitude()
            );
        }
        
        return donor;
    }

    @Override
    @CachePut(value = "donors", key = "#userEmail")
    public Donor toggleAvailability(String userEmail, boolean isAvailable) {
        Donor donor = getDonorByUserEmail(userEmail);
        donor.setAvailable(isAvailable);
        return donorRepository.save(donor);
    }

    @Override
    @Cacheable(value = "donors", key = "#userEmail")
    public Donor getProfile(String userEmail) {
        return getDonorByUserEmail(userEmail);
    }

    @Override
    public void streamLocation(String userEmail, Long emergencyId, LocationUpdateRequest request) {
        Donor donor = getDonorByUserEmail(userEmail);
        
        // Push the live tracking directly to the hospital's websocket
        EmergencyRequest emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new RuntimeException("Emergency not found"));
                
        String destination = "/topic/hospitals/" + emergency.getHospital().getId() + "/tracking";
        
        Map<String, Object> payload = Map.of(
                "donorId", donor.getId(),
                "donorName", donor.getFullName(),
                "latitude", request.getLatitude(),
                "longitude", request.getLongitude()
        );
        
        messagingTemplate.convertAndSend(destination, payload);
    }

    private Donor getDonorByUserEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return donorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Donor profile not found. Please complete profile first."));
    }
}

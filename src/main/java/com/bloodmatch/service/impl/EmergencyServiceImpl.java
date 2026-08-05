package com.bloodmatch.service.impl;

import com.bloodmatch.dto.request.EmergencyCreateRequest;
import com.bloodmatch.dto.response.EmergencyResponse;
import com.bloodmatch.dto.response.NearbyDonorResponse;
import com.bloodmatch.entity.EmergencyRequest;
import com.bloodmatch.entity.EmergencyStatus;
import com.bloodmatch.entity.Hospital;
import com.bloodmatch.entity.User;
import com.bloodmatch.notification.NotificationProducer;
import com.bloodmatch.repository.DonorRepository;
import com.bloodmatch.repository.DonorResponseRepository;
import com.bloodmatch.repository.EmergencyRequestRepository;
import com.bloodmatch.repository.HospitalRepository;
import com.bloodmatch.repository.UserRepository;
import com.bloodmatch.service.EmergencyService;
import com.bloodmatch.service.GeoMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmergencyServiceImpl implements EmergencyService {

    private final EmergencyRequestRepository emergencyRepository;
    private final HospitalRepository hospitalRepository;
    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final DonorResponseRepository donorResponseRepository;
    private final GeoMatchingService geoMatchingService;
    private final NotificationProducer notificationProducer;

    @Override
    public EmergencyResponse createEmergency(String hospitalEmail, EmergencyCreateRequest request) {
        Hospital hospital = getHospitalByUserEmail(hospitalEmail);

        EmergencyRequest emergency = EmergencyRequest.builder()
                .hospital(hospital)
                .patientName(request.getPatientName())
                .requiredBloodGroup(request.getRequiredBloodGroup())
                .unitsNeeded(request.getUnitsNeeded())
                .urgencyLevel(request.getUrgencyLevel())
                .status(EmergencyStatus.PENDING)
                .build();

        emergency = emergencyRepository.save(emergency);
        
        // Find nearby donors
        double hospitalLat = hospital.getLatitude() != null ? hospital.getLatitude() : 0.0;
        double hospitalLng = hospital.getLongitude() != null ? hospital.getLongitude() : -0.11;
        
        List<NearbyDonorResponse> nearbyDonors = geoMatchingService.findNearbyDonors(
                request.getRequiredBloodGroup(), 
                hospitalLat, 
                hospitalLng, 
                15.0
        );

        // Send Async Notifications
        for (NearbyDonorResponse donorDto : nearbyDonors) {
            com.bloodmatch.dto.request.EmergencyEvent event = com.bloodmatch.dto.request.EmergencyEvent.builder()
                    .emergencyId(emergency.getId())
                    .donorId(donorDto.getDonorId())
                    .donorEmail(donorDto.getDonorEmail())
                    .donorName(donorDto.getFullName())
                    .donorPhone(donorDto.getPhoneNumber())
                    .hospitalName(hospital.getHospitalName())
                    .requiredBloodGroup(request.getRequiredBloodGroup().name())
                    .distanceKm(donorDto.getDistanceKm())
                    .build();
            
            notificationProducer.sendEmergencyNotification(event);
        }

        return mapToResponse(emergency);
    }

    @Override
    public EmergencyResponse getEmergency(Long emergencyId) {
        EmergencyRequest emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new RuntimeException("Emergency not found"));
        return mapToResponse(emergency);
    }

    @Override
    public EmergencyResponse updateStatus(Long emergencyId, EmergencyStatus status) {
        EmergencyRequest emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new RuntimeException("Emergency not found"));
        
        emergency.setStatus(status);
        emergency = emergencyRepository.save(emergency);
        return mapToResponse(emergency);
    }

    private Hospital getHospitalByUserEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return hospitalRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Hospital newHospital = Hospital.builder()
                            .user(user)
                            .hospitalName("Demo Hospital")
                            .build();
                    return hospitalRepository.save(newHospital);
                });
    }

    private EmergencyResponse mapToResponse(EmergencyRequest e) {
        return EmergencyResponse.builder()
                .id(e.getId())
                .hospitalName(e.getHospital().getHospitalName())
                .patientName(e.getPatientName())
                .requiredBloodGroup(e.getRequiredBloodGroup())
                .unitsNeeded(e.getUnitsNeeded())
                .unitsFulfilled(e.getUnitsFulfilled())
                .urgencyLevel(e.getUrgencyLevel())
                .status(e.getStatus())
                .build();
    }
}

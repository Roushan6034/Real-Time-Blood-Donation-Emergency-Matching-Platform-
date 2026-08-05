package com.bloodmatch.service.impl;

import com.bloodmatch.entity.Donor;
import com.bloodmatch.entity.DonorResponse;
import com.bloodmatch.entity.EmergencyRequest;
import com.bloodmatch.entity.ResponseStatus;
import com.bloodmatch.entity.User;
import com.bloodmatch.repository.DonorRepository;
import com.bloodmatch.repository.DonorResponseRepository;
import com.bloodmatch.repository.EmergencyRequestRepository;
import com.bloodmatch.repository.UserRepository;
import com.bloodmatch.service.DonorResponseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class DonorResponseServiceImpl implements DonorResponseService {

    private final DonorResponseRepository donorResponseRepository;
    private final EmergencyRequestRepository emergencyRequestRepository;
    private final DonorRepository donorRepository;
    private final UserRepository userRepository;
    
    // Spring's WebSocket template for pushing messages to clients
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public void respondToEmergency(String donorEmail, Long emergencyId, ResponseStatus status, Integer unitsDonated) {
        User user = userRepository.findByEmail(donorEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Donor donor = donorRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Donor newDonor = Donor.builder()
                            .user(user)
                            .fullName("Demo Donor")
                            .phoneNumber("555-1234")
                            .isAvailable(true)
                            .bloodGroup(com.bloodmatch.entity.BloodGroup.O_NEG)
                            .build();
                    return donorRepository.save(newDonor);
                });
        
        processResponse(emergencyId, donor.getId(), status, unitsDonated);
    }

    @Override
    @Transactional
    public void respondToEmergency(Long donorId, Long emergencyId, ResponseStatus status, Integer unitsDonated) {
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new RuntimeException("Donor not found"));
        
        processResponse(emergencyId, donor.getId(), status, unitsDonated);
    }

    public void processResponse(Long emergencyId, Long donorId, ResponseStatus status, Integer unitsDonated) {
        // Use the PESSIMISTIC_WRITE locked query to completely block other threads from reading this row
        EmergencyRequest emergency = emergencyRequestRepository.findByIdLocked(emergencyId)
                .orElseThrow(() -> new RuntimeException("Emergency not found"));
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new RuntimeException("Donor not found"));

        if (status == ResponseStatus.ACCEPTED) {
            int currentFulfilled = emergency.getUnitsFulfilled() != null ? emergency.getUnitsFulfilled() : 0;
            if (currentFulfilled >= emergency.getUnitsNeeded()) {
                throw new IllegalStateException("FULFILLED");
            }
            if (currentFulfilled + unitsDonated > emergency.getUnitsNeeded()) {
                throw new IllegalStateException("TOO_MANY_UNITS");
            }
            
            emergency.setUnitsFulfilled(currentFulfilled + unitsDonated);
            if (emergency.getUnitsFulfilled().equals(emergency.getUnitsNeeded())) {
                emergency.setStatus(com.bloodmatch.entity.EmergencyStatus.FULFILLED);
            } else {
                emergency.setStatus(com.bloodmatch.entity.EmergencyStatus.PARTIALLY_FULFILLED);
            }
            emergencyRequestRepository.save(emergency);
        }

        DonorResponse response = DonorResponse.builder()
                .donor(donor)
                .emergencyRequest(emergency)
                .status(status)
                .unitsDonated(unitsDonated)
                .build();
                
        donorResponseRepository.save(response);

        if (status == ResponseStatus.ACCEPTED) {
            log.info("Donor {} accepted emergency {}. Pushing websocket update...", donor.getFullName(), emergencyId);
            
            // Notifying Hospital Dashboard via WebSockets
            com.bloodmatch.dto.response.DashboardNotification notification = com.bloodmatch.dto.response.DashboardNotification.builder()
                    .emergencyId(emergency.getId())
                    .donorName(donor.getFullName())
                    .donorPhone(donor.getPhoneNumber())
                    .status(status.name())
                    .unitsFulfilled(emergency.getUnitsFulfilled())
                    .unitsNeeded(emergency.getUnitsNeeded())
                    .unitsDonated(unitsDonated)
                    .build();
            messagingTemplate.convertAndSend("/topic/hospitals/" + emergency.getHospital().getId(), notification);

            // Instantly push  last known location to the map so they appear immediately
            if (donor.getLatitude() != null && donor.getLongitude() != null) {
                String trackingDest = "/topic/hospitals/" + emergency.getHospital().getId() + "/tracking";
                Map<String, Object> trackingPayload = Map.of(
                        "donorId", donor.getId(),
                        "donorName", donor.getFullName(),
                        "latitude", donor.getLatitude(),
                        "longitude", donor.getLongitude()
                );
                messagingTemplate.convertAndSend(trackingDest, trackingPayload);
            }
        }
    }
}

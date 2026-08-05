package com.bloodmatch.controller;

import com.bloodmatch.dto.request.HospitalLocationRequest;
import com.bloodmatch.dto.request.HospitalProfileRequest;
import com.bloodmatch.entity.Hospital;
import com.bloodmatch.entity.User;
import com.bloodmatch.repository.HospitalRepository;
import com.bloodmatch.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/hospital")
@RequiredArgsConstructor
@CrossOrigin("*") // Allow frontend to fetch data
public class HospitalController {

    private final HospitalRepository hospitalRepository;
    private final UserRepository userRepository;

    @PutMapping("/profile")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<Hospital> updateProfile(
            Authentication authentication,
            @Valid @RequestBody HospitalProfileRequest request) {
        
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Hospital hospital = hospitalRepository.findByUserId(user.getId())
                .orElseGet(() -> Hospital.builder().user(user).build());

        hospital.setHospitalName(request.getHospitalName());
        hospital.setAddress(request.getAddress());
        hospital.setContactNumber(request.getContactNumber());
        
        return ResponseEntity.ok(hospitalRepository.save(hospital));
    }

    @PutMapping("/location")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<Hospital> updateLocation(
            Authentication authentication,
            @Valid @RequestBody HospitalLocationRequest request) {
        
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Hospital hospital = hospitalRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Hospital newProfile = Hospital.builder()
                            .user(user)
                            .hospitalName("Demo Hospital")
                            .address("India ")
                            .contactNumber("010101001")
                            .build();
                    return hospitalRepository.save(newProfile);
                });

        hospital.setLatitude(request.getLatitude());
        hospital.setLongitude(request.getLongitude());
        
        return ResponseEntity.ok(hospitalRepository.save(hospital));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getHospitalLocation(@PathVariable Long id) {
        Hospital hospital = hospitalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospital not found"));
        
        return ResponseEntity.ok(Map.of(
            "hospitalId", hospital.getId(),
            "hospitalName", hospital.getHospitalName(),
            "latitude", hospital.getLatitude() != null ? hospital.getLatitude() : 40.7128,
            "longitude", hospital.getLongitude() != null ? hospital.getLongitude() : -74.0060
        ));
    }
}

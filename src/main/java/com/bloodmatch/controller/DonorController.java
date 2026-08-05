package com.bloodmatch.controller;

import com.bloodmatch.dto.request.DonorProfileRequest;
import com.bloodmatch.dto.request.LocationUpdateRequest;
import com.bloodmatch.dto.response.NearbyDonorResponse;
import com.bloodmatch.entity.BloodGroup;
import com.bloodmatch.entity.Donor;
import com.bloodmatch.entity.ResponseStatus;
import com.bloodmatch.service.DonorResponseService;
import com.bloodmatch.service.DonorService;
import com.bloodmatch.service.GeoMatchingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donor")
@RequiredArgsConstructor
public class DonorController {

    private final DonorService donorService;
    private final GeoMatchingService geoMatchingService;
    private final DonorResponseService donorResponseService;

    @GetMapping("/profile")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<Donor> getProfile(Authentication authentication) {
        return ResponseEntity.ok(donorService.getProfile(authentication.getName()));
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<Donor> updateProfile(
            Authentication authentication,
            @Valid @RequestBody DonorProfileRequest request) {
        return ResponseEntity.ok(donorService.updateProfile(authentication.getName(), request));
    }

    @PutMapping("/location")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<Donor> updateLocation(
            Authentication authentication,
            @Valid @RequestBody LocationUpdateRequest request) {
        return ResponseEntity.ok(donorService.updateLocation(authentication.getName(), request));
    }

    @PutMapping("/tracking/{emergencyId}")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<String> streamLocation(
            Authentication authentication,
            @PathVariable Long emergencyId,
            @Valid @RequestBody LocationUpdateRequest request) {
        donorService.streamLocation(authentication.getName(), emergencyId, request);
        return ResponseEntity.ok("Location streamed to hospital");
    }

    @PutMapping("/availability")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<Donor> toggleAvailability(
            Authentication authentication,
            @RequestParam boolean isAvailable) {
        return ResponseEntity.ok(donorService.toggleAvailability(authentication.getName(), isAvailable));
    }

    @GetMapping("/nearby")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<List<NearbyDonorResponse>> findNearbyDonors(
            @RequestParam BloodGroup bloodGroup,
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "10.0") double radiusKm) {
        
        return ResponseEntity.ok(geoMatchingService.findNearbyDonors(bloodGroup, latitude, longitude, radiusKm));
    }

    @PostMapping("/respond/{emergencyId}")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<String> respondToEmergency(
            Authentication authentication,
            @PathVariable Long emergencyId,
            @RequestParam ResponseStatus status,
            @RequestParam(defaultValue = "1") Integer unitsDonated) {
        
        Integer units = (status == ResponseStatus.ACCEPTED) ? unitsDonated : 0;
        donorResponseService.respondToEmergency(authentication.getName(), emergencyId, status, units);
        return ResponseEntity.ok("Response recorded successfully");
    }
}

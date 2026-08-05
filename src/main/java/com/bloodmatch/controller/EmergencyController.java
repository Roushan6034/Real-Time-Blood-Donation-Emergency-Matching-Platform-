package com.bloodmatch.controller;

import com.bloodmatch.dto.request.EmergencyCreateRequest;
import com.bloodmatch.dto.response.EmergencyResponse;
import com.bloodmatch.entity.EmergencyStatus;
import com.bloodmatch.service.EmergencyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emergency")
@RequiredArgsConstructor
public class EmergencyController {

    private final EmergencyService emergencyService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('HOSPITAL')") // Only Hospitals can create emergencies
    public ResponseEntity<EmergencyResponse> createEmergency(
            Authentication authentication,
            @Valid @RequestBody EmergencyCreateRequest request) {
        return ResponseEntity.ok(emergencyService.createEmergency(authentication.getName(), request));
    }

    @GetMapping("/{id}")
    // Hospitals and Admin can view
    @PreAuthorize("hasRole('HOSPITAL') or hasRole('ADMIN')") 
    public ResponseEntity<EmergencyResponse> getEmergency(@PathVariable Long id) {
        return ResponseEntity.ok(emergencyService.getEmergency(id));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<EmergencyResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam EmergencyStatus status) {
        return ResponseEntity.ok(emergencyService.updateStatus(id, status));
    }
}

package com.bloodmatch.controller;

import com.bloodmatch.entity.ResponseStatus;
import com.bloodmatch.service.DonorResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/donors/responses")
@RequiredArgsConstructor
public class DonorResponseController {

    private final DonorResponseService donorResponseService;

    @PostMapping("/{emergencyId}/accept")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<String> acceptRequest(@PathVariable Long emergencyId, Authentication authentication, @RequestParam(defaultValue = "1") Integer unitsDonated) {
        donorResponseService.respondToEmergency(authentication.getName(), emergencyId, ResponseStatus.ACCEPTED, unitsDonated);
        return ResponseEntity.ok("Emergency accepted successfully! The hospital has been notified in real-time.");
    }

    @PostMapping("/{emergencyId}/reject")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<String> rejectRequest(@PathVariable Long emergencyId, Authentication authentication) {
        donorResponseService.respondToEmergency(authentication.getName(), emergencyId, ResponseStatus.REJECTED, 0);
        return ResponseEntity.ok("Emergency rejected.");
    }
}

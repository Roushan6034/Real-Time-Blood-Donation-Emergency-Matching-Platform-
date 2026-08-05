package com.bloodmatch.controller;

import com.bloodmatch.dto.request.LoginRequest;
import com.bloodmatch.dto.request.RegisterRequest;
import com.bloodmatch.dto.response.AuthResponse;
import com.bloodmatch.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @RateLimiter(name = "authRateLimiter", fallbackMethod = "rateLimitFallback")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    @RateLimiter(name = "authRateLimiter", fallbackMethod = "rateLimitFallback")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    public ResponseEntity<AuthResponse> rateLimitFallback(Exception ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(AuthResponse.builder()
                        .token("RATE_LIMIT_EXCEEDED")
                        .build());
    }
}

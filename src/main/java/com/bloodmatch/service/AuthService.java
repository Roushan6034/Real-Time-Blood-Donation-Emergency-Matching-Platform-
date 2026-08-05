package com.bloodmatch.service;

import com.bloodmatch.dto.request.LoginRequest;
import com.bloodmatch.dto.request.RegisterRequest;
import com.bloodmatch.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}

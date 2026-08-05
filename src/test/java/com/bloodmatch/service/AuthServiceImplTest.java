package com.bloodmatch.service;

import com.bloodmatch.dto.request.RegisterRequest;
import com.bloodmatch.dto.response.AuthResponse;
import com.bloodmatch.entity.Role;
import com.bloodmatch.entity.User;
import com.bloodmatch.repository.UserRepository;
import com.bloodmatch.security.JwtService;
import com.bloodmatch.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private JwtService jwtService;
    
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequest.builder()
                .email("test@donor.com")
                .password("password123")
                .role(Role.DONOR)
                .build();
    }

    @Test
    void register_ShouldSaveUserAndReturnToken_WhenEmailIsUnique() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");
        when(jwtService.generateToken(any(User.class))).thenReturn("mocked_jwt_token");
        when(userRepository.save(any(User.class))).thenReturn(new User());

        // Act
        AuthResponse response = authService.register(registerRequest);

        // Assert
        assertNotNull(response);
        assertEquals("mocked_jwt_token", response.getToken());
        assertEquals("test@donor.com", response.getEmail());
        assertEquals("DONOR", response.getRole());
        
        // Verify repository save was called exactly once
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_ShouldThrowException_WhenEmailAlreadyExists() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(new User()));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.register(registerRequest);
        });

        assertEquals("Email already taken", exception.getMessage());
        
        // Verify repository save was NEVER called
        verify(userRepository, never()).save(any(User.class));
    }
}

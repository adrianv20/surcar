package com.surcar.main.controller;

import com.surcar.main.dto.AuthRequest;
import com.surcar.main.dto.AuthResponse;
import com.surcar.main.dto.UserRegistrationRequest;
import com.surcar.main.entity.User;
import com.surcar.main.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private AuthRequest authRequest;
    private AuthResponse authResponse;
    private UserRegistrationRequest registrationRequest;

    @BeforeEach
    void setUp() {
        authRequest = AuthRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        authResponse = AuthResponse.builder()
                .token("jwt_token_123")
                .type("Bearer")
                .email("test@example.com")
                .fullName("Test User")
                .role("SELLER")
                .build();

        registrationRequest = UserRegistrationRequest.builder()
                .email("newuser@example.com")
                .password("SecurePass123!")
                .fullName("New User")
                .phone("+1234567890")
                .role(User.UserRole.SELLER)
                .build();
    }

    @Test
    void testLoginSuccess() {
        // Arrange
        when(authService.login(any(AuthRequest.class)))
                .thenReturn(authResponse);

        // Act
        ResponseEntity<AuthResponse> response = authController.login(authRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("jwt_token_123", response.getBody().getToken());
        assertEquals("Bearer", response.getBody().getType());
        assertEquals("test@example.com", response.getBody().getEmail());
    }

    @Test
    void testRegisterSuccess() {
        // Arrange
        when(authService.register(any(UserRegistrationRequest.class)))
                .thenReturn(authResponse);

        // Act
        ResponseEntity<AuthResponse> response = authController.register(registrationRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("jwt_token_123", response.getBody().getToken());
    }
}

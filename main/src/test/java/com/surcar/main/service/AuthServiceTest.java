package com.surcar.main.service;

import com.surcar.main.dto.AuthRequest;
import com.surcar.main.dto.AuthResponse;
import com.surcar.main.dto.UserRegistrationRequest;
import com.surcar.main.entity.User;
import com.surcar.main.exception.ValidationException;
import com.surcar.main.repository.UserRepository;
import com.surcar.main.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private AuthRequest authRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .email("test@example.com")
                .password("encoded_password")
                .fullName("Test User")
                .phone("+1234567890")
                .role(User.UserRole.SELLER)
                .build();
        testUser.setActive(true);
        testUser.setDeleted(false);

        authRequest = AuthRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();
    }

    @Test
    void testLoginSuccess() {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRepository.findByEmailAndDeletedFalse("test@example.com"))
                .thenReturn(Optional.of(testUser));
        when(tokenProvider.generateToken(authentication))
                .thenReturn("valid_jwt_token");

        // Act
        AuthResponse response = authService.login(authRequest);

        // Assert
        assertNotNull(response);
        assertEquals("valid_jwt_token", response.getToken());
        assertEquals("Bearer", response.getType());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("Test User", response.getFullName());
        assertEquals("SELLER", response.getRole());

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByEmailAndDeletedFalse(anyString());
        verify(tokenProvider, times(1)).generateToken(authentication);
    }

    @Test
    void testLoginUserNotFound() {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRepository.findByEmailAndDeletedFalse("test@example.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ValidationException.class, () -> authService.login(authRequest));

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByEmailAndDeletedFalse(anyString());
        verify(tokenProvider, never()).generateToken(any(Authentication.class));
    }

    @Test
    void testRegisterSuccess() {
        // Arrange
        UserRegistrationRequest registrationRequest = UserRegistrationRequest.builder()
                .email("newuser@example.com")
                .password("SecurePass123!")
                .fullName("New User")
                .phone("+9876543210")
                .role(User.UserRole.SELLER)
                .build();

        when(userRepository.findByEmail("newuser@example.com"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("SecurePass123!"))
                .thenReturn("encoded_secure_password");
        when(userRepository.save(any(User.class)))
                .thenReturn(testUser);
        when(tokenProvider.generateToken(anyString()))
                .thenReturn("jwt_token_for_new_user");

        // Act
        AuthResponse response = authService.register(registrationRequest);

        // Assert
        assertNotNull(response);
        assertEquals("jwt_token_for_new_user", response.getToken());
        assertEquals("Bearer", response.getType());

        verify(userRepository, times(1)).findByEmail("newuser@example.com");
        verify(passwordEncoder, times(1)).encode("SecurePass123!");
        verify(userRepository, times(1)).save(any(User.class));
        verify(tokenProvider, times(1)).generateToken(anyString());
    }

    @Test
    void testRegisterEmailAlreadyExists() {
        // Arrange
        UserRegistrationRequest registrationRequest = UserRegistrationRequest.builder()
                .email("test@example.com")
                .password("SecurePass123!")
                .fullName("Test User")
                .phone("+1234567890")
                .role(User.UserRole.SELLER)
                .build();

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(testUser));

        // Act & Assert
        assertThrows(ValidationException.class, () -> authService.register(registrationRequest));

        verify(userRepository, times(1)).findByEmail("test@example.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
}

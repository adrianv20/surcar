package com.surcar.main.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DTOValidationTest {

    @Autowired
    private Validator validator;

    @Test
    void testAuthRequestValidation_Valid() {
        // Arrange
        AuthRequest request = AuthRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        // Act
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(request);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testAuthRequestValidation_InvalidEmail() {
        // Arrange
        AuthRequest request = AuthRequest.builder()
                .email("not-an-email")
                .password("password123")
                .build();

        // Act
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(request);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("Email should be valid")));
    }

    @Test
    void testAuthRequestValidation_PasswordTooShort() {
        // Arrange
        AuthRequest request = AuthRequest.builder()
                .email("test@example.com")
                .password("123")
                .build();

        // Act
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(request);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("Password must be at least 6 characters")));
    }

    @Test
    void testUserRegistrationRequestValidation_Valid() {
        // Arrange
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("test@example.com")
                .password("SecurePass123!")
                .fullName("Test User")
                .phone("+1234567890")
                .role(com.surcar.main.entity.User.UserRole.SELLER)
                .build();

        // Act
        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testUserRegistrationRequestValidation_WeakPassword() {
        // Arrange
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("test@example.com")
                .password("weak")
                .fullName("Test User")
                .phone("+1234567890")
                .role(com.surcar.main.entity.User.UserRole.SELLER)
                .build();

        // Act
        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("Password must be at least 8 characters")));
    }

    @Test
    void testUserRegistrationRequestValidation_NoSpecialChar() {
        // Arrange
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("test@example.com")
                .password("NoSpecialChar123")  // Missing special character
                .fullName("Test User")
                .phone("+1234567890")
                .role(com.surcar.main.entity.User.UserRole.SELLER)
                .build();

        // Act
        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("uppercase, lowercase, digit and special character")));
    }

    @Test
    void testVehicleDTOValidation_Valid() {
        // Arrange
        VehicleDTO vehicle = VehicleDTO.builder()
                .brand("Toyota")
                .model("Camry")
                .year(2022)
                .vin("12345678901234567")
                .plate("ABC1234")
                .price(BigDecimal.valueOf(25000))
                .color("Silver")
                .kilometers(50000L)
                .description("Test vehicle")
                .build();

        // Act
        Set<ConstraintViolation<VehicleDTO>> violations = validator.validate(vehicle);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testVehicleDTOValidation_InvalidVIN() {
        // Arrange
        VehicleDTO vehicle = VehicleDTO.builder()
                .brand("Toyota")
                .model("Camry")
                .year(2022)
                .vin("short")  // VIN must be exactly 17 characters
                .plate("ABC1234")
                .price(BigDecimal.valueOf(25000))
                .color("Silver")
                .kilometers(50000L)
                .build();

        // Act
        Set<ConstraintViolation<VehicleDTO>> violations = validator.validate(vehicle);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("VIN must be 17 characters")));
    }

    @Test
    void testVehicleDTOValidation_NegativePrice() {
        // Arrange
        VehicleDTO vehicle = VehicleDTO.builder()
                .brand("Toyota")
                .model("Camry")
                .year(2022)
                .vin("12345678901234567")
                .plate("ABC1234")
                .price(BigDecimal.valueOf(-100))
                .color("Silver")
                .kilometers(50000L)
                .build();

        // Act
        Set<ConstraintViolation<VehicleDTO>> violations = validator.validate(vehicle);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("Price must be greater than 0")));
    }

    @Test
    void testVehicleDTOValidation_NegativeKilometers() {
        // Arrange
        VehicleDTO vehicle = VehicleDTO.builder()
                .brand("Toyota")
                .model("Camry")
                .year(2022)
                .vin("12345678901234567")
                .plate("ABC1234")
                .price(BigDecimal.valueOf(25000))
                .color("Silver")
                .kilometers(-100L)
                .build();

        // Act
        Set<ConstraintViolation<VehicleDTO>> violations = validator.validate(vehicle);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("Kilometers cannot be negative")));
    }

    @Test
    void testClientDTOValidation_Valid() {
        // Arrange
        ClientDTO client = ClientDTO.builder()
                .fullName("John Doe")
                .dni("12345678")
                .email("john@example.com")
                .phone("+1234567890")
                .address("123 Main St")
                .city("New York")
                .zipCode("10001")
                .notes("Test notes")
                .build();

        // Act
        Set<ConstraintViolation<ClientDTO>> violations = validator.validate(client);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testClientDTOValidation_InvalidZipCode() {
        // Arrange
        ClientDTO client = ClientDTO.builder()
                .fullName("John Doe")
                .dni("12345678")
                .email("john@example.com")
                .phone("+1234567890")
                .address("123 Main St")
                .city("New York")
                .zipCode("ABC")  // Must be 5-10 digits
                .build();

        // Act
        Set<ConstraintViolation<ClientDTO>> violations = validator.validate(client);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("Zip code must be 5-10 digits")));
    }

    @Test
    void testClientDTOValidation_ShortName() {
        // Arrange
        ClientDTO client = ClientDTO.builder()
                .fullName("Jo")  // Must be at least 3 characters
                .dni("12345678")
                .email("john@example.com")
                .phone("+1234567890")
                .city("New York")
                .zipCode("10001")
                .build();

        // Act
        Set<ConstraintViolation<ClientDTO>> violations = validator.validate(client);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("Full name must be between 3 and 100 characters")));
    }
}

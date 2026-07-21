package com.surcar.main.controller;

import com.surcar.main.dto.AuthRequest;
import com.surcar.main.dto.AuthResponse;
import com.surcar.main.dto.UserDTO;
import com.surcar.main.dto.UserRegistrationRequest;
import com.surcar.main.service.AuthService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest authRequest) {
        AuthResponse response = authService.login(authRequest);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserRegistrationRequest registrationRequest) {
        AuthResponse response = authService.register(registrationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser(@RequestHeader("Authorization") String authorizationHeader) {
        var token = authorizationHeader.substring(7);

        UserDTO response = authService.getCurrentUser(token);
        return ResponseEntity.ok(response);
    }
}

package com.surcar.main.service;

import com.surcar.main.dto.AuthRequest;
import com.surcar.main.dto.AuthResponse;
import com.surcar.main.dto.UserDTO;
import com.surcar.main.dto.UserRegistrationRequest;
import com.surcar.main.entity.User;
import com.surcar.main.exception.ValidationException;
import com.surcar.main.repository.UserRepository;
import com.surcar.main.security.JwtTokenProvider;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class AuthService {

        private final AuthenticationManager authenticationManager;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtTokenProvider tokenProvider;

        @Transactional
        public AuthResponse login(AuthRequest authRequest) {
                System.out.println("Attempting login for email: " + authRequest.getEmail());
                var authentication = authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                authRequest.getEmail(),
                                                authRequest.getPassword()));

                String token = tokenProvider.generateToken(authentication);
                var user = userRepository.findByEmailAndDeletedFalse(authRequest.getEmail())
                                .orElseThrow(() -> new ValidationException("Usuario no encontrado"));

                return AuthResponse.builder()
                                .token(token)
                                .type("Bearer")
                                .email(user.getEmail())
                                .fullName(user.getFullName())
                                .role(user.getRole().name())
                                .build();
        }

        @Transactional
        public AuthResponse register(UserRegistrationRequest registrationRequest) {
                // Validate if user already exists
                if (userRepository.findByEmail(registrationRequest.getEmail()).isPresent()) {
                        throw new ValidationException("Email already registered");
                }

                // Create new user
                User newUser = User.builder()
                                .email(registrationRequest.getEmail())
                                .password(passwordEncoder.encode(registrationRequest.getPassword()))
                                .fullName(registrationRequest.getFullName())
                                .phone(registrationRequest.getPhone())
                                .role(registrationRequest.getRole())
                                .build();
                newUser.setActive(true);
                newUser.setDeleted(false);

                userRepository.save(newUser);

                // Generate token for new user
                String token = tokenProvider.generateToken(newUser.getEmail());

                return AuthResponse.builder()
                                .token(token)
                                .type("Bearer")
                                .email(newUser.getEmail())
                                .fullName(newUser.getFullName())
                                .role(newUser.getRole().name())
                                .build();
        }

        @Transactional
        public UserDTO getCurrentUser(String token) {

                String email = tokenProvider.getEmailFromToken(token);
                var user = userRepository.findByEmailAndDeletedFalse(email)
                                .orElseThrow(() -> new ValidationException("Usuario no encontrado"));
                return UserDTO.builder()
                                .email(user.getEmail())
                                .fullName(user.getFullName())
                                .role(user.getRole())
                                .build();
        }

}

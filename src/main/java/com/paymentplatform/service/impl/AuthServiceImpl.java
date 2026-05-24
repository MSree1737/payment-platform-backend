package com.paymentplatform.service.impl;

import com.paymentplatform.dto.AuthResponse;
import com.paymentplatform.dto.LoginRequest;
import com.paymentplatform.dto.RegisterRequest;
import com.paymentplatform.enums.Role;
import com.paymentplatform.exception.DuplicateResourceException;
import com.paymentplatform.repository.UserRepository;
import com.paymentplatform.security.JwtService;
import com.paymentplatform.service.AuthService;

import com.paymentplatform.service.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final AuthenticationManager authenticationManager;
    private final WalletService walletService;

    @Override
    public AuthResponse register(RegisterRequest request) {

        log.info("Registration attempt for email: {}",
                request.getEmail());

        // CHECK DUPLICATE EMAIL
        if (userRepository.existsByEmail(request.getEmail())) {

            log.warn("Duplicate email registration attempt: {}",
                    request.getEmail());

            throw new DuplicateResourceException(
                    "Email already exists"
            );
        }

        // CREATE USER ENTITY
        var user = com.paymentplatform.entity.User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())

                // PASSWORD ENCRYPTION
                .password(passwordEncoder.encode(request.getPassword()))

                .role(Role.USER)
                .build();

        // SAVE USER
        var savedUser = userRepository.save(user);

        // CREATE WALLET
        walletService.createWallet(savedUser);

        log.info("User registered successfully with email: {}",
                savedUser.getEmail());

        // BUILD SPRING SECURITY USER
        UserDetails userDetails = User.builder()
                .username(savedUser.getEmail())
                .password(savedUser.getPassword())
                .roles(savedUser.getRole().name())
                .build();

        // GENERATE JWT TOKEN
        String jwtToken = jwtService.generateToken(userDetails);

        // RETURN RESPONSE
        return AuthResponse.builder()
                .token(jwtToken)
                .role(savedUser.getRole().name())
                .email(savedUser.getEmail())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        log.info("Login attempt for email: {}",
                request.getEmail());

        try {

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

        } catch (BadCredentialsException ex) {

            log.warn("Invalid login attempt for email: {}",
                    request.getEmail());

            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid email or password"
                        ));

        log.info("Login successful for email: {}",
                user.getEmail());

        UserDetails userDetails = User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();

        String jwtToken = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(jwtToken)
                .role(user.getRole().name())
                .email(user.getEmail())
                .build();
    }
}
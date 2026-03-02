package com.wms.service;

import com.wms.dto.AuthResponse;
import com.wms.dto.LoginRequest;
import com.wms.exception.NotFoundException;
import com.wms.model.AppUser;
import com.wms.model.UserRole;
import com.wms.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final GoogleTokenVerifierService googleTokenVerifierService;
    private final AppUserRepository appUserRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final Set<String> adminEmails;

    public AuthService(
            GoogleTokenVerifierService googleTokenVerifierService,
            AppUserRepository appUserRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.admin-emails:}") String adminEmails
    ) {
        this.googleTokenVerifierService = googleTokenVerifierService;
        this.appUserRepository = appUserRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.adminEmails = Arrays.stream(adminEmails.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
    }

    public AuthResponse loginWithGoogle(String idToken) {
        GoogleTokenVerifierService.GoogleUserInfo userInfo = googleTokenVerifierService.verify(idToken);
        String normalizedEmail = userInfo.email().trim().toLowerCase();
        UserRole roleForUser = resolveRole(normalizedEmail);

        AppUser user = appUserRepository.findByEmail(normalizedEmail)
                .map(existing -> {
                    existing.setName(userInfo.name());
                    existing.setPictureUrl(userInfo.pictureUrl());
                    existing.setProvider("google");
                    if (existing.getRole() == null) {
                        existing.setRole(roleForUser);
                    }
                    existing.setUpdatedBy(normalizedEmail);
                    return existing;
                })
                .orElseGet(() -> {
                    AppUser newUser = new AppUser();
                    newUser.setEmail(normalizedEmail);
                    newUser.setName(userInfo.name());
                    newUser.setPictureUrl(userInfo.pictureUrl());
                    newUser.setProvider("google");
                    newUser.setRole(roleForUser);
                    newUser.setCreatedBy(normalizedEmail);
                    newUser.setUpdatedBy(normalizedEmail);
                    return newUser;
                });

        AppUser savedUser = appUserRepository.save(user);
        String token = jwtService.generateToken(savedUser.getEmail());
        return new AuthResponse(token, savedUser.getName(), savedUser.getEmail(), savedUser.getRole().name());
    }

    public AuthResponse loginWithCredentials(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Invalid credentials"));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new NotFoundException("Invalid credentials");
        }

        if (user.getRole() != request.getRole()) {
            throw new IllegalArgumentException("Selected role does not match user role");
        }

        String token = jwtService.generateToken(user.getEmail());
        return new AuthResponse(token, user.getName(), user.getEmail(), user.getRole().name());
    }

    private UserRole resolveRole(String email) {
        return adminEmails.contains(email) ? UserRole.ADMIN : UserRole.STAFF;
    }
}

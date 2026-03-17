package com.rebook.rebookservice.rebookbackend.service;

import com.rebook.rebookservice.rebookbackend.auth.dto.AuthResponse;
import com.rebook.rebookservice.rebookbackend.auth.dto.AuthUserDto;
import com.rebook.rebookservice.rebookbackend.auth.dto.LoginRequest;
import com.rebook.rebookservice.rebookbackend.auth.dto.RegisterRequest;
import com.rebook.rebookservice.rebookbackend.auth.dto.UserProfileResponse;
import com.rebook.rebookservice.rebookbackend.domain.entity.AppUser;
import com.rebook.rebookservice.rebookbackend.repository.AppUserRepository;
import com.rebook.rebookservice.rebookbackend.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        if (appUserRepository.existsByUserId(request.userId())) {
            throw new IllegalArgumentException("User ID already exists.");
        }
        if (appUserRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists.");
        }

        AppUser user = new AppUser();
        user.setUserId(request.userId().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setMobile(normalize(request.mobile()));
        user.setCity(normalize(request.city()));
        user.setPincode(normalize(request.pincode()));

        AppUser saved = appUserRepository.save(user);
        String token = jwtService.generateToken(saved.getUserId(), saved.getId());

        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), toAuthUser(saved));
    }

    public AuthResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByUserId(request.userId().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials.");
        }

        String token = jwtService.generateToken(user.getUserId(), user.getId());
        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), toAuthUser(user));
    }

    public UserProfileResponse me(String userId) {
        AppUser user = appUserRepository.findByUserId(userId)
                .orElseThrow(() -> new BadCredentialsException("Invalid user session."));

        return new UserProfileResponse(
                user.getId(),
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getMobile(),
                user.getCity(),
                user.getPincode());
    }

    private AuthUserDto toAuthUser(AppUser user) {
        return new AuthUserDto(
                user.getId(),
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getMobile(),
                user.getCity(),
                user.getPincode());
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

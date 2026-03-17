package com.rebook.rebookservice.rebookbackend.controller;

import com.rebook.rebookservice.rebookbackend.auth.dto.UserProfileResponse;
import com.rebook.rebookservice.rebookbackend.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    public UserProfileResponse me(Authentication authentication) {
        return authService.me(authentication.getName());
    }
}

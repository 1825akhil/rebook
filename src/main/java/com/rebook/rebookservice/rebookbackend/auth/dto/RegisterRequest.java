package com.rebook.rebookservice.rebookbackend.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 4, max = 50) String userId,
        @NotBlank @Size(min = 6, max = 100) String password,
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 20) String mobile,
        @Size(max = 80) String city,
        @Pattern(regexp = "^$|^[0-9]{4,12}$", message = "Pincode must be 4 to 12 digits") String pincode) {
}

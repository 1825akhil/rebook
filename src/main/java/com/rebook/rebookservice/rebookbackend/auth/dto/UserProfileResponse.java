package com.rebook.rebookservice.rebookbackend.auth.dto;

public record UserProfileResponse(
        Long id,
        String userId,
        String name,
        String email,
        String mobile,
        String city,
        String pincode) {
}

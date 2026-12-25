package com.pradolabs.latencylab.model.dto.responses;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        String bio,
        String profilePictureUrl
) {
}

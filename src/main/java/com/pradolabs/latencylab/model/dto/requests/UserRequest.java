package com.pradolabs.latencylab.model.dto.requests;

public record UserRequest(
        String username,
        String email,
        String bio,
        String profilePictureUrl
) {
}

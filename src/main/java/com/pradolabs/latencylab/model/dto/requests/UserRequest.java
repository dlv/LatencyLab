package com.pradolabs.latencylab.model.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank
        @Size(max = 50)
        String username,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @Size(max = 2000)
        String bio,

        @Size(max = 2048)
        String profilePictureUrl
) {
}

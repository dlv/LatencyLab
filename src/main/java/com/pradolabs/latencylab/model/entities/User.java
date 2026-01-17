package com.pradolabs.latencylab.model.entities;

import com.pradolabs.latencylab.model.dto.requests.UserRequest;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public record User(
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        Long id,
        String username,
        String email,
        @Column(columnDefinition = "TEXT")
        String bio,
        String profilePictureUrl,
        LocalDateTime createAt,
        LocalDateTime updateAt
) {

    public static User create(UserRequest request) {
        return new User(
                null,
                request.username(),
                request.email(),
                request.bio(),
                request.profilePictureUrl(),
                LocalDateTime.now(),
                null
        );
    }
}

package com.pradolabs.latencylab.model.entities;

import com.pradolabs.latencylab.model.dto.requests.UserRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String email;
    @Column(columnDefinition = "TEXT")
    private String bio;
    private String profilePictureUrl;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;

    protected User() {
        // Exigido pelo Hibernate.
    }

    public User(
            Long id,
            String username,
            String email,
            String bio,
            String profilePictureUrl,
            LocalDateTime createAt,
            LocalDateTime updateAt
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.bio = bio;
        this.profilePictureUrl = profilePictureUrl;
        this.createAt = createAt;
        this.updateAt = updateAt;
    }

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

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getBio() {
        return bio;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public LocalDateTime getCreateAt() {
        return createAt;
    }

    public LocalDateTime getUpdateAt() {
        return updateAt;
    }
}

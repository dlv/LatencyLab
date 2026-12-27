package com.pradolabs.latencylab.service;

import com.pradolabs.latencylab.exception.UserNotFoundException;
import com.pradolabs.latencylab.model.dto.requests.UserRequest;
import com.pradolabs.latencylab.model.dto.responses.UserProfileResponse;
import com.pradolabs.latencylab.model.dto.responses.UserResponse;
import com.pradolabs.latencylab.model.entities.User;
import com.pradolabs.latencylab.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Page<UserResponse> findAll(int page, int size) {
        return userRepository.findAll(pageable(page, size))
                .map(user -> new UserResponse(user.getUsername(), user.getEmail()));
    }

    public Page<UserResponse> findAllSummaries(int page, int size) {
        return userRepository.findAllSummaries(pageable(page, size))
                .map(summary -> new UserResponse(summary.username(), summary.email()));
    }

    @Transactional
    public UserProfileResponse create(UserRequest request) {
        User user = userRepository.save(User.create(request));
        return toProfile(user);
    }

    public UserProfileResponse findProfile(Long id) {
        if (id == null || id <= 0) {
            throw new UserNotFoundException(id);
        }
        return userRepository.findById(id)
                .map(this::toProfile)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private UserProfileResponse toProfile(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getBio(),
                user.getProfilePictureUrl());
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }
}

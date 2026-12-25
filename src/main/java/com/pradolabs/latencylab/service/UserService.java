package com.pradolabs.latencylab.service;

import com.pradolabs.latencylab.exception.UserNotFoundException;
import com.pradolabs.latencylab.model.dto.responses.UserProfileResponse;
import com.pradolabs.latencylab.model.dto.responses.UserResponse;
import com.pradolabs.latencylab.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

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

    public UserProfileResponse findProfile(Long id) {
        if (id == null || id <= 0) {
            throw new UserNotFoundException(id);
        }
        return userRepository.findById(id)
                .map(user -> new UserProfileResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getBio(),
                        user.getProfilePictureUrl()))
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }
}

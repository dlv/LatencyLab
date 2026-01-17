package com.pradolabs.latencylab.service;

import com.pradolabs.latencylab.model.dto.UserSummary;
import com.pradolabs.latencylab.model.dto.responses.UserResponse;
import com.pradolabs.latencylab.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(user -> new UserResponse(user.username(), user.email()))
                .collect(Collectors.toList());
    }

    public List<UserSummary> findAllSummaries() {
        return userRepository.findAllSummaries();
    }
}

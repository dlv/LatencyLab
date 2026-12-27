package com.pradolabs.latencylab.controller;

import com.pradolabs.latencylab.model.dto.requests.UserRequest;
import com.pradolabs.latencylab.model.dto.responses.UserProfileResponse;
import com.pradolabs.latencylab.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Cadastra um usuário")
    @PostMapping
    public ResponseEntity<UserProfileResponse> createUser(@Valid @RequestBody UserRequest request) {
        UserProfileResponse created = userService.create(request);
        URI location = URI.create("/api/v1/users/" + created.id() + "/profile");
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Obtém o perfil de um usuário")
    @GetMapping("/{id}/profile")
    public UserProfileResponse getUserProfile(@PathVariable("id") Long id) {
        return userService.findProfile(id);
    }
}

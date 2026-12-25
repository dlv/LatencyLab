package com.pradolabs.latencylab.controller;

import com.pradolabs.latencylab.model.dto.responses.UserProfileResponse;
import com.pradolabs.latencylab.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Obtém o perfil de um usuário")
    @GetMapping("/{id}/profile")
    public UserProfileResponse getUserProfile(@PathVariable("id") Long id) {
        return userService.findProfile(id);
    }
}

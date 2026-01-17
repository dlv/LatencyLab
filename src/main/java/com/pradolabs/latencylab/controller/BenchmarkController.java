package com.pradolabs.latencylab.controller;

import com.pradolabs.latencylab.model.dto.UserSummary;
import com.pradolabs.latencylab.model.dto.responses.UserResponse;
import com.pradolabs.latencylab.repository.UserRepository;
import com.pradolabs.latencylab.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/benchmark")
public class BenchmarkController {

    private static final Logger logger = LoggerFactory.getLogger(BenchmarkController.class);
    private final UserService userService;

    public BenchmarkController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/slow")
    public List<UserResponse> getSlowUsers() {
        long startTime = System.currentTimeMillis();

        var response = userService.findAll();

        long endTime = System.currentTimeMillis();
        logger.info("SlowUsers fetch took: {}ms", endTime - startTime);

        return response;
    }

    @GetMapping("/fast")
    public List<UserSummary> getFastUsers() {
        long startTime = System.currentTimeMillis();
        var response = userService.findAllSummaries();

        long endTime = System.currentTimeMillis();
        logger.info("FastUsers fetch took: {}ms", endTime - startTime);

        return response;
    }
}

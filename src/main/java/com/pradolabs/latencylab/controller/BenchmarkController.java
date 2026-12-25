package com.pradolabs.latencylab.controller;

import com.pradolabs.latencylab.model.dto.responses.PageResponse;
import com.pradolabs.latencylab.model.dto.responses.UserResponse;
import com.pradolabs.latencylab.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/benchmarks/users")
@Profile("!prod")
public class BenchmarkController {

    private static final Logger logger = LoggerFactory.getLogger(BenchmarkController.class);
    private static final String FULL_PATH = "/api/v1/benchmarks/users/full";
    private static final String SUMMARY_PATH = "/api/v1/benchmarks/users/summary";

    private final UserService userService;

    public BenchmarkController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Lista usuários carregando a entidade JPA completa antes de mapear")
    @GetMapping("/full")
    public PageResponse<UserResponse> getFullUsers(
            @Parameter(description = "Página solicitada, começando em 0")
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Tamanho da página, entre 1 e 100")
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        long startTime = System.currentTimeMillis();

        var response = userService.findAll(page, size);

        long endTime = System.currentTimeMillis();
        logger.info("FullUsers fetch took: {}ms", endTime - startTime);

        return PageResponse.from(response, FULL_PATH);
    }

    @Operation(summary = "Lista usuários usando projeção JPQL de username e email")
    @GetMapping("/summary")
    public PageResponse<UserResponse> getSummaryUsers(
            @Parameter(description = "Página solicitada, começando em 0")
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Tamanho da página, entre 1 e 100")
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        long startTime = System.currentTimeMillis();

        var response = userService.findAllSummaries(page, size);

        long endTime = System.currentTimeMillis();
        logger.info("SummaryUsers fetch took: {}ms", endTime - startTime);

        return PageResponse.from(response, SUMMARY_PATH);
    }
}

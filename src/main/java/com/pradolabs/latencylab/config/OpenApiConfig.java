package com.pradolabs.latencylab.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI latencyLabOpenApi() {
        return new OpenAPI().info(new Info()
                .title("LatencyLab API")
                .version("v1")
                .description("API experimental para comparar consultas JPA completas com projeções."));
    }
}

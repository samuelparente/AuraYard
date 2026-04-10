package com.aurayard.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI auraYardOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AuraYard API")
                        .description("Yard Management System for Containers")
                        .version("v1.0.0"));
    }
}
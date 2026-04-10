package com.aurayard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for creating a container.
 * This defines the schema shown in the Swagger UI and the contract with the frontend.
 */
@Schema(description = "Request object to allocate a new container in the yard")
public record ContainerRequest(

        @Schema(description = "Unique identifier for the container", example = "CONT-001")
        String id,

        @Schema(description = "Horizontal coordinate (Width index) in the yard grid", example = "5")
        int x,

        @Schema(description = "Depth coordinate (Length index) in the yard grid", example = "10")
        int y,

        @Schema(description = "Vertical level (Stack height). 0 is the ground level.", example = "0")
        int z,

        @Schema(description = "Planned departure date and time in ISO 8601 format", example = "2026-12-31T23:59:59")
        LocalDateTime exitDate
) {}
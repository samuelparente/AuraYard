package com.aurayard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Data Transfer Object for moving an existing container to new coordinates.
 * Defines the target destination in the yard grid.
 */
@Schema(description = "Request object to update the location of an existing container")
public record MoveRequest(

        @Schema(description = "Target horizontal coordinate (Width index)", example = "15")
        int newX,

        @Schema(description = "Target depth coordinate (Length index)", example = "20")
        int newY,

        @Schema(description = "Target vertical level (Stack height). Must respect gravity rules.", example = "1")
        int newZ
) {}
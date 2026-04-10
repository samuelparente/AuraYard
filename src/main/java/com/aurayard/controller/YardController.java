package com.aurayard.controller;

import com.aurayard.dto.ContainerRequest;
import com.aurayard.dto.MoveRequest;
import com.aurayard.model.Container;
import com.aurayard.model.MovementLog;
import com.aurayard.service.YardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST Controller for AuraYard logistics operations.
 * Manages allocation, movement, checkout, and audit history.
 */
@RestController
@RequestMapping("/api/v1/yard")
@Tag(name = "Yard Operations", description = "Endpoints for managing container lifecycle and yard logistics")
@SecurityRequirement(name = "bearerAuth")
public class YardController {

    private final YardService yardService;

    public YardController(YardService yardService) {
        this.yardService = yardService;
    }

    @Operation(
            summary = "Allocate a new container",
            description = "Places a new container in the yard. Validates boundaries, slot availability, gravity rules, and LIFO exit dates."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Container successfully allocated"),
            @ApiResponse(responseCode = "400", description = "Validation error (Gravity, Boundaries, or Occupancy)")
    })
    @PostMapping("/allocate")
    public ResponseEntity<Container> allocate(@RequestBody ContainerRequest request) {
        return ResponseEntity.ok(yardService.allocate(request));
    }

    @Operation(
            summary = "Move an existing container",
            description = "Moves a container to a new location. IMPORTANT: The container must not be blocked by others on top."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Container successfully moved"),
            @ApiResponse(responseCode = "400", description = "Move error (Container is blocked or invalid destination)")
    })
    @PutMapping("/move/{id}")
    public ResponseEntity<Container> move(
            @Parameter(description = "Unique ID of the container", example = "CONT-001")
            @PathVariable String id,
            @RequestBody MoveRequest request) {
        return ResponseEntity.ok(yardService.moveContainer(id, request));
    }

    @Operation(
            summary = "Get container movement history",
            description = "Returns a detailed audit trail of every action performed on this container (Allocation, Moves, Checkout)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "History retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Container not found")
    })
    @GetMapping("/{id}/history")
    public ResponseEntity<List<MovementLog>> getHistory(
            @Parameter(description = "Unique ID of the container", example = "CONT-001")
            @PathVariable String id) {
        return ResponseEntity.ok(yardService.getContainerHistory(id));
    }

    @Operation(
            summary = "Get reshuffle cost",
            description = "Calculates the total financial cost to retrieve a container, including all blocking containers above it."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cost calculated successfully"),
            @ApiResponse(responseCode = "400", description = "Container not found or business logic error")
    })
    @GetMapping("/cost/{id}")
    public ResponseEntity<Double> getCost(
            @Parameter(description = "Unique ID of the container", example = "CONT-001")
            @PathVariable String id) {
        return ResponseEntity.ok(yardService.calculateTotalReshuffleCost(id));
    }

    @Operation(
            summary = "List all active containers",
            description = "Returns a snapshot of every container currently stored in the yard. Useful for map rendering."
    )
    @GetMapping("/containers")
    public ResponseEntity<List<Container>> getAll() {
        return ResponseEntity.ok(yardService.getAllContainers());
    }

    @Operation(
            summary = "Checkout (Load) a container",
            description = "Marks a container as departed (Soft Delete). It can only be done if no other containers are on top."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Container successfully checked out"),
            @ApiResponse(responseCode = "400", description = "Checkout error (Blocked or already departed)")
    })
    @PostMapping("/checkout/{id}")
    public ResponseEntity<Container> checkout(@PathVariable String id) {
        return ResponseEntity.ok(yardService.checkout(id));
    }
}

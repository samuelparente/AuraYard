package com.aurayard.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movement_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Schema(description = "Audit log entry for container lifecycle events")
public class MovementLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "container_id", nullable = false)
    private Container container;

    @Schema(description = "Action performed: ALLOCATION, MOVE, or CHECKOUT", example = "CHECKOUT")
    private String activityType;

    // Origin coordinates
    private Integer fromX;
    private Integer fromY;
    private Integer fromZ;

    // Destination coordinates (null for CHECKOUT)
    private Integer toX;
    private Integer toY;
    private Integer toZ;

    private Double movementCost;
    private LocalDateTime eventDate;
}
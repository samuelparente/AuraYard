package com.aurayard.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity // This tells Spring: "Create a table in PostgreSQL for this class"
@Table(name = "containers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Container {

    @Id // Primary Key
    private String id; // Container ID (e.g., MSKU1234567)

    private int posX; // Column
    private int posY; // Row
    private int posZ; // Level in the stack (0 is ground)

    private LocalDateTime exitDate; // When it's supposed to leave
    private int moveCount; // How many times it was moved (Cost tracker)

    // When it leaved
    private LocalDateTime departureDate;

    // Standard business rule: 1 move = 1 EUR
    public double getAccumulatedCost() {
        return this.moveCount * 1.0;
    }

    // Is the container still in yard?
    public boolean isActive() {
        return departureDate == null;
    }
}
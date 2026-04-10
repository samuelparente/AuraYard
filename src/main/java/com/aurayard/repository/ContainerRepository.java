package com.aurayard.repository;

import com.aurayard.model.Container;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

/**
 * Repository interface for Container entity.
 * Handles database operations with built-in support for active containers (Soft Delete).
 */
@Repository
public interface ContainerRepository extends JpaRepository<Container, String> {

    /**
     * Finds an active container at a specific 3D coordinate.
     * Used for occupancy checks and gravity validation.
     */
    Optional<Container> findByPosXAndPosYAndPosZAndDepartureDateIsNull(int x, int y, int z);

    /**
     * Finds all active containers in a specific stack (X, Y) ordered from ground to top.
     * Used to check for blockers above a container.
     */
    List<Container> findAllByPosXAndPosYAndDepartureDateIsNullOrderByPosZAsc(int x, int y);

    /**
     * Retrieves all containers currently present in the yard.
     * Filters out containers that have already departed (soft deleted).
     */
    List<Container> findAllByDepartureDateIsNull();
}
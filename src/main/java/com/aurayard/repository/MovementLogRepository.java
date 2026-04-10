package com.aurayard.repository;

import com.aurayard.model.MovementLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovementLogRepository extends JpaRepository<MovementLog, Long> {

    /**
     * Finds the full history of a container, sorted by the most recent event first.
     */
    List<MovementLog> findAllByContainerIdOrderByEventDateDesc(String containerId);
}
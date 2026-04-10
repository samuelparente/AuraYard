package com.aurayard.service;

import com.aurayard.config.YardConfig;
import com.aurayard.dto.ContainerRequest;
import com.aurayard.dto.MoveRequest;
import com.aurayard.model.Container;
import com.aurayard.model.MovementLog;
import com.aurayard.repository.ContainerRepository;
import com.aurayard.repository.MovementLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * YardService manages the core logistics of the AuraYard system.
 * Now includes full audit trail capabilities.
 */
@Service
public class YardService {

    private final ContainerRepository repository;
    private final MovementLogRepository logRepository;
    private final YardConfig yardConfig;

    public YardService(ContainerRepository repository, MovementLogRepository logRepository, YardConfig yardConfig) {
        this.repository = repository;
        this.logRepository = logRepository;
        this.yardConfig = yardConfig;
    }

    /**
     * Allocates a brand new container and logs the event.
     */
    @Transactional
    public Container allocate(ContainerRequest request) {
        if (repository.existsById(request.id())) {
            throw new RuntimeException("Allocation Error: Container " + request.id() + " already exists.");
        }

        Container container = Container.builder()
                .id(request.id())
                .posX(request.x())
                .posY(request.y())
                .posZ(request.z())
                .exitDate(request.exitDate())
                .moveCount(0)
                .build();

        validatePhysicalRules(container);
        Container saved = repository.save(container);

        // Audit Log: ALLOCATION
        saveLog(saved, "ALLOCATION", null, null, null, saved.getPosX(), saved.getPosY(), saved.getPosZ(), 0.0);

        return saved;
    }

    /**
     * Moves a container and logs coordinates change and cost.
     */
    @Transactional
    public Container moveContainer(String id, MoveRequest request) {
        Container container = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Move Error: Container not found."));

        if (container.getDepartureDate() != null) {
            throw new RuntimeException("Move Error: Cannot move a container that has already departed.");
        }

        // Store old state for logging
        int oldX = container.getPosX();
        int oldY = container.getPosY();
        int oldZ = container.getPosZ();

        // Check if blocked
        boolean isBlocked = repository.findAllByPosXAndPosYAndDepartureDateIsNullOrderByPosZAsc(oldX, oldY)
                .stream()
                .anyMatch(c -> c.getPosZ() > oldZ);

        if (isBlocked) {
            throw new RuntimeException("Move Error: Container " + id + " is blocked by others on top!");
        }

        container.setPosX(request.newX());
        container.setPosY(request.newY());
        container.setPosZ(request.newZ());
        container.setMoveCount(container.getMoveCount() + 1);

        validatePhysicalRules(container);
        Container saved = repository.save(container);

        // Audit Log: MOVE
        saveLog(saved, "MOVE", oldX, oldY, oldZ, saved.getPosX(), saved.getPosY(), saved.getPosZ(), yardConfig.getMoveCost());

        return saved;
    }

    /**
     * Performs a soft delete (checkout) and logs the final departure.
     */
    @Transactional
    public Container checkout(String id) {
        Container container = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Checkout Error: Container not found."));

        if (container.getDepartureDate() != null) {
            throw new RuntimeException("Checkout Error: Container has already departed.");
        }

        boolean isBlocked = repository.findAllByPosXAndPosYAndDepartureDateIsNullOrderByPosZAsc(
                        container.getPosX(), container.getPosY())
                .stream()
                .anyMatch(c -> c.getPosZ() > container.getPosZ());

        if (isBlocked) {
            throw new RuntimeException("Checkout Error: Level is blocked. Move top containers first!");
        }

        container.setDepartureDate(LocalDateTime.now());
        Container saved = repository.save(container);

        // Audit Log: CHECKOUT
        saveLog(saved, "CHECKOUT", saved.getPosX(), saved.getPosY(), saved.getPosZ(), null, null, null, 0.0);

        return saved;
    }

    /**
     * Persists a movement log entry in the database.
     */
    private void saveLog(Container c, String type, Integer fX, Integer fY, Integer fZ, Integer tX, Integer tY, Integer tZ, Double cost) {
        MovementLog log = MovementLog.builder()
                .container(c)
                .activityType(type)
                .fromX(fX).fromY(fY).fromZ(fZ)
                .toX(tX).toY(tY).toZ(tZ)
                .movementCost(cost)
                .eventDate(LocalDateTime.now())
                .build();
        logRepository.save(log);
    }

    /**
     * Retrieves the full audit history for a specific container.
     */
    public List<MovementLog> getContainerHistory(String id) {
        return logRepository.findAllByContainerIdOrderByEventDateDesc(id);
    }

    public double calculateTotalReshuffleCost(String containerId) {
        Container target = repository.findById(containerId)
                .orElseThrow(() -> new RuntimeException("Container not found."));

        if (target.getDepartureDate() != null) return 0.0;

        List<Container> stack = repository.findAllByPosXAndPosYAndDepartureDateIsNullOrderByPosZAsc(
                target.getPosX(), target.getPosY());

        long containersToMove = stack.stream()
                .filter(c -> c.getPosZ() >= target.getPosZ())
                .count();

        return containersToMove * yardConfig.getMoveCost();
    }

    public List<Container> getAllContainers() {
        return repository.findAllByDepartureDateIsNull();
    }

    private void validatePhysicalRules(Container c) {
        if (c.getPosX() < 0 || c.getPosX() >= yardConfig.getMaxX() ||
                c.getPosY() < 0 || c.getPosY() >= yardConfig.getMaxY() ||
                c.getPosZ() < 0 || c.getPosZ() >= yardConfig.getMaxZ()) {
            throw new RuntimeException("Boundary Error: Coordinates out of yard limits.");
        }

        repository.findByPosXAndPosYAndPosZAndDepartureDateIsNull(c.getPosX(), c.getPosY(), c.getPosZ())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(c.getId())) {
                        throw new RuntimeException("Occupancy Error: Slot is occupied.");
                    }
                });

        if (c.getPosZ() > 0) {
            Container below = repository.findByPosXAndPosYAndPosZAndDepartureDateIsNull(
                    c.getPosX(), c.getPosY(), c.getPosZ() - 1
            ).orElseThrow(() -> new RuntimeException("Gravity Error: Lower level is empty."));

            if (c.getExitDate().isAfter(below.getExitDate())) {
                throw new RuntimeException("Logistics Error: Top container must depart before the bottom one.");
            }
        }
    }
}
package com.aurayard.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Endpoint simples para verificar se o backend está vivo.
 */
@RestController
public class HealthController {

    /**
     * Responde na raiz "/" com um JSON simples.
     */
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> isAlive() {
        return ResponseEntity.ok(Map.of(
                "ok", true,
                "service", "AuraYard Backend",
                "timestamp", Instant.now().toString()
        ));
    }
}
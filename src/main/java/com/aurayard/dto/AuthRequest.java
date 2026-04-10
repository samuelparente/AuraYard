package com.aurayard.dto;

public record AuthRequest(
        String username,
        String password
) {
}

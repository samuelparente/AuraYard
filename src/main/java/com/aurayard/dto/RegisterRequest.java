package com.aurayard.dto;

import com.aurayard.model.Role;

public record RegisterRequest(
        String username,
        String password,
        Role role
) {
}

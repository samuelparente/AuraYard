package com.aurayard.model;

/**
 * Defines the access levels available in the system.
 * ADMIN: Full access to all operations.
 * OPERATOR: Limited access (e.g., cannot delete or manage users).
 */
public enum Role {
    ADMIN, OPERATOR
}
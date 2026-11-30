package com.devtrack.user.api;

/**
 * Read-only view of a user, shared with every module.
 *
 * <p>{@code role} is one of {@code ADMIN}, {@code PROJECT_MANAGER},
 * {@code DEVELOPER} or {@code VIEWER}.
 */
public record UserDto(Long id, String fullName, String email, String role, boolean active) {

    public static final String ADMIN = "ADMIN";
    public static final String PROJECT_MANAGER = "PROJECT_MANAGER";
    public static final String DEVELOPER = "DEVELOPER";
    public static final String VIEWER = "VIEWER";
}

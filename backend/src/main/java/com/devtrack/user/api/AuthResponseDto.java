package com.devtrack.user.api;

/**
 * Authentication response containing the issued token and authenticated user summary.
 */
public record AuthResponseDto(
        String accessToken,
        String tokenType,
        UserDto user
) {
    public AuthResponseDto(String accessToken, UserDto user) {
        this(accessToken, "Bearer", user);
    }
}


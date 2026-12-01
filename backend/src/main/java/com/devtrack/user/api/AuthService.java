package com.devtrack.user.api;

/**
 * Public contract for user registration, authentication, and session termination.
 */
public interface AuthService {

    AuthResponseDto register(RegisterRequestDto request);

    AuthResponseDto login(LoginRequestDto request);

    void logout(String token);
}


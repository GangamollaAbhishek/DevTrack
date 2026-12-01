package com.devtrack.user.api;

import java.util.Optional;

/**
 * Public contract for resolving the currently authenticated user in the active request context.
 */
public interface CurrentUserProvider {

    Optional<UserDto> getCurrentUser();

    Long getCurrentUserId();

    boolean isAuthenticated();
}


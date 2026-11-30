package com.devtrack.user.api;

import java.util.List;
import java.util.Optional;

/**
 * Public contract of the User module. Other modules depend on this
 * interface only, never on the User module's internals.
 */
public interface UserService {

    Optional<UserDto> findById(Long id);

    /** All users, active and inactive. */
    List<UserDto> findAll();

    /**
     * Backs the user-picker AJAX call: active users whose name or e-mail
     * contains {@code query} (case-insensitive), at most 10 items.
     * A blank query returns the first 10 active users.
     */
    List<UserDto> search(String query);
}

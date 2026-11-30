package com.devtrack.user.stub;

import com.devtrack.user.api.UserDto;
import com.devtrack.user.api.UserService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * In-memory {@link UserService} for the {@code mock} profile.
 * Four users, one per role. Never active in production.
 */
@Service
@Profile("mock")
public class StubUserService implements UserService {

    private static final int SEARCH_LIMIT = 10;

    private final List<UserDto> users = List.of(
            new UserDto(1L, "Asha Rao",   "asha@devtrack.test",   UserDto.ADMIN,           true),
            new UserDto(2L, "Ravi Kumar", "ravi@devtrack.test",   UserDto.PROJECT_MANAGER, true),
            new UserDto(3L, "Sneha Iyer", "sneha@devtrack.test",  UserDto.DEVELOPER,       true),
            new UserDto(4L, "Vikram Das", "vikram@devtrack.test", UserDto.VIEWER,          true));

    @Override
    public Optional<UserDto> findById(Long id) {
        return users.stream().filter(u -> u.id().equals(id)).findFirst();
    }

    @Override
    public List<UserDto> findAll() {
        return users;
    }

    @Override
    public List<UserDto> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return users.stream()
                .filter(UserDto::active)
                .filter(u -> q.isEmpty()
                        || u.fullName().toLowerCase(Locale.ROOT).contains(q)
                        || u.email().toLowerCase(Locale.ROOT).contains(q))
                .limit(SEARCH_LIMIT)
                .toList();
    }
}

package com.devtrack.user.service;

import com.devtrack.auth.entity.Role;
import com.devtrack.user.api.UserDto;
import com.devtrack.user.api.UserService;
import com.devtrack.user.entity.User;
import com.devtrack.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA-backed implementation of {@link UserService} for non-mock profiles.
 */
@Service
@Profile("!mock")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private static final int SEARCH_LIMIT = 10;

    private final UserRepository userRepository;

    @Override
    public Optional<UserDto> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return userRepository.findById(id).map(this::toDto);
    }

    @Override
    public List<UserDto> findAll() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<UserDto> search(String query) {
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.isEmpty()) {
            return userRepository.findAll(PageRequest.of(0, SEARCH_LIMIT)).stream()
                    .filter(User::isActive)
                    .map(this::toDto)
                    .toList();
        }
        return userRepository
                .findTop10ByActiveTrueAndFullNameContainingIgnoreCaseOrActiveTrueAndEmailContainingIgnoreCase(
                        trimmed, trimmed)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private UserDto toDto(User user) {
        String primaryRole = user.getRoles().stream()
                .map(Role::getName)
                .findFirst()
                .orElse(UserDto.VIEWER);
        return new UserDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                primaryRole,
                user.isActive()
        );
    }
}


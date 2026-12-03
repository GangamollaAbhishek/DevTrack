package com.devtrack.project.stub;

import com.devtrack.common.exception.BadRequestException;
import com.devtrack.common.exception.ConflictException;
import com.devtrack.common.exception.ResourceNotFoundException;
import com.devtrack.issue.api.ProjectSearchCriteria;
import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectService;
import com.devtrack.project.api.ProjectStatus;
import com.devtrack.user.api.UserDto;
import com.devtrack.user.api.UserService;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory {@link ProjectService} for the {@code mock} profile.
 *
 * <p>Starts with three projects (the last one is archived). Projects created
 * or edited through the pages are kept in memory until the app restarts.
 */
@Service
@Profile("mock")
public class StubProjectService implements ProjectService {

    private static final int MAX_PAGE_SIZE = 50;

    private final UserService userService;
    private final ConcurrentNavigableMap<Long, ProjectDto> projects = new ConcurrentSkipListMap<>();
    private final AtomicLong nextId = new AtomicLong(4);

    public StubProjectService(UserService userService) {
        this.userService = userService;
        seed();
    }

    @Override
    public Optional<ProjectDto> findById(Long id) {
        return Optional.ofNullable(projects.get(id));
    }

    @Override
    public Optional<ProjectDto> findByKey(String key) {
        return projects.values().stream()
                .filter(p -> p.key().equalsIgnoreCase(key))
                .findFirst();
    }

    @Override
    public List<ProjectDto> findAll() {
        return List.copyOf(projects.values());
    }

    @Override
    public Page<ProjectDto> search(ProjectSearchCriteria criteria, int page, int size) {
        String query = criteria == null || criteria.query() == null
                ? "" : criteria.query().trim().toLowerCase(Locale.ROOT);
        ProjectStatus status = criteria == null ? null : criteria.status();

        List<ProjectDto> matches = projects.values().stream()
                .filter(p -> status == null || p.status() == status)
                .filter(p -> query.isEmpty()
                        || p.key().toLowerCase(Locale.ROOT).contains(query)
                        || p.name().toLowerCase(Locale.ROOT).contains(query))
                .sorted(Comparator.comparing(ProjectDto::key))
                .toList();

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int from = (int) Math.min((long) safePage * safeSize, matches.size());
        int to = Math.min(from + safeSize, matches.size());

        return new PageImpl<>(List.copyOf(matches.subList(from, to)),
                PageRequest.of(safePage, safeSize), matches.size());
    }

    @Override
    public synchronized ProjectDto create(String key, String name, String description, Long ownerId) {
        if (findByKey(key).isPresent()) {
            throw new ConflictException(
                    "Project key '" + key + "' already exists. Please choose a different key.");
        }
        requireEligibleOwner(ownerId);
        long id = nextId.getAndIncrement();
        ProjectDto created = new ProjectDto(id, key, name, description, ownerId, ProjectStatus.ACTIVE);
        projects.put(id, created);
        return created;
    }

    @Override
    public synchronized ProjectDto update(Long id, String name, String description, Long ownerId) {
        ProjectDto current = projects.get(id);
        if (current == null) {
            throw new ResourceNotFoundException("Project not found: " + id);
        }
        if (current.isArchived()) {
            throw new ConflictException(
                    "Project " + current.key() + " is archived and cannot be edited.");
        }
        requireEligibleOwner(ownerId);
        ProjectDto updated = new ProjectDto(id, current.key(), name, description, ownerId, current.status());
        projects.put(id, updated);
        return updated;
    }

    @Override
    public List<UserDto> ownerChoices() {
        return userService.findAll().stream()
                .filter(UserDto::active)
                .filter(u -> UserDto.ADMIN.equals(u.role()) || UserDto.PROJECT_MANAGER.equals(u.role()))
                .toList();
    }

    private void requireEligibleOwner(Long ownerId) {
        boolean eligible = ownerChoices().stream().anyMatch(u -> u.id().equals(ownerId));
        if (!eligible) {
            throw new BadRequestException("Owner must be an active Project Manager or Admin.");
        }
    }

    private void seed() {
        add(new ProjectDto(1L, "DT", "DevTrack Core",
                "Main DevTrack application: auth, users, projects and issues.",
                2L, ProjectStatus.ACTIVE));
        add(new ProjectDto(2L, "WEB", "Customer Web Portal",
                "Public-facing portal with landing pages and dashboards.",
                2L, ProjectStatus.ACTIVE));
        add(new ProjectDto(3L, "OPS", "Legacy Ops Tools",
                "Old operations scripts. Archived, so read-only.",
                1L, ProjectStatus.ARCHIVED));
    }

    private void add(ProjectDto project) {
        projects.put(project.id(), project);
    }
}

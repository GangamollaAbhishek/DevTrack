package com.devtrack.sprint.service;

import com.devtrack.common.exception.ResourceNotFoundException;
import com.devtrack.sprint.api.SprintDto;
import com.devtrack.sprint.api.SprintFormDto;
import com.devtrack.sprint.api.SprintService;
import com.devtrack.sprint.api.SprintStatus;
import com.devtrack.sprint.api.SprintSummaryDto;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Sample-data implementation of {@link SprintService}.
 */
@Service
@Profile("!mock")
public class SprintServiceImpl implements SprintService {

    private final Map<Long, SprintDto> sprints = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(3L);

    public SprintServiceImpl() {
        sprints.put(1L, new SprintDto(1L, 1L, "Sprint 1", "Identity and project setup",
                SprintStatus.COMPLETED, LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 29)));
        sprints.put(2L, new SprintDto(2L, 1L, "Sprint 2", "Issue tracking and Kanban board",
                SprintStatus.ACTIVE, LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 13)));
        sprints.put(3L, new SprintDto(3L, 1L, "Sprint 3", "Notifications and reporting",
                SprintStatus.PLANNED, LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 27)));
    }

    @Override
    public Optional<SprintDto> findById(Long id) {
        return Optional.ofNullable(sprints.get(id));
    }

    @Override
    public List<SprintDto> findByProject(Long projectId) {
        return sprints.values().stream()
                .filter(s -> s.projectId().equals(projectId))
                .sorted(Comparator.comparing(SprintDto::id))
                .toList();
    }

    @Override
    public Optional<SprintDto> findActiveByProject(Long projectId) {
        return sprints.values().stream()
                .filter(s -> s.projectId().equals(projectId) && s.status() == SprintStatus.ACTIVE)
                .findFirst();
    }

    @Override
    public SprintDto create(Long projectId, SprintFormDto form) {
        long id = idSequence.incrementAndGet();
        SprintDto created = new SprintDto(
                id, projectId, form.name(), form.goal(), SprintStatus.PLANNED, form.startDate(), form.endDate());
        sprints.put(id, created);
        return created;
    }

    @Override
    public SprintDto update(Long sprintId, SprintFormDto form) {
        SprintDto existing = getExisting(sprintId);
        SprintDto updated = new SprintDto(
                existing.id(), existing.projectId(), form.name(), form.goal(),
                existing.status(), form.startDate(), form.endDate());
        sprints.put(sprintId, updated);
        return updated;
    }

    @Override
    public SprintDto start(Long sprintId) {
        return updateStatus(sprintId, SprintStatus.ACTIVE);
    }

    @Override
    public SprintDto complete(Long sprintId) {
        return updateStatus(sprintId, SprintStatus.COMPLETED);
    }

    @Override
    public SprintSummaryDto summary(Long sprintId) {
        getExisting(sprintId);
        return new SprintSummaryDto(sprintId, 8, 5, 21, 13);
    }

    private SprintDto updateStatus(Long sprintId, SprintStatus status) {
        SprintDto existing = getExisting(sprintId);
        SprintDto updated = new SprintDto(
                existing.id(), existing.projectId(), existing.name(), existing.goal(),
                status, existing.startDate(), existing.endDate());
        sprints.put(sprintId, updated);
        return updated;
    }

    private SprintDto getExisting(Long sprintId) {
        SprintDto sprint = sprints.get(sprintId);
        if (sprint == null) {
            throw new ResourceNotFoundException("Sprint not found: " + sprintId);
        }
        return sprint;
    }
}
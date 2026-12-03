package com.devtrack.sprint.stub;

import com.devtrack.common.exception.BadRequestException;
import com.devtrack.common.exception.ConflictException;
import com.devtrack.common.exception.ResourceNotFoundException;
import com.devtrack.sprint.api.SprintDto;
import com.devtrack.sprint.api.SprintFormDto;
import com.devtrack.sprint.api.SprintService;
import com.devtrack.sprint.api.SprintStatus;
import com.devtrack.sprint.api.SprintSummaryDto;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * In-memory {@link SprintService} for the {@code mock} profile.
 * Project 1 starts with one completed, one active and one planned sprint.
 * Changes live only until the app restarts.
 */
@Service
@Profile("mock")
public class StubSprintService implements SprintService {

    private final List<SprintDto> sprints = new ArrayList<>(List.of(
            new SprintDto(1L, 1L, "Sprint 1", "Set up the project and login.",
                    SprintStatus.COMPLETED, LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 15)),
            new SprintDto(2L, 1L, "Sprint 2", "Issues, backlog and board pages.",
                    SprintStatus.ACTIVE, LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 29)),
            new SprintDto(3L, 1L, "Sprint 3", "Reports and polish.",
                    SprintStatus.PLANNED, LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 13))));

    private long nextId = 4L;

    @Override
    public synchronized Optional<SprintDto> findById(Long id) {
        return sprints.stream().filter(s -> s.id().equals(id)).findFirst();
    }

    @Override
    public synchronized List<SprintDto> findByProject(Long projectId) {
        return sprints.stream().filter(s -> s.projectId().equals(projectId)).toList();
    }

    @Override
    public synchronized Optional<SprintDto> findActiveByProject(Long projectId) {
        return sprints.stream()
                .filter(s -> s.projectId().equals(projectId) && s.status() == SprintStatus.ACTIVE)
                .findFirst();
    }

    @Override
    public synchronized SprintDto create(Long projectId, SprintFormDto form) {
        requireUniqueName(projectId, form.name(), null);
        SprintDto created = new SprintDto(nextId++, projectId, form.name().trim(), form.goal(),
                SprintStatus.PLANNED, form.startDate(), form.endDate());
        sprints.add(created);
        return created;
    }

    @Override
    public synchronized SprintDto update(Long sprintId, SprintFormDto form) {
        SprintDto old = get(sprintId);
        if (old.status() == SprintStatus.COMPLETED) {
            throw new ConflictException("A completed sprint cannot be edited");
        }
        requireUniqueName(old.projectId(), form.name(), sprintId);
        return replace(old, new SprintDto(old.id(), old.projectId(), form.name().trim(), form.goal(),
                old.status(), form.startDate(), form.endDate()));
    }

    @Override
    public synchronized SprintDto start(Long sprintId) {
        SprintDto old = get(sprintId);
        if (old.status() != SprintStatus.PLANNED) {
            throw new BadRequestException("Only a planned sprint can be started");
        }
        if (findActiveByProject(old.projectId()).isPresent()) {
            throw new ConflictException("This project already has an active sprint");
        }
        return replace(old, withStatus(old, SprintStatus.ACTIVE));
    }

    @Override
    public synchronized SprintDto complete(Long sprintId) {
        SprintDto old = get(sprintId);
        if (old.status() != SprintStatus.ACTIVE) {
            throw new BadRequestException("Only an active sprint can be completed");
        }
        return replace(old, withStatus(old, SprintStatus.COMPLETED));
    }

    @Override
    public SprintSummaryDto summary(Long sprintId) {
        get(sprintId);
        return new SprintSummaryDto(sprintId, 0, 0, 0, 0);
    }

    private SprintDto get(Long id) {
        return findById(id).orElseThrow(() -> new ResourceNotFoundException("Sprint " + id + " was not found"));
    }

    private void requireUniqueName(Long projectId, String name, Long ignoreId) {
        boolean taken = sprints.stream().anyMatch(s -> s.projectId().equals(projectId)
                && s.name().equalsIgnoreCase(name.trim()) && !s.id().equals(ignoreId));
        if (taken) {
            throw new ConflictException("A sprint named \"" + name.trim() + "\" already exists in this project");
        }
    }

    private SprintDto withStatus(SprintDto s, SprintStatus status) {
        return new SprintDto(s.id(), s.projectId(), s.name(), s.goal(), status, s.startDate(), s.endDate());
    }

    private SprintDto replace(SprintDto old, SprintDto fresh) {
        sprints.set(sprints.indexOf(old), fresh);
        return fresh;
    }
}

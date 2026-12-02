package com.devtrack.sprint.api;

import java.time.LocalDate;

/**
 * Read-only view of a sprint shared across modules.
 */
public record SprintDto(
        Long id,
        Long projectId,
        String name,
        String goal,
        SprintStatus status,
        LocalDate startDate,
        LocalDate endDate
) {
}

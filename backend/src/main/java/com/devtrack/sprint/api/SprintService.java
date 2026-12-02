package com.devtrack.sprint.api;

import java.util.List;
import java.util.Optional;

/**
 * Public contract of the Sprint module. Other modules depend on this interface
 * only, never on Sprint internals.
 */
public interface SprintService {

    Optional<SprintDto> findById(Long id);

    /** All sprints belonging to a project. */
    List<SprintDto> findByProject(Long projectId);

    /** Currently active sprint for a project, if one is running. */
    Optional<SprintDto> findActiveByProject(Long projectId);

    SprintDto create(Long projectId, SprintFormDto form);

    SprintDto update(Long sprintId, SprintFormDto form);

    SprintDto start(Long sprintId);

    SprintDto complete(Long sprintId);

    SprintSummaryDto summary(Long sprintId);
}

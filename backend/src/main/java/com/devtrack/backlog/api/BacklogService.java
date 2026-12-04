package com.devtrack.backlog.api;

import java.util.List;

/**
 * Public contract for managing a project's ordered backlog and moving issues
 * into or out of sprints.
 */
public interface BacklogService {

    /** Ordered backlog issues (not assigned to a sprint) for a project. */
    List<BacklogItemDto> list(Long projectId);

    /** Persists a new ordering of backlog issue IDs for a project. */
    void reorder(BacklogOrderRequest request);

    /** Adds an issue from the backlog into a planned or active sprint. */
    void addToSprint(Long sprintId, Long issueId);

    /** Removes an issue from a sprint and returns it to the backlog. */
    void removeFromSprint(Long sprintId, Long issueId);
}

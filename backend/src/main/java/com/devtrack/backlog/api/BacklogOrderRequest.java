package com.devtrack.backlog.api;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Request payload for persisting the ordered list of backlog issue IDs.
 */
public record BacklogOrderRequest(
        @NotNull(message = "Project ID is required")
        Long projectId,

        @NotEmpty(message = "Issue ID list must not be empty")
        List<@NotNull(message = "Issue ID must not be null") Long> issueIds
) {
    public BacklogOrderRequest {
        issueIds = issueIds == null ? List.of() : List.copyOf(issueIds);
    }
}

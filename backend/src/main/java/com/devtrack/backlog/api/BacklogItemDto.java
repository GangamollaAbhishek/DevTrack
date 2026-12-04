package com.devtrack.backlog.api;

import com.devtrack.issue.api.IssueDto;

/**
 * Read-only view of a project backlog item linking an issue with its backlog position.
 */
public record BacklogItemDto(
        Long id,
        Long projectId,
        Long issueId,
        int position,
        IssueDto issue
) {
}

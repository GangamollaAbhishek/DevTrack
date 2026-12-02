package com.devtrack.issue.api.event;

import java.time.Instant;

/** Published after a new issue is created. */
public record IssueCreatedEvent(Long issueId,
                                String issueKey,
                                Long projectId,
                                Long reporterId,
                                Long assigneeId,
                                Instant occurredAt) {
}
package com.devtrack.issue.api.event;

import java.time.Instant;

/** Published after an issue's assignee is changed or cleared. */
public record IssueAssignedEvent(Long issueId,
                                 String issueKey,
                                 Long projectId,
                                 Long previousAssigneeId,
                                 Long newAssigneeId,
                                 Long assignedByUserId,
                                 Instant occurredAt) {
}
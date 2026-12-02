package com.devtrack.issue.api.event;

import com.devtrack.issue.api.IssueStatus;

import java.time.Instant;

/** Published after an issue moves from one workflow status to another. */
public record IssueStatusChangedEvent(Long issueId,
                                      String issueKey,
                                      Long projectId,
                                      IssueStatus oldStatus,
                                      IssueStatus newStatus,
                                      Long changedByUserId,
                                      Instant occurredAt) {
}
package com.devtrack.issue.api.event;

import java.time.Instant;

/** Published after a new comment is added to an issue. */
public record IssueCommentedEvent(Long issueId,
                                  String issueKey,
                                  Long projectId,
                                  Long commentId,
                                  Long authorId,
                                  Instant occurredAt) {
}
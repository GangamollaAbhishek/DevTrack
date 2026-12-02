package com.devtrack.issue.api;

/** Filter criteria for searching issues. */
public record IssueSearchCriteria(Long projectId,
                                  IssueStatus status,
                                  Long priorityId,
                                  Long typeId,
                                  Long assigneeId,
                                  String query) {
}
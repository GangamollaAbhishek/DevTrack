package com.devtrack.issue.api;

/**
 * Read-only view of an issue, shared with Sprint, Board, Notification and Report.
 *
 * <p>{@code type} is one of Bug, Task, Story or Sub-task and {@code priority}
 * is one of Low, Medium, High or Critical. {@code parentIssueId} is set only
 * for sub-tasks. {@code assigneeId} and {@code storyPoints} may be null.
 */
public record IssueDto(Long id,
                       String key,
                       Long projectId,
                       String title,
                       String type,
                       String priority,
                       IssueStatus status,
                       Long assigneeId,
                       Long reporterId,
                       Integer storyPoints,
                       Long parentIssueId) {

    /** Returns a copy of this issue with a different status. */
    public IssueDto withStatus(IssueStatus newStatus) {
        return new IssueDto(id, key, projectId, title, type, priority, newStatus,
                assigneeId, reporterId, storyPoints, parentIssueId);
    }
}

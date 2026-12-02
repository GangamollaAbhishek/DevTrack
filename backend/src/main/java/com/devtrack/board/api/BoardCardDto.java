package com.devtrack.board.api;

/**
 * Read-only view of an issue card placed inside a Kanban board column.
 * {@code version} is used for optimistic locking on card moves.
 */
public record BoardCardDto(
        Long issueId,
        String issueKey,
        String title,
        String priority,
        Long assigneeId,
        Integer storyPoints,
        Long columnId,
        int position,
        Long version
) {
}

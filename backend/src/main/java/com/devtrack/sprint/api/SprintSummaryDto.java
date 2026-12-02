package com.devtrack.sprint.api;

/**
 * Summary counts and story-point totals for a sprint.
 */
public record SprintSummaryDto(
        Long sprintId,
        int totalIssues,
        int completedIssues,
        int totalStoryPoints,
        int completedStoryPoints
) {
}

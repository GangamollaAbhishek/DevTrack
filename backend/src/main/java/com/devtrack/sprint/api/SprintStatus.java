package com.devtrack.sprint.api;

/**
 * Lifecycle state of a sprint. Only one sprint may be {@link #ACTIVE} per project.
 */
public enum SprintStatus {
    PLANNED,
    ACTIVE,
    COMPLETED
}

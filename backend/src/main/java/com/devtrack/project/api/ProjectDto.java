package com.devtrack.project.api;

/** Read-only view of a project, shared with every module. */
public record ProjectDto(Long id,
                         String key,
                         String name,
                         String description,
                         Long ownerId,
                         ProjectStatus status) {

    public boolean isArchived() {
        return status == ProjectStatus.ARCHIVED;
    }
}

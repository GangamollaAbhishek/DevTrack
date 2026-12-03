package com.devtrack.project.api;

public record CreateProjectRequest(String key,
                                   String name,
                                   String description,
                                   Long ownerId,
                                   Long organizationId) {
}
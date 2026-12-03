package com.devtrack.project.api;

public record UpdateProjectRequest(String key,
                                   String name,
                                   String description,
                                   Long ownerId) {
}
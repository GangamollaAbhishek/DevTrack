package com.devtrack.issue.api;

import com.devtrack.project.api.ProjectStatus;

/** Filter criteria for searching projects. */
public record ProjectSearchCriteria(String query,
                                    ProjectStatus status) {
}
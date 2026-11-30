package com.devtrack.issue.api;

import java.util.List;
import java.util.Optional;

/** Public contract of the Issue module. */
public interface IssueService {

    Optional<IssueDto> findById(Long id);

    List<IssueDto> findAll();

    /** Issues of one project, ordered by id. */
    List<IssueDto> findByProject(Long projectId);

    /**
     * Moves an issue to a new status. Called by the Board module.
     *
     * @throws java.util.NoSuchElementException if the issue does not exist
     * @throws IllegalStateException            if the issue's project is archived
     */
    IssueDto changeStatus(Long issueId, IssueStatus newStatus);
}

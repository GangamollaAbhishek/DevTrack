package com.devtrack.issue.api;

import com.devtrack.project.api.ProjectDto;

import java.util.List;
import java.util.Optional;

/** Extended Project contract in issue.api without altering existing stubs. */
public interface ProjectOperationsContract {

    Optional<ProjectDto> findById(Long id);

    Optional<ProjectDto> findByKey(String key);

    List<ProjectDto> search(ProjectSearchCriteria criteria);

    List<ProjectDto> findAll();
}
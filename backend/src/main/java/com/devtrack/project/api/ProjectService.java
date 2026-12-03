package com.devtrack.project.api;

import com.devtrack.issue.api.ProjectSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/** Public contract of the Project module. */
public interface ProjectService {

    ProjectDto create(CreateProjectRequest request);

    ProjectDto update(Long id, UpdateProjectRequest request);

    ProjectDto archive(Long id);

    Optional<ProjectDto> findById(Long id);

    Optional<ProjectDto> findByKey(String key);

    List<ProjectDto> findAll();

    Page<ProjectDto> search(ProjectSearchCriteria criteria, Pageable pageable);
}
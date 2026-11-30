package com.devtrack.project.api;

import java.util.List;
import java.util.Optional;

/** Public contract of the Project module. */
public interface ProjectService {

    Optional<ProjectDto> findById(Long id);

    Optional<ProjectDto> findByKey(String key);

    List<ProjectDto> findAll();
}

package com.devtrack.project.api;

import com.devtrack.issue.api.ProjectSearchCriteria;
import com.devtrack.user.api.UserDto;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

/** Public contract of the Project module. */
public interface ProjectService {

    Optional<ProjectDto> findById(Long id);

    Optional<ProjectDto> findByKey(String key);

    List<ProjectDto> findAll();

    /**
     * Searches projects for the list page, ordered by key.
     * {@code criteria.query()} matches the key or the name (case-insensitive);
     * {@code criteria.status()} is optional. {@code page} starts at 0 and
     * {@code size} is limited to 1..50 by the implementation.
     */
    Page<ProjectDto> search(ProjectSearchCriteria criteria, int page, int size);

    /**
     * Creates an ACTIVE project.
     *
     * @throws com.devtrack.common.exception.ConflictException   if the key already exists
     * @throws com.devtrack.common.exception.BadRequestException if the owner is not an eligible user
     */
    ProjectDto create(String key, String name, String description, Long ownerId);

    /**
     * Updates name, description and owner. The key can never change.
     *
     * @throws com.devtrack.common.exception.ResourceNotFoundException if the project does not exist
     * @throws com.devtrack.common.exception.ConflictException         if the project is archived
     * @throws com.devtrack.common.exception.BadRequestException       if the owner is not an eligible user
     */
    ProjectDto update(Long id, String name, String description, Long ownerId);

    /** Users who may own a project: active Project Managers and Admins. */
    List<UserDto> ownerChoices();
}

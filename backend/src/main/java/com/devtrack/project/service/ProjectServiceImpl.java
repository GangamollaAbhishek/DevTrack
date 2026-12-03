package com.devtrack.project.service;

import com.devtrack.common.exception.BadRequestException;
import com.devtrack.common.exception.ConflictException;
import com.devtrack.common.exception.ResourceNotFoundException;
import com.devtrack.issue.api.ProjectOperationsContract;
import com.devtrack.issue.api.ProjectSearchCriteria;
import com.devtrack.project.api.*;
import com.devtrack.project.entity.Project;
import com.devtrack.project.repository.ProjectRepository;
import com.devtrack.user.entity.User;
import com.devtrack.user.repository.UserRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Profile("!mock")
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService, ProjectOperationsContract {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public ProjectDto create(CreateProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Create project request must not be null");
        }
        String normalizedKey = normalizeAndValidateKey(request.key());
        String trimmedName = validateName(request.name());
        if (request.ownerId() == null) {
            throw new BadRequestException("Project ownerId is required");
        }

        if (projectRepository.existsByProjectKeyIgnoreCase(normalizedKey)) {
            throw new ConflictException("Project key already exists: " + normalizedKey);
        }

        User owner = userRepository.findById(request.ownerId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.ownerId()));

        Project project = Project.builder()
                .organizationId(request.organizationId())
                .projectKey(normalizedKey)
                .name(trimmedName)
                .description(request.description())
                .status(ProjectStatus.ACTIVE)
                .leadUser(owner)
                .build();

        return toDto(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectDto update(Long id, UpdateProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Update project request must not be null");
        }
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        if (project.getStatus() == ProjectStatus.ARCHIVED) {
            throw new ConflictException("Archived projects cannot be edited");
        }

        if (request.key() != null) {
            String normalizedKey = normalizeAndValidateKey(request.key());
            if (projectRepository.existsByProjectKeyIgnoreCaseAndIdNot(normalizedKey, id)) {
                throw new ConflictException("Project key already exists: " + normalizedKey);
            }
            project.setProjectKey(normalizedKey);
        }

        if (request.name() != null) {
            project.setName(validateName(request.name()));
        }

        if (request.description() != null) {
            project.setDescription(request.description());
        }

        if (request.ownerId() != null) {
            User owner = userRepository.findById(request.ownerId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.ownerId()));
            project.setLeadUser(owner);
        }

        return toDto(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectDto archive(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        if (project.getStatus() != ProjectStatus.ARCHIVED) {
            project.setStatus(ProjectStatus.ARCHIVED);
            project = projectRepository.save(project);
        }
        return toDto(project);
    }

    @Override
    public Optional<ProjectDto> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return projectRepository.findById(id).map(this::toDto);
    }

    @Override
    public Optional<ProjectDto> findByKey(String key) {
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        return projectRepository.findByProjectKeyIgnoreCase(key.trim().toUpperCase(Locale.ROOT)).map(this::toDto);
    }

    @Override
    public List<ProjectDto> findAll() {
        return projectRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<ProjectDto> search(ProjectSearchCriteria criteria) {
        return search(criteria, Pageable.unpaged()).getContent();
    }

    @Override
    public Page<ProjectDto> search(ProjectSearchCriteria criteria, Pageable pageable) {
        String query = (criteria != null && criteria.query() != null) ? criteria.query().trim() : null;
        ProjectStatus status = (criteria != null) ? criteria.status() : null;
        Pageable effectivePageable = (pageable != null) ? pageable : Pageable.unpaged();

        return projectRepository.search(query, status, effectivePageable)
                .map(this::toDto);
    }

    private String normalizeAndValidateKey(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            throw new BadRequestException("Project key is required");
        }
        String normalized = rawKey.trim().toUpperCase(Locale.ROOT);
        if (normalized.length() > 16) {
            throw new BadRequestException("Project key must not exceed 16 characters");
        }
        return normalized;
    }

    private String validateName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            throw new BadRequestException("Project name is required");
        }
        String trimmed = rawName.trim();
        if (trimmed.length() > 120) {
            throw new BadRequestException("Project name must not exceed 120 characters");
        }
        return trimmed;
    }

    private ProjectDto toDto(Project project) {
        Long ownerId = project.getLeadUser() != null ? project.getLeadUser().getId() : null;
        ProjectStatus status = project.getStatus() != null ? project.getStatus() : ProjectStatus.ACTIVE;
        return new ProjectDto(
                project.getId(),
                project.getProjectKey(),
                project.getName(),
                project.getDescription(),
                ownerId,
                status
        );
    }
}

package com.devtrack.project.stub;

import com.devtrack.issue.api.ProjectSearchCriteria;
import com.devtrack.project.api.CreateProjectRequest;
import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectService;
import com.devtrack.project.api.ProjectStatus;
import com.devtrack.project.api.UpdateProjectRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * In-memory {@link ProjectService} for the {@code mock} profile.
 * Three projects; the last one is archived so read-only behaviour can be tried.
 */
@Service
@Profile("mock")
public class StubProjectService implements ProjectService {

    private final List<ProjectDto> projects = List.of(
            new ProjectDto(1L, "DT",  "DevTrack Core",
                    "Main DevTrack application: auth, users, projects and issues.",
                    2L, ProjectStatus.ACTIVE),
            new ProjectDto(2L, "WEB", "Customer Web Portal",
                    "Public-facing portal with landing pages and dashboards.",
                    2L, ProjectStatus.ACTIVE),
            new ProjectDto(3L, "OPS", "Legacy Ops Tools",
                    "Old operations scripts. Archived, so read-only.",
                    1L, ProjectStatus.ARCHIVED));

    @Override
    public ProjectDto create(CreateProjectRequest request) {
        throw new UnsupportedOperationException("Not implemented in mock profile");
    }

    @Override
    public ProjectDto update(Long id, UpdateProjectRequest request) {
        throw new UnsupportedOperationException("Not implemented in mock profile");
    }

    @Override
    public ProjectDto archive(Long id) {
        throw new UnsupportedOperationException("Not implemented in mock profile");
    }

    @Override
    public Optional<ProjectDto> findById(Long id) {
        return projects.stream().filter(p -> p.id().equals(id)).findFirst();
    }

    @Override
    public Optional<ProjectDto> findByKey(String key) {
        return projects.stream().filter(p -> p.key().equalsIgnoreCase(key)).findFirst();
    }

    @Override
    public List<ProjectDto> findAll() {
        return projects;
    }

    @Override
    public Page<ProjectDto> search(ProjectSearchCriteria criteria, Pageable pageable) {
        throw new UnsupportedOperationException("Not implemented in mock profile");
    }
}
package com.devtrack.project.service;

import com.devtrack.common.exception.BadRequestException;
import com.devtrack.common.exception.ConflictException;
import com.devtrack.common.exception.ResourceNotFoundException;
import com.devtrack.issue.api.ProjectSearchCriteria;
import com.devtrack.project.api.*;
import com.devtrack.project.entity.Project;
import com.devtrack.project.repository.ProjectRepository;
import com.devtrack.user.entity.User;
import com.devtrack.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private User owner;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(10L);
        owner.setFullName("Yedu");
        owner.setEmail("yedu@devtrack.io");
    }
@Test
    void create_shouldThrowBadRequest_whenRequestOrFieldsInvalid() {
        assertThrows(BadRequestException.class, () -> projectService.create(null));

        assertThrows(BadRequestException.class, () ->
                projectService.create(new CreateProjectRequest(null, "Name", "Desc", 10L, 1L)));

        assertThrows(BadRequestException.class, () ->
                projectService.create(new CreateProjectRequest("KEY_EXCEEDING_16_CHARS", "Name", "Desc", 10L, 1L)));

        assertThrows(BadRequestException.class, () ->
                projectService.create(new CreateProjectRequest("DT", null, "Desc", 10L, 1L)));

        assertThrows(BadRequestException.class, () ->
                projectService.create(new CreateProjectRequest("DT", "   ", "Desc", 10L, 1L)));

        String longName = "A".repeat(121);
        assertThrows(BadRequestException.class, () ->
                projectService.create(new CreateProjectRequest("DT", longName, "Desc", 10L, 1L)));

        assertThrows(BadRequestException.class, () ->
                projectService.create(new CreateProjectRequest("DT", "Valid Name", "Desc", null, 1L)));
    }

    @Test
    void update_shouldCoverOwnerUpdateNoOpAndNotFoundBranches() {
        // Null request
        assertThrows(BadRequestException.class, () -> projectService.update(1L, null));

        // Project not found
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
                projectService.update(99L, new UpdateProjectRequest("NEW", "Name", "Desc", 10L)));

        // Owner not found
        Project existing = Project.builder()
                .id(1L)
                .projectKey("DT")
                .name("DevTrack")
                .description("Desc")
                .status(ProjectStatus.ACTIVE)
                .leadUser(owner)
                .build();
        when(projectRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
                projectService.update(1L, new UpdateProjectRequest(null, null, null, 404L)));

        // Valid owner change
        User newOwner = new User();
        newOwner.setId(20L);
        when(userRepository.findById(20L)).thenReturn(Optional.of(newOwner));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectDto updatedOwner = projectService.update(1L, new UpdateProjectRequest(null, null, null, 20L));
        assertEquals(20L, updatedOwner.ownerId());

        // No-op update with all null fields (covers false branches of every if-block)
        ProjectDto unchanged = projectService.update(1L, new UpdateProjectRequest(null, null, null, null));
        assertEquals("DT", unchanged.key());
        assertEquals("DevTrack", unchanged.name());
    }

    @Test
    void archive_shouldHandleMissingAndAlreadyArchivedProjects() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> projectService.archive(99L));

        Project alreadyArchived = Project.builder()
                .id(4L)
                .projectKey("ARC")
                .name("Archived")
                .status(ProjectStatus.ARCHIVED)
                .leadUser(owner)
                .build();
        when(projectRepository.findById(4L)).thenReturn(Optional.of(alreadyArchived));

        ProjectDto result = projectService.archive(4L);
        assertEquals(ProjectStatus.ARCHIVED, result.status());
        verify(projectRepository, never()).save(alreadyArchived);
    }

    @Test
    void findByIdFindByKeyFindAllAndUnpagedSearch_shouldCoverRemainingPaths() {
        assertTrue(projectService.findById(null).isEmpty());
        assertTrue(projectService.findByKey(null).isEmpty());
        assertTrue(projectService.findByKey("   ").isEmpty());

        Project withoutLeadOrStatus = Project.builder()
                .id(7L)
                .projectKey("SOLO")
                .name("Solo Project")
                .status(null)
                .leadUser(null)
                .build();

        when(projectRepository.findAll()).thenReturn(List.of(withoutLeadOrStatus));
        List<ProjectDto> all = projectService.findAll();
        assertEquals(1, all.size());
        assertNull(all.get(0).ownerId());
        assertEquals(ProjectStatus.ACTIVE, all.get(0).status());

        when(projectRepository.search(isNull(), isNull(), eq(Pageable.unpaged())))
                .thenReturn(new PageImpl<>(List.of(withoutLeadOrStatus)));
        List<ProjectDto> unpaged = projectService.search(null);
        assertEquals(1, unpaged.size());

        Page<ProjectDto> pagedWithNullPageable = projectService.search(new ProjectSearchCriteria(null, null), null);
        assertEquals(1, pagedWithNullPageable.getTotalElements());
    }
    @Test
    void create_shouldNormalizeKeyAndSaveActiveProject() {
        CreateProjectRequest request = new CreateProjectRequest(" dt ", "DevTrack Core", "Main app", 10L, 1L);
        when(projectRepository.existsByProjectKeyIgnoreCase("DT")).thenReturn(false);
        when(userRepository.findById(10L)).thenReturn(Optional.of(owner));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
            Project saved = inv.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        ProjectDto result = projectService.create(request);

        assertEquals(100L, result.id());
        assertEquals("DT", result.key());
        assertEquals("DevTrack Core", result.name());
        assertEquals(10L, result.ownerId());
        assertEquals(ProjectStatus.ACTIVE, result.status());
    }

    @Test
    void create_shouldThrowConflictWhenKeyAlreadyExists() {
        CreateProjectRequest request = new CreateProjectRequest("DT", "Duplicate", "Desc", 10L, null);
        when(projectRepository.existsByProjectKeyIgnoreCase("DT")).thenReturn(true);

        assertThrows(ConflictException.class, () -> projectService.create(request));
        verify(projectRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowNotFoundWhenOwnerDoesNotExist() {
        CreateProjectRequest request = new CreateProjectRequest("WEB", "Web Portal", "Desc", 99L, null);
        when(projectRepository.existsByProjectKeyIgnoreCase("WEB")).thenReturn(false);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.create(request));
    }

    @Test
    void update_shouldModifyActiveProject() {
        Project existing = Project.builder()
                .id(1L)
                .projectKey("DT")
                .name("Old Name")
                .description("Old Desc")
                .status(ProjectStatus.ACTIVE)
                .leadUser(owner)
                .build();

        when(projectRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(projectRepository.existsByProjectKeyIgnoreCaseAndIdNot("DT2", 1L)).thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectDto updated = projectService.update(1L, new UpdateProjectRequest("dt2", "New Name", "New Desc", null));

        assertEquals("DT2", updated.key());
        assertEquals("New Name", updated.name());
        assertEquals("New Desc", updated.description());
    }

    @Test
    void update_shouldRejectEditsToArchivedProject() {
        Project archived = Project.builder()
                .id(2L)
                .projectKey("OPS")
                .name("Legacy Ops")
                .status(ProjectStatus.ARCHIVED)
                .leadUser(owner)
                .build();

        when(projectRepository.findById(2L)).thenReturn(Optional.of(archived));

        assertThrows(ConflictException.class,
                () -> projectService.update(2L, new UpdateProjectRequest(null, "Updated Name", null, null)));
        verify(projectRepository, never()).save(any());
    }

    @Test
    void update_shouldThrowConflictWhenNewKeyCollidesWithAnotherProject() {
        Project existing = Project.builder()
                .id(1L)
                .projectKey("DT")
                .name("DevTrack")
                .status(ProjectStatus.ACTIVE)
                .leadUser(owner)
                .build();

        when(projectRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(projectRepository.existsByProjectKeyIgnoreCaseAndIdNot("WEB", 1L)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> projectService.update(1L, new UpdateProjectRequest("WEB", null, null, null)));
    }

    @Test
    void archive_shouldMarkProjectAsArchived() {
        Project active = Project.builder()
                .id(3L)
                .projectKey("API")
                .name("API Service")
                .status(ProjectStatus.ACTIVE)
                .leadUser(owner)
                .build();

        when(projectRepository.findById(3L)).thenReturn(Optional.of(active));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectDto result = projectService.archive(3L);

        assertEquals(ProjectStatus.ARCHIVED, result.status());
        assertTrue(result.isArchived());
    }

    @Test
    void findByIdAndKey_shouldReturnMappedDto() {
        Project project = Project.builder()
                .id(5L)
                .projectKey("MOB")
                .name("Mobile App")
                .status(ProjectStatus.ACTIVE)
                .leadUser(owner)
                .build();

        when(projectRepository.findById(5L)).thenReturn(Optional.of(project));
        when(projectRepository.findByProjectKeyIgnoreCase("MOB")).thenReturn(Optional.of(project));

        assertTrue(projectService.findById(5L).isPresent());
        assertEquals("MOB", projectService.findByKey(" mob ").orElseThrow().key());
    }

    @Test
    void search_shouldReturnPagedResultsMatchingCriteria() {
        Project project = Project.builder()
                .id(1L)
                .projectKey("DT")
                .name("DevTrack Core")
                .status(ProjectStatus.ACTIVE)
                .leadUser(owner)
                .build();
        Pageable pageable = PageRequest.of(0, 10);
        when(projectRepository.search("Dev", ProjectStatus.ACTIVE, pageable))
                .thenReturn(new PageImpl<>(List.of(project), pageable, 1));

        Page<ProjectDto> page = projectService.search(new ProjectSearchCriteria(" Dev ", ProjectStatus.ACTIVE), pageable);

        assertEquals(1, page.getTotalElements());
        assertEquals("DT", page.getContent().get(0).key());
    }

    @Test
    void create_shouldThrowBadRequestWhenKeyIsBlank() {
        assertThrows(BadRequestException.class,
                () -> projectService.create(new CreateProjectRequest("  ", "Name", null, 10L, null)));
    }
}
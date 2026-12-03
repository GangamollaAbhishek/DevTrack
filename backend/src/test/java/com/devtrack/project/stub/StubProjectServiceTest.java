package com.devtrack.project.stub;

import com.devtrack.common.exception.BadRequestException;
import com.devtrack.common.exception.ConflictException;
import com.devtrack.common.exception.ResourceNotFoundException;
import com.devtrack.issue.api.ProjectSearchCriteria;
import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectStatus;
import com.devtrack.user.api.UserDto;
import com.devtrack.user.stub.StubUserService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StubProjectServiceTest {

    private final StubProjectService service = new StubProjectService(new StubUserService());

    private static ProjectSearchCriteria criteria(String query, ProjectStatus status) {
        return new ProjectSearchCriteria(query, status);
    }

    // ---------- seed data ----------

    @Test
    void returnsThreeProjectsWithUniqueKeys() {
        assertThat(service.findAll()).hasSize(3);
        assertThat(service.findAll()).extracting(ProjectDto::key)
                .containsExactly("DT", "WEB", "OPS");
    }

    @Test
    void exactlyOneProjectIsArchived() {
        assertThat(service.findAll()).filteredOn(ProjectDto::isArchived)
                .extracting(ProjectDto::key).containsExactly("OPS");
        assertThat(service.findById(3L)).get()
                .extracting(ProjectDto::status).isEqualTo(ProjectStatus.ARCHIVED);
    }

    @Test
    void findByKeyIgnoresCase() {
        assertThat(service.findByKey("web")).get().extracting(ProjectDto::id).isEqualTo(2L);
        assertThat(service.findByKey("XX")).isEmpty();
    }

    @Test
    void ownerChoicesAreActiveAdminsAndProjectManagers() {
        assertThat(service.ownerChoices()).extracting(UserDto::role)
                .containsExactlyInAnyOrder(UserDto.ADMIN, UserDto.PROJECT_MANAGER);
    }

    // ---------- search and paging ----------

    @Test
    void search_WithoutFilter_ReturnsAllProjectsOrderedByKey() {
        Page<ProjectDto> page = service.search(criteria(null, null), 0, 10);

        assertThat(page.getContent()).extracting(ProjectDto::key).containsExactly("DT", "OPS", "WEB");
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(1);
    }

    @Test
    void search_MatchesKeyOrNameIgnoringCase() {
        assertThat(service.search(criteria("web", null), 0, 10).getContent())
                .extracting(ProjectDto::key).containsExactly("WEB");
        assertThat(service.search(criteria("LEGACY", null), 0, 10).getContent())
                .extracting(ProjectDto::key).containsExactly("OPS");
        assertThat(service.search(criteria("nothing like this", null), 0, 10).getContent()).isEmpty();
    }

    @Test
    void search_FiltersByStatus() {
        assertThat(service.search(criteria(null, ProjectStatus.ARCHIVED), 0, 10).getContent())
                .extracting(ProjectDto::key).containsExactly("OPS");
        assertThat(service.search(criteria(null, ProjectStatus.ACTIVE), 0, 10).getContent())
                .extracting(ProjectDto::key).containsExactly("DT", "WEB");
    }

    @Test
    void search_SplitsResultsIntoPages() {
        Page<ProjectDto> first = service.search(criteria(null, null), 0, 2);
        Page<ProjectDto> second = service.search(criteria(null, null), 1, 2);
        Page<ProjectDto> beyond = service.search(criteria(null, null), 5, 2);

        assertThat(first.getContent()).extracting(ProjectDto::key).containsExactly("DT", "OPS");
        assertThat(first.getTotalPages()).isEqualTo(2);
        assertThat(second.getContent()).extracting(ProjectDto::key).containsExactly("WEB");
        assertThat(second.getNumber()).isEqualTo(1);
        assertThat(beyond.getContent()).isEmpty();
        assertThat(beyond.getTotalElements()).isEqualTo(3);
    }

    @Test
    void search_LimitsPageAndSizeToSafeValues() {
        assertThat(service.search(criteria(null, null), -3, 10).getNumber()).isZero();
        assertThat(service.search(criteria(null, null), 0, 0).getSize()).isEqualTo(1);
        assertThat(service.search(criteria(null, null), 0, 1000).getSize()).isEqualTo(50);
    }

    @Test
    void search_AcceptsNullCriteria() {
        assertThat(service.search(null, 0, 10).getTotalElements()).isEqualTo(3);
    }

    // ---------- create ----------

    @Test
    void create_AddsAnActiveProjectThatCanBeFoundAndSearched() {
        ProjectDto created = service.create("NEW", "New Project", "About it", 2L);

        assertThat(created.id()).isEqualTo(4L);
        assertThat(created.status()).isEqualTo(ProjectStatus.ACTIVE);
        assertThat(service.findById(4L)).contains(created);
        assertThat(service.findAll()).hasSize(4);
        assertThat(service.search(criteria("new", null), 0, 10).getContent()).containsExactly(created);
    }

    @Test
    void create_RejectsDuplicateKeyIgnoringCase() {
        assertThatThrownBy(() -> service.create("dt", "Another", null, 2L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("'dt' already exists");
        assertThat(service.findAll()).hasSize(3);
    }

    @Test
    void create_RejectsOwnerWhoIsNotAnAdminOrProjectManager() {
        assertThatThrownBy(() -> service.create("NEW", "New Project", null, 4L))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.create("NEW", "New Project", null, null))
                .isInstanceOf(BadRequestException.class);
    }

    // ---------- update ----------

    @Test
    void update_ChangesNameDescriptionAndOwnerButNotTheKey() {
        ProjectDto updated = service.update(1L, "Renamed", "New text", 1L);

        assertThat(updated.key()).isEqualTo("DT");
        assertThat(updated.name()).isEqualTo("Renamed");
        assertThat(updated.description()).isEqualTo("New text");
        assertThat(updated.ownerId()).isEqualTo(1L);
        assertThat(service.findById(1L)).contains(updated);
    }

    @Test
    void update_RejectsUnknownProject() {
        assertThatThrownBy(() -> service.update(99L, "Name", null, 2L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_RejectsArchivedProject() {
        assertThatThrownBy(() -> service.update(3L, "Name", null, 1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("archived");
    }

    @Test
    void update_RejectsOwnerWhoIsNotEligible() {
        assertThatThrownBy(() -> service.update(1L, "Name", null, 4L))
                .isInstanceOf(BadRequestException.class);
    }
}

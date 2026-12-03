package com.devtrack.issue.stub;

import com.devtrack.issue.api.IssueDto;
import com.devtrack.issue.api.IssueStatus;
import com.devtrack.project.stub.StubProjectService;
import com.devtrack.user.stub.StubUserService;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StubIssueServiceTest {

    private final StubIssueService service = new StubIssueService(new StubProjectService(new StubUserService()));

    @Test
    void returnsTwentyIssuesWithAllFourStatuses() {
        Set<IssueStatus> statuses = service.findAll().stream()
                .map(IssueDto::status).collect(Collectors.toSet());

        assertThat(service.findAll()).hasSize(20);
        assertThat(statuses).containsExactlyInAnyOrder(IssueStatus.values());
    }

    @Test
    void issuesAreSplitAcrossTheThreeProjects() {
        assertThat(service.findByProject(1L)).hasSize(9);
        assertThat(service.findByProject(2L)).hasSize(7);
        assertThat(service.findByProject(3L)).hasSize(4);
        assertThat(service.findByProject(99L)).isEmpty();
    }

    @Test
    void keysAreUniqueAndSubTasksPointToAParent() {
        assertThat(service.findAll().stream().map(IssueDto::key).distinct().count()).isEqualTo(20);
        service.findAll().stream().filter(i -> "Sub-task".equals(i.type())).forEach(sub ->
                assertThat(service.findById(sub.parentIssueId())).isPresent());
    }

    @Test
    void changeStatusUpdatesTheStoredIssue() {
        IssueDto moved = service.changeStatus(6L, IssueStatus.IN_PROGRESS);

        assertThat(moved.status()).isEqualTo(IssueStatus.IN_PROGRESS);
        assertThat(service.findById(6L)).get()
                .extracting(IssueDto::status).isEqualTo(IssueStatus.IN_PROGRESS);
    }

    @Test
    void changeStatusRejectsUnknownIssue() {
        assertThatThrownBy(() -> service.changeStatus(999L, IssueStatus.DONE))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void changeStatusRejectsIssuesOfArchivedProject() {
        assertThatThrownBy(() -> service.changeStatus(20L, IssueStatus.DONE))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("archived");
        assertThat(service.findById(20L)).get()
                .extracting(IssueDto::status).isEqualTo(IssueStatus.TODO);
    }
}

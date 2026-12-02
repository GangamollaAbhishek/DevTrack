package com.devtrack.issue.api;

import com.devtrack.issue.api.event.IssueAssignedEvent;
import com.devtrack.issue.api.event.IssueCommentedEvent;
import com.devtrack.issue.api.event.IssueCreatedEvent;
import com.devtrack.issue.api.event.IssueStatusChangedEvent;
import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class IssueApiEventsAndCriteriaTest {

    @Test
    void shouldCreateSearchCriteriaRecords() {
        IssueSearchCriteria issueCriteria = new IssueSearchCriteria(
    1L, IssueStatus.TODO, 2L, 4L, 3L, "login");
        ProjectSearchCriteria projectCriteria = new ProjectSearchCriteria(
                "DT", ProjectStatus.ACTIVE);

        assertEquals(1L, issueCriteria.projectId());
        assertEquals(IssueStatus.TODO, issueCriteria.status());
assertEquals(2L, issueCriteria.priorityId());
assertEquals(4L, issueCriteria.typeId());
        assertEquals(3L, issueCriteria.assigneeId());
        assertEquals("login", issueCriteria.query());

        assertEquals("DT", projectCriteria.query());
        assertEquals(ProjectStatus.ACTIVE, projectCriteria.status());
    }

    @Test
    void shouldCreateAllFourDomainEvents() {
        Instant now = Instant.now();

        IssueCreatedEvent created = new IssueCreatedEvent(
                1L, "DT-1", 1L, 2L, 3L, now);
        IssueStatusChangedEvent statusChanged = new IssueStatusChangedEvent(
                1L, "DT-1", 1L, IssueStatus.TODO, IssueStatus.IN_PROGRESS, 3L, now);
        IssueAssignedEvent assigned = new IssueAssignedEvent(
                1L, "DT-1", 1L, 2L, 3L, 2L, now);
        IssueCommentedEvent commented = new IssueCommentedEvent(
                1L, "DT-1", 1L, 10L, 3L, now);

        assertEquals(1L, created.issueId());
        assertEquals("DT-1", created.issueKey());
        assertEquals(IssueStatus.TODO, statusChanged.oldStatus());
        assertEquals(IssueStatus.IN_PROGRESS, statusChanged.newStatus());
        assertEquals(2L, assigned.previousAssigneeId());
        assertEquals(3L, assigned.newAssigneeId());
        assertEquals(10L, commented.commentId());
        assertEquals(now, commented.occurredAt());
    }

    @Test
    void shouldSupportIssueAndProjectOperationsContracts() {
        ProjectDto sampleProject = new ProjectDto(
                1L, "DT", "DevTrack Core", "Core project", 2L, ProjectStatus.ACTIVE);
        IssueDto sampleIssue = new IssueDto(
                1L, "DT-1", 1L, "Initial task", "Task", "Medium",
                IssueStatus.TODO, null, 2L, 3, null);

        ProjectOperationsContract projectContract = new ProjectOperationsContract() {
            @Override
            public Optional<ProjectDto> findById(Long id) {
                return id.equals(1L) ? Optional.of(sampleProject) : Optional.empty();
            }

            @Override
            public Optional<ProjectDto> findByKey(String key) {
                return "DT".equals(key) ? Optional.of(sampleProject) : Optional.empty();
            }

            @Override
            public List<ProjectDto> search(ProjectSearchCriteria criteria) {
                return List.of(sampleProject);
            }

            @Override
            public List<ProjectDto> findAll() {
                return List.of(sampleProject);
            }
        };

        IssueOperationsContract issueContract = new IssueOperationsContract() {
            @Override
            public Optional<IssueDto> findById(Long id) {
                return id.equals(1L) ? Optional.of(sampleIssue) : Optional.empty();
            }

            @Override
            public List<IssueDto> search(IssueSearchCriteria criteria) {
                return List.of(sampleIssue);
            }

            @Override
            public IssueDto changeStatus(Long issueId, IssueStatus newStatus) {
                return sampleIssue.withStatus(newStatus);
            }

            @Override
            public IssueDto assignee(Long issueId, Long assigneeId) {
                return new IssueDto(
                        sampleIssue.id(), sampleIssue.key(), sampleIssue.projectId(),
                        sampleIssue.title(), sampleIssue.type(), sampleIssue.priority(),
                        sampleIssue.status(), assigneeId, sampleIssue.reporterId(),
                        sampleIssue.storyPoints(), sampleIssue.parentIssueId());
            }
        };

        assertTrue(projectContract.findById(1L).isPresent());
        assertEquals(1, projectContract.search(new ProjectSearchCriteria("DT", ProjectStatus.ACTIVE)).size());
        assertEquals(1, issueContract.search(new IssueSearchCriteria(1L, IssueStatus.TODO, null, null, null, null)).size());
        assertEquals(IssueStatus.IN_PROGRESS, issueContract.changeStatus(1L, IssueStatus.IN_PROGRESS).status());
        assertEquals(3L, issueContract.assignee(1L, 3L).assigneeId());
    }
}
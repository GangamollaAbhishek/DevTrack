package com.devtrack.issue.entity;

import com.devtrack.project.entity.Project;
import com.devtrack.user.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IssueEntityTest {

    @Test
    void shouldBuildIssueWithKeyFormatAndMetadataIds() {
        User reporter = User.builder().id(1L).email("reporter@devtrack.io").build();
        User assignee = User.builder().id(2L).email("assignee@devtrack.io").build();
        Project project = Project.builder()
                .id(10L)
                .projectKey("DEV")
                .name("DevTrack")
                .leadUser(reporter)
                .build();

        Issue issue = Issue.builder()
                .id(100L)
                .project(project)
                .issueNumber(1)
                .issueKey("DEV-1")
                .title("Configure V2 Flyway migration")
                .description("Create project and issue schema tables")
                .issueTypeId(1L)
                .statusId(1L)
                .priorityId(3L)
                .reporter(reporter)
                .assignee(assignee)
                .build();

        assertEquals("DEV-1", issue.getIssueKey());
        assertEquals(1, issue.getIssueNumber());
        assertEquals(1L, issue.getIssueTypeId());
        assertEquals(1L, issue.getStatusId());
        assertEquals(3L, issue.getPriorityId());
        assertEquals(reporter, issue.getReporter());
        assertEquals(assignee, issue.getAssignee());
    }
}
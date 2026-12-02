package com.devtrack.project.entity;

import com.devtrack.user.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProjectEntityTest {

    @Test
    void shouldBuildProjectWithRequiredFields() {
        User lead = User.builder()
                .id(1L)
                .email("lead@devtrack.io")
                .build();

        Project project = Project.builder()
                .id(10L)
                .projectKey("DEV")
                .name("DevTrack Core")
                .description("Issue tracking backend")
                .leadUser(lead)
                .build();

        assertEquals(10L, project.getId());
        assertEquals("DEV", project.getProjectKey());
        assertEquals("DevTrack Core", project.getName());
        assertEquals("Issue tracking backend", project.getDescription());
        assertEquals(lead, project.getLeadUser());
        assertNull(project.getOrganizationId());
    }
}
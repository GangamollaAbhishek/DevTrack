package com.devtrack.issue.web;

import com.devtrack.common.exception.GlobalExceptionHandler;
import com.devtrack.issue.api.IssueDto;
import com.devtrack.issue.api.IssueService;
import com.devtrack.issue.api.IssueStatus;
import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectService;
import com.devtrack.project.api.ProjectStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceView;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Tests for {@link IssuePageController}.
 * Uses a standalone MockMvc, so no Spring context or profile is needed.
 */
@ExtendWith(MockitoExtension.class)
class IssuePageControllerTest {

    private static final ProjectDto PROJECT =
            new ProjectDto(1L, "DT", "DevTrack Core", "Main app", 2L, ProjectStatus.ACTIVE);
    private static final IssueDto ISSUE =
            new IssueDto(1L, "DT-1", 1L, "Set up skeleton", "Task", "Medium",
                    IssueStatus.DONE, 3L, 2L, 3, null);

    @Mock
    private IssueService issueService;

    @Mock
    private ProjectService projectService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new IssuePageController(issueService, projectService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setSingleView(new InternalResourceView("/test-view"))
                .build();
    }

    @Test
    void listByProject_ShouldReturnIssueListViewWithProjectAndIssues() throws Exception {
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));
        when(issueService.findByProject(1L)).thenReturn(List.of(ISSUE));

        mockMvc.perform(get("/projects/1/issues"))
                .andExpect(status().isOk())
                .andExpect(view().name("issue/list"))
                .andExpect(model().attribute("project", PROJECT))
                .andExpect(model().attribute("issues", List.of(ISSUE)));

        verify(issueService).findByProject(1L);
    }

    @Test
    void listByProject_WithUnknownProject_ShouldReturn404Page() throws Exception {
        when(projectService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projects/99/issues"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Test
    void listAll_ShouldReturnIssueListViewWithoutProject() throws Exception {
        when(issueService.findAll()).thenReturn(List.of(ISSUE));

        mockMvc.perform(get("/issues"))
                .andExpect(status().isOk())
                .andExpect(view().name("issue/list"))
                .andExpect(model().attribute("issues", List.of(ISSUE)))
                .andExpect(model().attributeDoesNotExist("project"));
    }

    @Test
    void controller_ShouldBeAPageControllerActiveOnlyInMockProfile() {
        assertThat(IssuePageController.class.isAnnotationPresent(Controller.class)).isTrue();
        assertThat(IssuePageController.class.getAnnotation(Profile.class).value())
                .containsExactly("mock");
    }
}

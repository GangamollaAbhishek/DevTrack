package com.devtrack.project.web;

import com.devtrack.common.exception.GlobalExceptionHandler;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Tests for {@link ProjectPageController}.
 * Uses a standalone MockMvc, so no Spring context or profile is needed.
 */
@ExtendWith(MockitoExtension.class)
class ProjectPageControllerTest {

    @Mock
    private ProjectService projectService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjectPageController(projectService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setSingleView(new InternalResourceView("/test-view"))
                .build();
    }

    @Test
    void list_ShouldReturnProjectListViewWithProjects() throws Exception {
        List<ProjectDto> projects = List.of(
                new ProjectDto(1L, "DT", "DevTrack Core", "Main app", 2L, ProjectStatus.ACTIVE));
        when(projectService.findAll()).thenReturn(projects);

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(view().name("project/list"))
                .andExpect(model().attribute("projects", projects));

        verify(projectService).findAll();
    }

    @Test
    void list_WithNoProjects_ShouldStillReturnListViewWithEmptyList() throws Exception {
        when(projectService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(view().name("project/list"))
                .andExpect(model().attribute("projects", List.of()));
    }

    @Test
    void controller_ShouldBeAPageControllerActiveOnlyInMockProfile() {
        assertThat(ProjectPageController.class.isAnnotationPresent(Controller.class)).isTrue();
        assertThat(ProjectPageController.class.getAnnotation(Profile.class).value())
                .containsExactly("mock");
    }
}

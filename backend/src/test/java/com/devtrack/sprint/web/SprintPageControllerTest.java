package com.devtrack.sprint.web;

import com.devtrack.common.exception.ConflictException;
import com.devtrack.common.exception.GlobalExceptionHandler;
import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectService;
import com.devtrack.project.api.ProjectStatus;
import com.devtrack.sprint.api.SprintDto;
import com.devtrack.sprint.api.SprintFormDto;
import com.devtrack.sprint.api.SprintService;
import com.devtrack.sprint.api.SprintStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Profile;
import org.springframework.format.datetime.standard.DateTimeFormatterRegistrar;
import org.springframework.format.support.DefaultFormattingConversionService;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Tests for {@link SprintPageController}. Standalone MockMvc, no Spring context. */
@ExtendWith(MockitoExtension.class)
class SprintPageControllerTest {

    private static final ProjectDto PROJECT =
            new ProjectDto(1L, "DT", "DevTrack Core", "Main app", 2L, ProjectStatus.ACTIVE);
    private static final SprintDto SPRINT = new SprintDto(5L, 1L, "Sprint 5", "Goal",
            SprintStatus.PLANNED, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 14));

    @Mock
    private SprintService sprintService;
    @Mock
    private ProjectService projectService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // Same as the running app: dates arrive as yyyy-MM-dd from <input type="date">.
        DefaultFormattingConversionService conversion = new DefaultFormattingConversionService();
        DateTimeFormatterRegistrar dates = new DateTimeFormatterRegistrar();
        dates.setUseIsoFormat(true);
        dates.registerFormatters(conversion);

        mockMvc = MockMvcBuilders.standaloneSetup(new SprintPageController(sprintService, projectService))
                .setConversionService(conversion)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setViewResolvers(new InternalResourceViewResolver("/WEB-INF/views/", ".jsp"))
                .build();
    }

    @Test
    void list_ShouldReturnListViewWithProjectAndSprints() throws Exception {
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));
        when(sprintService.findByProject(1L)).thenReturn(List.of(SPRINT));

        mockMvc.perform(get("/projects/1/sprints"))
                .andExpect(status().isOk())
                .andExpect(view().name("sprint/list"))
                .andExpect(model().attribute("project", PROJECT))
                .andExpect(model().attribute("sprints", List.of(SPRINT)))
                .andExpect(model().attribute("canManage", true));
    }

    @Test
    void list_WithUnknownProject_ShouldNotCallSprintService() throws Exception {
        when(projectService.findById(9L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projects/9/sprints"))
                .andExpect(status().isNotFound());

        verify(sprintService, never()).findByProject(any());
    }

    @Test
    void newForm_ShouldReturnEmptyFormInCreateMode() throws Exception {
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));

        mockMvc.perform(get("/projects/1/sprints/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("sprint/form"))
                .andExpect(model().attribute("editMode", false))
                .andExpect(model().attributeExists("sprintForm"));
    }

    @Test
    void create_WithValidForm_ShouldRedirectWithFlashMessage() throws Exception {
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));
        when(sprintService.create(eq(1L), any(SprintFormDto.class))).thenReturn(SPRINT);

        mockMvc.perform(post("/projects/1/sprints/new")
                        .param("name", "Sprint 5")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-14"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/1/sprints"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void create_WithBlankName_ShouldReturnFormWithFieldError() throws Exception {
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));

        mockMvc.perform(post("/projects/1/sprints/new")
                        .param("name", " ")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-14"))
                .andExpect(status().isOk())
                .andExpect(view().name("sprint/form"))
                .andExpect(model().attributeHasFieldErrors("sprintForm", "name"));

        verify(sprintService, never()).create(any(), any());
    }

    @Test
    void create_WithEndBeforeStart_ShouldRejectEndDate() throws Exception {
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));

        mockMvc.perform(post("/projects/1/sprints/new")
                        .param("name", "Sprint 5")
                        .param("startDate", "2026-12-14")
                        .param("endDate", "2026-12-01"))
                .andExpect(status().isOk())
                .andExpect(view().name("sprint/form"))
                .andExpect(model().attributeHasFieldErrors("sprintForm", "endDate"));

        verify(sprintService, never()).create(any(), any());
    }

    @Test
    void create_WithSameStartAndEnd_ShouldRejectEndDate() throws Exception {
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));

        mockMvc.perform(post("/projects/1/sprints/new")
                        .param("name", "Sprint 5")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-01"))
                .andExpect(model().attributeHasFieldErrors("sprintForm", "endDate"));
    }

    @Test
    void create_WhenServiceReportsConflict_ShouldReturnFormWithFormError() throws Exception {
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));
        when(sprintService.create(eq(1L), any(SprintFormDto.class)))
                .thenThrow(new ConflictException("Name already used"));

        mockMvc.perform(post("/projects/1/sprints/new")
                        .param("name", "Sprint 5")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-14"))
                .andExpect(status().isOk())
                .andExpect(view().name("sprint/form"))
                .andExpect(model().attribute("formErrors", List.of("Name already used")));
    }

    @Test
    void editForm_ShouldFillFormFromSprint() throws Exception {
        when(sprintService.findById(5L)).thenReturn(Optional.of(SPRINT));
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));

        mockMvc.perform(get("/sprints/5/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("sprint/form"))
                .andExpect(model().attribute("editMode", true))
                .andExpect(model().attribute("sprintForm",
                        new SprintFormDto("Sprint 5", "Goal", SPRINT.startDate(), SPRINT.endDate())));
    }

    @Test
    void update_WithValidForm_ShouldRedirectWithFlashMessage() throws Exception {
        when(sprintService.findById(5L)).thenReturn(Optional.of(SPRINT));
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));
        when(sprintService.update(eq(5L), any(SprintFormDto.class))).thenReturn(SPRINT);

        mockMvc.perform(post("/sprints/5/edit")
                        .param("name", "Sprint 5")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-14"))
                .andExpect(redirectedUrl("/projects/1/sprints"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void update_WithEndBeforeStart_ShouldReturnFormInEditMode() throws Exception {
        when(sprintService.findById(5L)).thenReturn(Optional.of(SPRINT));
        when(projectService.findById(1L)).thenReturn(Optional.of(PROJECT));

        mockMvc.perform(post("/sprints/5/edit")
                        .param("name", "Sprint 5")
                        .param("startDate", "2026-12-14")
                        .param("endDate", "2026-12-01"))
                .andExpect(view().name("sprint/form"))
                .andExpect(model().attribute("editMode", true))
                .andExpect(model().attributeHasFieldErrors("sprintForm", "endDate"));
    }

    @Test
    void start_ShouldRedirectWithSuccessFlash() throws Exception {
        when(sprintService.findById(5L)).thenReturn(Optional.of(SPRINT));

        mockMvc.perform(post("/sprints/5/start"))
                .andExpect(redirectedUrl("/projects/1/sprints"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(sprintService).start(5L);
    }

    @Test
    void start_WhenAnotherSprintIsActive_ShouldRedirectWithErrorFlash() throws Exception {
        when(sprintService.findById(5L)).thenReturn(Optional.of(SPRINT));
        when(sprintService.start(5L)).thenThrow(new ConflictException("Already an active sprint"));

        mockMvc.perform(post("/sprints/5/start"))
                .andExpect(redirectedUrl("/projects/1/sprints"))
                .andExpect(flash().attribute("errorMessage", "Already an active sprint"));
    }

    @Test
    void complete_ShouldRedirectWithSuccessFlash() throws Exception {
        when(sprintService.findById(5L)).thenReturn(Optional.of(SPRINT));

        mockMvc.perform(post("/sprints/5/complete"))
                .andExpect(redirectedUrl("/projects/1/sprints"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(sprintService).complete(5L);
    }

    @Test
    void controller_ShouldBeAPageControllerActiveOnlyInMockProfile() {
        assertThat(SprintPageController.class.isAnnotationPresent(Controller.class)).isTrue();
        assertThat(SprintPageController.class.getAnnotation(Profile.class).value())
                .containsExactly("mock");
    }
}

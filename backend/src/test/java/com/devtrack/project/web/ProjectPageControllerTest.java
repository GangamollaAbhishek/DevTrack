package com.devtrack.project.web;
 
import com.devtrack.common.exception.ConflictException;

import com.devtrack.common.exception.GlobalExceptionHandler;

import com.devtrack.issue.api.ProjectSearchCriteria;

import com.devtrack.project.api.CreateProjectRequest;

import com.devtrack.project.api.ProjectDto;

import com.devtrack.project.api.ProjectService;

import com.devtrack.project.api.ProjectStatus;

import com.devtrack.project.api.UpdateProjectRequest;

import com.devtrack.user.api.UserDto;

import com.devtrack.user.api.UserService;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.context.annotation.Profile;

import org.springframework.data.domain.Page;

import org.springframework.data.domain.PageImpl;

import org.springframework.data.domain.PageRequest;

import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Controller;

import org.springframework.test.web.servlet.MockMvc;

import org.springframework.test.web.servlet.MvcResult;

import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.servlet.view.InternalResourceViewResolver;
 
import java.util.List;

import java.util.Map;

import java.util.Optional;
 
import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.ArgumentMatchers.any;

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
 
/**

* Tests for {@link ProjectPageController}.

* Uses a standalone MockMvc, so no Spring context or profile is needed.

*/

@ExtendWith(MockitoExtension.class)

class ProjectPageControllerTest {
 
    private static final ProjectDto DT =

            new ProjectDto(1L, "DT", "DevTrack Core", "Main app", 2L, ProjectStatus.ACTIVE);
 
    private static final UserDto ADMIN_USER =

            new UserDto(1L, "Admin User", "admin@devtrack.local", UserDto.ADMIN, true);
 
    private static final UserDto PM_USER =

            new UserDto(2L, "PM User", "pm@devtrack.local", UserDto.PROJECT_MANAGER, true);
 
    private static final UserDto DEV_USER =

            new UserDto(3L, "Dev User", "dev@devtrack.local", UserDto.DEVELOPER, true);
 
    private static final UserDto INACTIVE_PM =

            new UserDto(4L, "Old PM", "oldpm@devtrack.local", UserDto.PROJECT_MANAGER, false);
 
    @Mock

    private ProjectService projectService;
 
    @Mock

    private UserService userService;
 
    private MockMvc mockMvc;
 
    @BeforeEach

    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new ProjectPageController(projectService, userService))

                .setControllerAdvice(new GlobalExceptionHandler())

                .setViewResolvers(new InternalResourceViewResolver("/WEB-INF/views/", ".jsp"))

                .build();

    }
 
    // ---------- list, search and paging ----------
 
    @Test

    void list_ShouldReturnFirstPageWithDefaults() throws Exception {

        PageRequest pageable = PageRequest.of(0, 10, Sort.by("projectKey"));

        Page<ProjectDto> page = new PageImpl<>(List.of(DT), pageable, 1);

        when(projectService.search(new ProjectSearchCriteria(null, null), pageable)).thenReturn(page);
 
        mockMvc.perform(get("/projects"))

                .andExpect(status().isOk())

                .andExpect(view().name("project/list"))

                .andExpect(model().attribute("projects", page));

    }
 
    @Test

    void list_ShouldPassSearchTextStatusAndPagingToService() throws Exception {

        PageRequest pageable = PageRequest.of(1, 5, Sort.by("projectKey"));

        Page<ProjectDto> page = new PageImpl<>(List.of(), pageable, 6);

        when(projectService.search(new ProjectSearchCriteria("web", ProjectStatus.ACTIVE), pageable))

                .thenReturn(page);
 
        mockMvc.perform(get("/projects")

                        .param("q", "web")

                        .param("status", "ACTIVE")

                        .param("page", "1")

                        .param("size", "5"))

                .andExpect(status().isOk())

                .andExpect(view().name("project/list"))

                .andExpect(model().attribute("q", "web"))

                .andExpect(model().attribute("status", ProjectStatus.ACTIVE))

                .andExpect(model().attribute("projects", page));

    }
 
    @Test

    void list_WithEmptyStatusParameter_ShouldMeanAllStatuses() throws Exception {

        PageRequest pageable = PageRequest.of(0, 10, Sort.by("projectKey"));

        Page<ProjectDto> page = new PageImpl<>(List.of(DT), pageable, 1);

        when(projectService.search(new ProjectSearchCriteria(null, null), pageable)).thenReturn(page);
 
        mockMvc.perform(get("/projects").param("status", ""))

                .andExpect(status().isOk())

                .andExpect(view().name("project/list"));

    }
 
    // ---------- create ----------
 
    @Test

    void newForm_ShouldShowEmptyFormWithEligibleOwnerChoices() throws Exception {

        when(userService.findAll()).thenReturn(List.of(ADMIN_USER, PM_USER, DEV_USER, INACTIVE_PM));
 
        mockMvc.perform(get("/projects/new"))

                .andExpect(status().isOk())

                .andExpect(view().name("project/form"))

                .andExpect(model().attributeExists("projectForm"))

                .andExpect(model().attribute("users", List.of(ADMIN_USER, PM_USER)))

                .andExpect(model().attribute("editMode", false));

    }
 
    @Test

    void create_WithValidData_ShouldRedirectToListWithFlashMessage() throws Exception {

        CreateProjectRequest request = new CreateProjectRequest("NEW", "New Project", "About it", 2L, null);

        when(projectService.create(request))

                .thenReturn(new ProjectDto(4L, "NEW", "New Project", "About it", 2L, ProjectStatus.ACTIVE));
 
        mockMvc.perform(post("/projects/new")

                        .param("key", "NEW")

                        .param("name", "New Project")

                        .param("description", "About it")

                        .param("ownerId", "2"))

                .andExpect(status().is3xxRedirection())

                .andExpect(redirectedUrl("/projects"))

                .andExpect(flash().attribute("successMessage", "Project NEW created."));

    }
 
    @Test

    void create_WithInvalidData_ShouldShowFieldErrorsAndKeepTypedValues() throws Exception {

        MvcResult result = mockMvc.perform(post("/projects/new")

                        .param("key", "dt")

                        .param("name", "ab")

                        .param("description", "Typed text"))

                .andExpect(status().isOk())

                .andExpect(view().name("project/form"))

                .andExpect(model().attributeHasFieldErrors("projectForm", "key", "name", "ownerId"))

                .andReturn();
 
        ProjectForm kept = (ProjectForm) result.getModelAndView().getModel().get("projectForm");

        assertThat(kept.getKey()).isEqualTo("dt");

        assertThat(kept.getName()).isEqualTo("ab");

        assertThat(kept.getDescription()).isEqualTo("Typed text");
 
        @SuppressWarnings("unchecked")

        Map<String, String> fieldErrors =

                (Map<String, String>) result.getModelAndView().getModel().get("fieldErrors");

        assertThat(fieldErrors).containsKeys("key", "name", "ownerId");

        assertThat(fieldErrors.get("key")).contains("uppercase");
 
        verify(projectService, never()).create(any());

    }
 
    @Test

    void create_WithBlankFields_ShouldReportRequiredOnceEach() throws Exception {

        MvcResult result = mockMvc.perform(post("/projects/new")

                        .param("key", "   ")

                        .param("name", "")

                        .param("ownerId", ""))

                .andExpect(view().name("project/form"))

                .andReturn();
 
        @SuppressWarnings("unchecked")

        Map<String, String> fieldErrors =

                (Map<String, String>) result.getModelAndView().getModel().get("fieldErrors");

        assertThat(fieldErrors).containsEntry("key", "Key is required")

                .containsEntry("name", "Name is required")

                .containsEntry("ownerId", "Owner is required");

    }
 
    @Test

    void create_WithDuplicateKey_ShouldShowServerMessageNextToKeyField() throws Exception {

        String serverMessage = "Project key 'DT' already exists. Please choose a different key.";

        CreateProjectRequest request = new CreateProjectRequest("DT", "Another Name", null, 2L, null);

        when(projectService.create(request)).thenThrow(new ConflictException(serverMessage));
 
        MvcResult result = mockMvc.perform(post("/projects/new")

                        .param("key", "DT")

                        .param("name", "Another Name")

                        .param("ownerId", "2"))

                .andExpect(status().isOk())

                .andExpect(view().name("project/form"))

                .andExpect(model().attributeHasFieldErrors("projectForm", "key"))

                .andReturn();
 
        @SuppressWarnings("unchecked")

        Map<String, String> fieldErrors =

                (Map<String, String>) result.getModelAndView().getModel().get("fieldErrors");

        assertThat(fieldErrors).containsEntry("key", serverMessage);
 
        ProjectForm kept = (ProjectForm) result.getModelAndView().getModel().get("projectForm");

        assertThat(kept.getName()).isEqualTo("Another Name");

    }
 
    // ---------- edit ----------
 
    @Test

    void editForm_ShouldShowPrefilledFormInEditMode() throws Exception {

        when(projectService.findById(1L)).thenReturn(Optional.of(DT));
 
        MvcResult result = mockMvc.perform(get("/projects/1/edit"))

                .andExpect(status().isOk())

                .andExpect(view().name("project/form"))

                .andExpect(model().attribute("editMode", true))

                .andExpect(model().attribute("projectId", 1L))

                .andReturn();
 
        ProjectForm form = (ProjectForm) result.getModelAndView().getModel().get("projectForm");

        assertThat(form.getKey()).isEqualTo("DT");

        assertThat(form.getName()).isEqualTo("DevTrack Core");

        assertThat(form.getOwnerId()).isEqualTo(2L);

    }
 
    @Test

    void editForm_WithUnknownProject_ShouldReturn404Page() throws Exception {

        when(projectService.findById(99L)).thenReturn(Optional.empty());
 
        mockMvc.perform(get("/projects/99/edit"))

                .andExpect(status().isNotFound())

                .andExpect(view().name("error/404"));

    }
 
    @Test

    void update_WithValidData_ShouldRedirectToListWithFlashMessage() throws Exception {

        UpdateProjectRequest request = new UpdateProjectRequest("DT", "Renamed", null, 2L);

        when(projectService.update(1L, request))

                .thenReturn(new ProjectDto(1L, "DT", "Renamed", null, 2L, ProjectStatus.ACTIVE));
 
        mockMvc.perform(post("/projects/1/edit")

                        .param("key", "DT")

                        .param("name", "Renamed")

                        .param("ownerId", "2"))

                .andExpect(status().is3xxRedirection())

                .andExpect(redirectedUrl("/projects"))

                .andExpect(flash().attribute("successMessage", "Project DT updated."));

    }
 
    @Test

    void update_WithInvalidData_ShouldShowFieldErrorsInEditMode() throws Exception {

        mockMvc.perform(post("/projects/1/edit")

                        .param("key", "DT")

                        .param("name", "x")

                        .param("ownerId", "2"))

                .andExpect(status().isOk())

                .andExpect(view().name("project/form"))

                .andExpect(model().attributeHasFieldErrors("projectForm", "name"))

                .andExpect(model().attribute("editMode", true))

                .andExpect(model().attribute("projectId", 1L));

    }
 
    @Test

    void update_OfArchivedProject_ShouldShowServerMessageOnTheForm() throws Exception {

        String serverMessage = "Project OPS is archived and cannot be edited.";

        UpdateProjectRequest request = new UpdateProjectRequest("OPS", "Legacy Ops", null, 1L);

        when(projectService.update(3L, request)).thenThrow(new ConflictException(serverMessage));
 
        mockMvc.perform(post("/projects/3/edit")

                        .param("key", "OPS")

                        .param("name", "Legacy Ops")

                        .param("ownerId", "1"))

                .andExpect(status().isOk())

                .andExpect(view().name("project/form"))

                .andExpect(model().attribute("errorMessage", serverMessage))

                .andExpect(model().attribute("editMode", true));

    }
 
    @Test

    void controller_ShouldBeAPageControllerForRealAndMockProfiles() {

        assertThat(ProjectPageController.class.isAnnotationPresent(Controller.class)).isTrue();

        assertThat(ProjectPageController.class.isAnnotationPresent(Profile.class)).isFalse();

    }

}
 
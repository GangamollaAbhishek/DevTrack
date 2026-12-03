package com.devtrack.project.web;
 
import com.devtrack.common.exception.ConflictException;

import com.devtrack.common.exception.ResourceNotFoundException;

import com.devtrack.common.util.FormErrors;

import com.devtrack.issue.api.ProjectSearchCriteria;

import com.devtrack.project.api.CreateProjectRequest;

import com.devtrack.project.api.ProjectDto;

import com.devtrack.project.api.ProjectService;

import com.devtrack.project.api.ProjectStatus;

import com.devtrack.project.api.UpdateProjectRequest;

import com.devtrack.user.api.UserDto;

import com.devtrack.user.api.UserService;

import jakarta.validation.Valid;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;

import org.springframework.data.domain.PageRequest;

import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.validation.BindingResult;

import org.springframework.web.bind.WebDataBinder;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.InitBinder;

import org.springframework.web.bind.annotation.ModelAttribute;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
 
import java.util.List;
 
/**

* Page controller for project pages: list with search and paging, and the

* create and edit form. Thin by rule: it reads request data, calls the

* service, fills the model and returns a view name.

* See docs/team-guidelines/thin-controllers.md.

*

* <p>One deliberate exception to "no try/catch": a duplicate project key

* ({@link ConflictException}) is caught in the two form POST methods so the

* server message appears next to the key field instead of on the 500 page.

*/

@Controller

@RequestMapping("/projects")

public class ProjectPageController {
 
    private static final String LIST_VIEW = "project/list";

    private static final String FORM_VIEW = "project/form";

    private static final String REDIRECT_LIST = "redirect:/projects";
 
    private final ProjectService projectService;

    private final UserService userService;
 
    public ProjectPageController(ProjectService projectService, UserService userService) {

        this.projectService = projectService;

        this.userService = userService;

    }
 
    /** Trims text fields and turns blank text into null, so "required" is reported once. */

    @InitBinder

    void trimText(WebDataBinder binder) {

        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));

    }
 
    @GetMapping

    public String list(@RequestParam(name = "q", required = false) String q,

                       @RequestParam(name = "status", required = false) ProjectStatus status,

                       @RequestParam(name = "page", defaultValue = "0") int page,

                       @RequestParam(name = "size", defaultValue = "10") int size,

                       Model model) {

        int safePage = Math.max(page, 0);

        int safeSize = Math.min(Math.max(size, 1), 50);

        model.addAttribute("projects",

                projectService.search(

                        new ProjectSearchCriteria(q, status),

                        PageRequest.of(safePage, safeSize, Sort.by("projectKey"))));

        model.addAttribute("q", q);

        model.addAttribute("status", status);

        return LIST_VIEW;

    }
 
    @GetMapping("/new")

    public String newForm(Model model) {

        model.addAttribute("projectForm", new ProjectForm());

        return showForm(model, null, false, null);

    }
 
    @PostMapping("/new")

    public String create(@Valid @ModelAttribute("projectForm") ProjectForm form,

                         BindingResult result,

                         Model model,

                         RedirectAttributes flash) {

        if (!result.hasErrors()) {

            try {

                ProjectDto created = projectService.create(

                        new CreateProjectRequest(

                                form.getKey(),

                                form.getName(),

                                form.getDescription(),

                                form.getOwnerId(),

                                null));

                flash.addFlashAttribute("successMessage", "Project " + created.key() + " created.");

                return REDIRECT_LIST;

            } catch (ConflictException e) {

                result.rejectValue("key", "project.key.duplicate", e.getMessage());

            }

        }

        return showForm(model, result, false, null);

    }
 
    @GetMapping("/{id}/edit")

    public String editForm(@PathVariable("id") Long id, Model model) {

        ProjectDto project = projectService.findById(id)

                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));

        model.addAttribute("projectForm", ProjectForm.from(project));

        return showForm(model, null, true, id);

    }
 
    @PostMapping("/{id}/edit")

    public String update(@PathVariable("id") Long id,

                         @Valid @ModelAttribute("projectForm") ProjectForm form,

                         BindingResult result,

                         Model model,

                         RedirectAttributes flash) {

        if (!result.hasErrors()) {

            try {

                ProjectDto updated = projectService.update(

                        id,

                        new UpdateProjectRequest(

                                form.getKey(),

                                form.getName(),

                                form.getDescription(),

                                form.getOwnerId()));

                flash.addFlashAttribute("successMessage", "Project " + updated.key() + " updated.");

                return REDIRECT_LIST;

            } catch (ConflictException e) {

                model.addAttribute("errorMessage", e.getMessage());

            }

        }

        return showForm(model, result, true, id);

    }
 
    /** Adds what the form page always needs and returns its view name. */

    private String showForm(Model model, BindingResult result, boolean editMode, Long projectId) {

        model.addAttribute("users", ownerChoices());

        model.addAttribute("editMode", editMode);

        model.addAttribute("projectId", projectId);

        if (result != null) {

            model.addAttribute("fieldErrors", FormErrors.from(result));

        }

        return FORM_VIEW;

    }
 
    private List<UserDto> ownerChoices() {

        return userService.findAll().stream()

                .filter(u -> u.active()
&& (UserDto.ADMIN.equals(u.role())

                        || UserDto.PROJECT_MANAGER.equals(u.role())))

                .toList();

    }

}
 
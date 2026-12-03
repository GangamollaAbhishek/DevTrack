package com.devtrack.sprint.web;

import com.devtrack.common.exception.BadRequestException;
import com.devtrack.common.exception.ConflictException;
import com.devtrack.common.exception.ResourceNotFoundException;
import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectService;
import com.devtrack.sprint.api.SprintDto;
import com.devtrack.sprint.api.SprintFormDto;
import com.devtrack.sprint.api.SprintService;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Page controller for the sprint list and the sprint create/edit form.
 * Thin by rule: it reads the request, calls the service, fills the model and
 * returns a view name. Routes follow docs/api-documentation/sprint-backlog-board-contract.md.
 *
 * <p>TODO(T3-M1): {@code @Profile("mock")} is here only because no real
 * {@link SprintService} exists outside the mock profile yet. Delete the
 * {@code @Profile} line when a {@code SprintServiceImpl} marked
 * {@code @Profile("!mock")} is added.
 *
 * <p>TODO(T1): {@code canManage} is always true until roles are available.
 */
@Controller
@Profile("mock")
public class SprintPageController {

    static final String LIST_VIEW = "sprint/list";
    static final String FORM_VIEW = "sprint/form";
    static final String FORM_ATTRIBUTE = "sprintForm";

    private final SprintService sprintService;
    private final ProjectService projectService;

    public SprintPageController(SprintService sprintService, ProjectService projectService) {
        this.sprintService = sprintService;
        this.projectService = projectService;
    }

    @GetMapping("/projects/{pid}/sprints")
    public String list(@PathVariable("pid") Long projectId, Model model) {
        model.addAttribute("project", findProject(projectId));
        model.addAttribute("sprints", sprintService.findByProject(projectId));
        model.addAttribute("canManage", true);
        return LIST_VIEW;
    }

    @GetMapping("/projects/{pid}/sprints/new")
    public String newForm(@PathVariable("pid") Long projectId, Model model) {
        model.addAttribute("project", findProject(projectId));
        model.addAttribute(FORM_ATTRIBUTE, new SprintFormDto(null, null, null, null));
        model.addAttribute("editMode", false);
        return FORM_VIEW;
    }

    @PostMapping("/projects/{pid}/sprints/new")
    public String create(@PathVariable("pid") Long projectId,
                         @Valid @ModelAttribute(FORM_ATTRIBUTE) SprintFormDto form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        ProjectDto project = findProject(projectId);
        checkDates(form, result);
        if (!result.hasErrors()) {
            try {
                SprintDto created = sprintService.create(projectId, form);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Sprint \"" + created.name() + "\" was created.");
                return "redirect:/projects/" + projectId + "/sprints";
            } catch (ConflictException | BadRequestException ex) {
                result.reject("sprint.rejected", ex.getMessage());
            }
        }
        return backToForm(project, false, result, model);
    }

    @GetMapping("/sprints/{id}/edit")
    public String editForm(@PathVariable("id") Long sprintId, Model model) {
        SprintDto sprint = findSprint(sprintId);
        model.addAttribute("project", findProject(sprint.projectId()));
        model.addAttribute(FORM_ATTRIBUTE, new SprintFormDto(
                sprint.name(), sprint.goal(), sprint.startDate(), sprint.endDate()));
        model.addAttribute("sprintId", sprintId);
        model.addAttribute("editMode", true);
        return FORM_VIEW;
    }

    @PostMapping("/sprints/{id}/edit")
    public String update(@PathVariable("id") Long sprintId,
                         @Valid @ModelAttribute(FORM_ATTRIBUTE) SprintFormDto form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        SprintDto sprint = findSprint(sprintId);
        ProjectDto project = findProject(sprint.projectId());
        checkDates(form, result);
        if (!result.hasErrors()) {
            try {
                SprintDto updated = sprintService.update(sprintId, form);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Sprint \"" + updated.name() + "\" was updated.");
                return "redirect:/projects/" + sprint.projectId() + "/sprints";
            } catch (ConflictException | BadRequestException ex) {
                result.reject("sprint.rejected", ex.getMessage());
            }
        }
        model.addAttribute("sprintId", sprintId);
        return backToForm(project, true, result, model);
    }

    @PostMapping("/sprints/{id}/start")
    public String start(@PathVariable("id") Long sprintId, RedirectAttributes redirectAttributes) {
        SprintDto sprint = findSprint(sprintId);
        try {
            sprintService.start(sprintId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Sprint \"" + sprint.name() + "\" is now active.");
        } catch (ConflictException | BadRequestException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/projects/" + sprint.projectId() + "/sprints";
    }

    @PostMapping("/sprints/{id}/complete")
    public String complete(@PathVariable("id") Long sprintId, RedirectAttributes redirectAttributes) {
        SprintDto sprint = findSprint(sprintId);
        try {
            sprintService.complete(sprintId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Sprint \"" + sprint.name() + "\" was completed.");
        } catch (ConflictException | BadRequestException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/projects/" + sprint.projectId() + "/sprints";
    }

    /** Rule: the end date must be after the start date. Only checked when both dates were given. */
    private void checkDates(SprintFormDto form, BindingResult result) {
        if (form.startDate() != null && form.endDate() != null
                && !form.endDate().isAfter(form.startDate())) {
            result.rejectValue("endDate", "sprint.endBeforeStart",
                    "End date must be after the start date");
        }
    }

    /** Puts the form back on screen with one message per field for the JSP. */
    private String backToForm(ProjectDto project, boolean editMode, BindingResult result, Model model) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : result.getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        List<String> formErrors = result.getGlobalErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .toList();
        model.addAttribute("project", project);
        model.addAttribute("fieldErrors", fieldErrors);
        model.addAttribute("formErrors", formErrors);
        model.addAttribute("editMode", editMode);
        return FORM_VIEW;
    }

    private ProjectDto findProject(Long projectId) {
        return projectService.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project " + projectId + " was not found"));
    }

    private SprintDto findSprint(Long sprintId) {
        return sprintService.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint " + sprintId + " was not found"));
    }
}

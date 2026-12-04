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
import java.util.function.Function;
import java.util.function.Supplier;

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
        return save(findProject(projectId), form, result, model, redirectAttributes, null,
                () -> sprintService.create(projectId, form), "created");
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
        ProjectDto project = findProject(findSprint(sprintId).projectId());
        return save(project, form, result, model, redirectAttributes, sprintId,
                () -> sprintService.update(sprintId, form), "updated");
    }

    @PostMapping("/sprints/{id}/start")
    public String start(@PathVariable("id") Long sprintId, RedirectAttributes redirectAttributes) {
        return changeStatus(sprintId, redirectAttributes, sprintService::start, "is now active");
    }

    @PostMapping("/sprints/{id}/complete")
    public String complete(@PathVariable("id") Long sprintId, RedirectAttributes redirectAttributes) {
        return changeStatus(sprintId, redirectAttributes, sprintService::complete, "was completed");
    }

    /**
     * Shared by create and update: checks the dates, calls the service, then either
     * redirects with a flash message or puts the form back on screen with its errors.
     * {@code sprintId} is null when creating.
     */
    private String save(ProjectDto project, SprintFormDto form, BindingResult result, Model model,
                        RedirectAttributes redirectAttributes, Long sprintId,
                        Supplier<SprintDto> action, String doneWord) {
        checkDates(form, result);
        if (!result.hasErrors()) {
            try {
                SprintDto saved = action.get();
                redirectAttributes.addFlashAttribute("successMessage",
                        "Sprint \"" + saved.name() + "\" was " + doneWord + ".");
                return redirectToList(project.id());
            } catch (ConflictException | BadRequestException ex) {
                result.reject("sprint.rejected", ex.getMessage());
            }
        }
        if (sprintId != null) {
            model.addAttribute("sprintId", sprintId);
        }
        return backToForm(project, sprintId != null, result, model);
    }

    /** Shared by start and complete. */
    private String changeStatus(Long sprintId, RedirectAttributes redirectAttributes,
                                Function<Long, SprintDto> action, String doneText) {
        SprintDto sprint = findSprint(sprintId);
        try {
            action.apply(sprintId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Sprint \"" + sprint.name() + "\" " + doneText + ".");
        } catch (ConflictException | BadRequestException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return redirectToList(sprint.projectId());
    }

    private String redirectToList(Long projectId) {
        return "redirect:/projects/" + projectId + "/sprints";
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

package com.devtrack.project.web;

import com.devtrack.project.api.ProjectService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Page controller for project pages. Thin by rule: it calls the service,
 * fills the model and returns a view name. See docs/team-guidelines/thin-controllers.md.
 *
 * <p>TODO(T2-M1): {@code @Profile("mock")} is here only because no real
 * {@link ProjectService} exists outside the mock profile yet, and without one
 * the app would not start. Delete the {@code @Profile} line when a
 * {@code ProjectServiceImpl} marked {@code @Profile("!mock")} is added.
 */
@Controller
@Profile("mock")
@RequestMapping("/projects")
public class ProjectPageController {

    private final ProjectService projectService;

    public ProjectPageController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("projects", projectService.findAll());
        return "project/list";
    }
}

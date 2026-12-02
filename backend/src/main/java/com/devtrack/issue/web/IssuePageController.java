package com.devtrack.issue.web;

import com.devtrack.common.exception.ResourceNotFoundException;
import com.devtrack.issue.api.IssueService;
import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Page controller for issue pages. Thin by rule: it calls services,
 * fills the model and returns a view name. See docs/team-guidelines/thin-controllers.md.
 *
 * <p>TODO(T2-M1): {@code @Profile("mock")} is here only because no real
 * {@link IssueService} or {@link ProjectService} exists outside the mock
 * profile yet, and without them the app would not start. Delete the
 * {@code @Profile} line when real implementations marked
 * {@code @Profile("!mock")} are added.
 */
@Controller
@Profile("mock")
public class IssuePageController {

    private final IssueService issueService;
    private final ProjectService projectService;

    public IssuePageController(IssueService issueService, ProjectService projectService) {
        this.issueService = issueService;
        this.projectService = projectService;
    }

    /** Issues of one project (route from the agreed routes document). */
    @GetMapping("/projects/{pid}/issues")
    public String listByProject(@PathVariable("pid") Long projectId, Model model) {
        ProjectDto project = projectService.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        model.addAttribute("project", project);
        model.addAttribute("issues", issueService.findByProject(projectId));
        return "issue/list";
    }

    /**
     * All issues. Temporary: the sidebar links to /issues, but the routes
     * document has no such page yet (open question Q9 for T2-M1).
     */
    @GetMapping("/issues")
    public String listAll(Model model) {
        model.addAttribute("issues", issueService.findAll());
        return "issue/list";
    }
}

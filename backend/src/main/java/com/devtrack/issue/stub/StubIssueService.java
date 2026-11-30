package com.devtrack.issue.stub;

import com.devtrack.issue.api.IssueDto;
import com.devtrack.issue.api.IssueService;
import com.devtrack.issue.api.IssueStatus;
import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

import static com.devtrack.issue.api.IssueStatus.DONE;
import static com.devtrack.issue.api.IssueStatus.IN_PROGRESS;
import static com.devtrack.issue.api.IssueStatus.IN_REVIEW;
import static com.devtrack.issue.api.IssueStatus.TODO;

/**
 * In-memory {@link IssueService} for the {@code mock} profile.
 *
 * <p>20 issues across the 3 stub projects with mixed status, type and priority.
 * {@link #changeStatus} really updates the stored issue, so Board and Sprint
 * work can be tried end to end. Changes are lost on restart.
 *
 * <p>Status mix: 7 DONE, 4 IN_PROGRESS, 3 IN_REVIEW, 6 TODO.
 */
@Service
@Profile("mock")
public class StubIssueService implements IssueService {

    private final ConcurrentNavigableMap<Long, IssueDto> issues = new ConcurrentSkipListMap<>();
    private final ProjectService projectService;

    public StubIssueService(ProjectService projectService) {
        this.projectService = projectService;
        seed();
    }

    @Override
    public Optional<IssueDto> findById(Long id) {
        return Optional.ofNullable(issues.get(id));
    }

    @Override
    public List<IssueDto> findAll() {
        return List.copyOf(issues.values());
    }

    @Override
    public List<IssueDto> findByProject(Long projectId) {
        return issues.values().stream()
                .filter(i -> i.projectId().equals(projectId))
                .toList();
    }

    @Override
    public IssueDto changeStatus(Long issueId, IssueStatus newStatus) {
        IssueDto current = issues.get(issueId);
        if (current == null) {
            throw new NoSuchElementException("Issue not found: " + issueId);
        }
        boolean archived = projectService.findById(current.projectId())
                .map(ProjectDto::isArchived)
                .orElse(false);
        if (archived) {
            throw new IllegalStateException(
                    "Project is archived, so issue " + current.key() + " is read-only.");
        }
        IssueDto updated = current.withStatus(newStatus);
        issues.put(issueId, updated);
        return updated;
    }

    // ---- sample data (users: 1 Asha admin, 2 Ravi PM, 3 Sneha dev, 4 Vikram viewer) ----

    private void seed() {
        // Project 1: DT (active) - 9 issues
        add(1,  "DT-1",  1, "Set up project skeleton",          "Task",     "Medium",   DONE,        3L, 2L, 3,    null);
        add(2,  "DT-2",  1, "Login page with validation",       "Story",    "High",     DONE,        3L, 2L, 5,    null);
        add(3,  "DT-3",  1, "Build login form markup",          "Sub-task", "Medium",   DONE,        3L, 2L, 2,    2L);
        add(4,  "DT-4",  1, "User list with filters",           "Story",    "High",     IN_PROGRESS, 3L, 2L, 8,    null);
        add(5,  "DT-5",  1, "Pagination loses filter params",   "Bug",      "High",     IN_REVIEW,   2L, 3L, 3,    null);
        add(6,  "DT-6",  1, "Role-by-URL security matrix",      "Task",     "Critical", TODO,        1L, 2L, 5,    null);
        add(7,  "DT-7",  1, "Audit log table",                  "Story",    "Medium",   TODO,        null, 2L, 5,  null);
        add(8,  "DT-8",  1, "Session expiry redirect",          "Bug",      "Low",      TODO,        3L, 3L, 2,    null);
        add(9,  "DT-9",  1, "Controller tests for auth",        "Task",     "Medium",   IN_PROGRESS, 2L, 2L, 3,    null);

        // Project 2: WEB (active) - 7 issues
        add(10, "WEB-1", 2, "Landing page layout",              "Story",    "High",     DONE,        3L, 2L, 5,    null);
        add(11, "WEB-2", 2, "Responsive navbar at 360 px",      "Bug",      "Medium",   DONE,        3L, 3L, 2,    null);
        add(12, "WEB-3", 2, "Contact form",                     "Story",    "Medium",   IN_REVIEW,   3L, 2L, 5,    null);
        add(13, "WEB-4", 2, "Client-side form validation",      "Sub-task", "Low",      IN_PROGRESS, 3L, 2L, 2,    12L);
        add(14, "WEB-5", 2, "Chart.js dashboard cards",         "Story",    "High",     IN_PROGRESS, 2L, 2L, 8,    null);
        add(15, "WEB-6", 2, "Fix broken image paths",           "Bug",      "Critical", TODO,        3L, 3L, 1,    null);
        add(16, "WEB-7", 2, "Accessibility audit",              "Task",     "Medium",   TODO,        null, 3L, null, null);

        // Project 3: OPS (archived, read-only) - 4 issues
        add(17, "OPS-1", 3, "Migrate cron scripts",             "Task",     "Medium",   DONE,        1L, 1L, 3,    null);
        add(18, "OPS-2", 3, "Retire old backup job",            "Task",     "Low",      DONE,        1L, 1L, 2,    null);
        add(19, "OPS-3", 3, "Document server runbook",          "Task",     "Low",      IN_REVIEW,   2L, 1L, 2,    null);
        add(20, "OPS-4", 3, "Fix log rotation",                 "Bug",      "High",     TODO,        1L, 1L, 3,    null);
    }

    private void add(long id, String key, long projectId, String title, String type,
                     String priority, IssueStatus status, Long assigneeId, Long reporterId,
                     Integer storyPoints, Long parentIssueId) {
        issues.put(id, new IssueDto(id, key, projectId, title, type, priority, status,
                assigneeId, reporterId, storyPoints, parentIssueId));
    }
}

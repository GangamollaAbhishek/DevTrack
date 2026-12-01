# Thin Page Controllers

**Status:** Proposed. Not agreed until every reviewer below has answered Yes.
**Author:** T2-M2  **Reviewers:** T1-M2, T3-M2, T2-M1

## 1. The rule

A page controller method may do four things:

1. Read request parameters (path, query, form).
2. Call methods on a service interface from `<module>.api`.
3. Put the results on the `Model`.
4. Return a view name.

Everything else belongs in a service.

## 2. Allowed

- Return a view name as a `String`, for example `project/detail`.
- Return `redirect:/projects/5` after a successful POST (Post-Redirect-Get), after adding a flash message with `RedirectAttributes.addFlashAttribute("successMessage", ...)`.
- Return the form view name when `BindingResult.hasErrors()` is true.

## 3. Not allowed

- Business rules, status transitions, permission decisions or date calculations.
- Repository or database calls.
- `try`/`catch` for business errors. Services throw `ConflictException`, `ForbiddenException`, `ResourceNotFoundException` and so on. `GlobalExceptionHandler` turns them into an error page or JSON.
- Returning `ModelAndView`, HTML or JSON from a page controller.
- Building display data (owner name, counts, formatted dates). A service returns a ready view model.

**One exception:** `GET /attachments/{id}/download` streams a file and returns `ResponseEntity`.

## 4. Naming and placement

| Kind | Package | Class name | URLs |
|---|---|---|---|
| Page controller | `<module>.web` | `<Name>PageController` | Page routes, for example `/projects` |
| AJAX controller | `<module>.web.api` | `<Name>ApiController` | `/api/v1/...`, returns `ApiResult` |

## 5. Example

```java
@Controller
@RequestMapping("/projects")
public class ProjectPageController {

    private final ProjectService projectService;

    public ProjectPageController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public String list(ProjectFilter filter, Model model) {
        model.addAttribute("projects", projectService.search(filter));
        model.addAttribute("filter", filter);
        return "project/list";
    }

    @PostMapping("/new")
    public String create(@Valid ProjectForm form, BindingResult result,
                         RedirectAttributes flash, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("users", projectService.ownerChoices());
            return "project/form";
        }
        ProjectDetail created = projectService.create(form);
        flash.addFlashAttribute("successMessage", "Project created");
        return "redirect:/projects/" + created.id();
    }
}
```

## 6. Review checklist

- [ ] The method has no `if` about roles, dates or statuses (only `hasErrors()`).
- [ ] The method calls a service interface, never a repository.
- [ ] The method returns a `String` view name or `redirect:`.
- [ ] The model attribute names match `docs/api-documentation/project-issue-routes-and-view-models.md`.
- [ ] A MockMvc test checks the view name, the attribute names and the redirect target.
- [ ] The method is short (about 10 lines).

## 7. Sign-off

| Reviewer | Agreed (Yes/No) | Date | Comments |
|---|---|---|---|
| Author (T2-M2) | | | |
| T1-M2 | | | |
| T3-M2 | | | |
| T2-M1 | | | |

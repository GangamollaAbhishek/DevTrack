# Project and Issue Pages: Routes and View Models

**Status:** Proposed. Not agreed until T2-M1 has answered Yes.
**Author:** T2-M2  **Reviewer:** T2-M1

Type names in backticks (`ProjectListItem` and so on) are proposed. T2-M1 to confirm or rename.
After every redirect the page also receives the flash attributes `successMessage` and `errorMessage`.

## 1. Project pages

| Route | Method | View name | Model attributes |
|---|---|---|---|
| `/projects` | GET | `project/list` | `projects` (page of `ProjectListItem`), `filter` (`ProjectFilter`: `q`, `status`, `page`, `size`), `canCreate` |
| `/projects/new` | GET | `project/form` | `projectForm`, `users` (owner choices), `editMode` = false |
| `/projects/new` | POST | `project/form` on error, else `redirect:/projects/{id}` | as GET, on error |
| `/projects/{id}/edit` | GET | `project/form` | `projectForm` (prefilled), `users`, `editMode` = true |
| `/projects/{id}/edit` | POST | `project/form` on error, else `redirect:/projects/{id}` | as GET, on error |
| `/projects/{id}` | GET | `project/detail` | `project` (`ProjectDetail`), `issueCounts` (status to count), `activeSprint` (may be null), `canEdit`, `canArchive` |
| `/projects/{id}/archive` | POST | `redirect:/projects` | none |

## 2. Issue pages

| Route | Method | View name | Model attributes |
|---|---|---|---|
| `/projects/{pid}/issues` | GET | `issue/list` | `project`, `issues` (page of `IssueListItem`), `filter` (`IssueFilter`: `status`, `priority`, `type`, `assigneeId`, `label`, `q`, `sort`, `page`, `size`), `statuses`, `priorities`, `types`, `users`, `canCreate` |
| `/projects/{pid}/issues/new` | GET | `issue/form` | `issueForm`, `types`, `priorities`, `users`, `labels`, `editMode` = false |
| `/projects/{pid}/issues/new` | POST | `issue/form` on error, else `redirect:/issues/{id}` | as GET, on error |
| `/issues/{id}/edit` | GET | `issue/form` | `issueForm` (prefilled), `types`, `priorities`, `users`, `labels`, `editMode` = true |
| `/issues/{id}/edit` | POST | `issue/form` on error, else `redirect:/issues/{id}` | as GET, on error |
| `/issues/{id}` | GET | `issue/detail` | `issue` (`IssueDetail`), `comments`, `attachments`, `history`, `subTasks`, `allowedStatuses`, `canEdit`, `canDelete`, `canComment` |
| `/issues/{id}/status`, `/assignee`, `/priority` | POST | `redirect:/issues/{id}` | none |
| `/issues/{id}/comments` | POST | `redirect:/issues/{id}` | none |
| `/comments/{id}/edit`, `/comments/{id}/delete` | POST | `redirect:/issues/{issueId}` | none |
| `/issues/{id}/attachments` | POST (multipart) | `redirect:/issues/{id}` | none |
| `/attachments/{id}/download` | GET | streams the file (no view) | none |

JSON used by these pages: `GET /api/v1/users/search?q=&projectId=` (Team 1).

## 3. Form fields and rules

| Form | Field | Rule |
|---|---|---|
| Project | `key` | Required, 2 to 10 uppercase letters, unique, read-only on edit |
| Project | `name` | Required, 3 to 100 characters |
| Project | `description` | Optional, up to 1000 characters |
| Project | `ownerId` | Required, an active Project Manager or Admin |
| Issue | `title` | Required, 3 to 200 characters |
| Issue | `description` | Optional, up to 5000 characters |
| Issue | `typeId`, `priorityId` | Required (priority defaults to Medium) |
| Issue | `assigneeId` | Optional, an active member of the project |
| Issue | `labelIds` | Optional, multi-select |
| Issue | `dueDate` | Optional, not before today for new issues |
| Issue | `parentIssueId` | Only for the Sub-task type. The parent must be in the same project and not itself a sub-task |

## 4. Missing fields (ask T2-M1 now)

Fields that exist today on `main`:

- `ProjectDto`: `id`, `key`, `name`, `description`, `ownerId`, `status`
- `IssueDto`: `id`, `key`, `projectId`, `title`, `type`, `priority`, `status`, `assigneeId`, `reporterId`, `storyPoints`, `parentIssueId`

| Page | Needs | Missing today | Confirmed? |
|---|---|---|---|
| Project list | Owner name, open issue count, active sprint name | `ownerName`, `openIssueCount`, `activeSprintName` | |
| Project detail | Issue counts by status, active sprint, permissions | `issueCounts`, `activeSprint` (id, name), `createdAt`, `canEdit`, `canArchive` | |
| Project form | Owner choices | Query for eligible owners (active Project Managers and Admins) | |
| Issue list | Assignee name, updated date, labels | `assigneeName`, `updatedAt`, `labels` | |
| Issue form | Ids for type, priority, labels; due date; description; the lists to pick from | `typeId`, `priorityId`, `labelIds`, `dueDate`, `description`, lists of types, priorities, labels | |
| Issue detail | Description, reporter and assignee names, dates, labels, allowed next statuses | `description`, `reporterName`, `assigneeName`, `createdAt`, `updatedAt`, `dueDate`, `labels`, `allowedStatuses` | |
| Issue detail extras | Sub-tasks, comments, attachments, history | Contracts for `CommentService`, `AttachmentService`, `IssueHistoryService`; a way to list sub-tasks | |
| Board cards (T3-M2) | Version for optimistic locking | `version` on the issue | |

## 5. Questions for T2-M1

| # | Question | Answer |
|---|---|---|
| Q1 | Who builds the display-ready view models (`ProjectDetail`, `IssueDetail`, list items with names and counts)? Proposed: T2-M1's services return them. | |
| Q2 | Do you agree to the view-model and attribute names above? Please correct any that differ. | |
| Q3 | Paging format: Spring `Page<T>` or a custom wrapper? Which names does the JSP read? Does page numbering start at 0? | |
| Q4 | Which fields in section 4 are confirmed, with exact types? Do `type` and `priority` stay Strings, or become enums or id-and-name pairs? | |
| Q5 | Where do the lists for filters and forms come from (statuses, priorities, types, labels)? Fixed enums or a lookup service? | |
| Q6 | `allowedStatuses`: does `IssueService` return the allowed next statuses, or does the page get all four? | |
| Q7 | Permission flags (`canEdit`, `canArchive`, `canDelete`, `canComment`): will the service return them while Spring Security is not in the pom? | |
| Q8 | Please send the fields of the label, comment, attachment and history objects. | |
| Q9 | The sidebar links to `/issues` (all issues). Is there a global or "my issues" page, or should the link go? | |
| Q10 | The sidebar links to `/teams` and `/dashboard`. The plan uses `/admin/organizations` and `/projects/{pid}/reports`. Which is right? (T1-M2 and T3-M2 also.) | |
| Q11 | Routes the plan shows buttons for but never lists. Proposed: delete issue `POST /issues/{id}/delete`; add sub-task `GET /projects/{pid}/issues/new?parentIssueId={id}`; delete attachment `POST /attachments/{id}/delete`. Agree? | |
| Q12 | For a form post, should a 409 (duplicate key, invalid transition) return to the form with an error message? Today a 409 renders `error/500` and a 400 renders `error/404`. Who owns the change? | |

## 6. Sign-off

| Reviewer | Agreed (Yes/No) | Date | Comments |
|---|---|---|---|
| Author (T2-M2) | | | |
| T2-M1 | | | |

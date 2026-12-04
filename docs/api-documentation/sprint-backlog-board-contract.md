# Sprint, Backlog & Kanban Board Module Contract

This document defines the shared public contract for the **Sprint, Backlog, and Kanban Board** modules (`com.devtrack.sprint.api`, `com.devtrack.backlog.api`, `com.devtrack.board.api`), the AJAX `/api/v1` endpoints, and the agreed MVC page routes and view models with **T3-M2**.

---

## 1. Public Java Interfaces & DTOs

Other modules (Team 1 and Team 2) and web/REST controllers must depend **only** on `.api` packages—never on `entity`, `repository`, or `service` internals.

### `com.devtrack.sprint.api`

| Type | Kind | Purpose |
|---|---|---|
| `SprintStatus` | Enum | `PLANNED`, `ACTIVE`, `COMPLETED` |
| `SprintDto` | Record | Read-only sprint projection (`id`, `projectId`, `name`, `goal`, `status`, `startDate`, `endDate`) |
| `SprintFormDto` | Record | Validated create/update payload (`name` 3–60 chars, optional `goal` ≤ 300 chars, `startDate`, `endDate`) |
| `SprintSummaryDto` | Record | Sprint counts (`sprintId`, `totalIssues`, `completedIssues`, `totalStoryPoints`, `completedStoryPoints`) |
| `SprintService` | Interface | `findById`, `findByProject`, `findActiveByProject`, `create`, `update`, `start`, `complete`, `summary` |

### `com.devtrack.backlog.api`

| Type | Kind | Purpose |
|---|---|---|
| `BacklogItemDto` | Record | Ordered backlog entry (`id`, `projectId`, `issueId`, `position`, `issue` as `IssueDto`) |
| `BacklogOrderRequest` | Record | Validated reorder payload (`projectId`, `issueIds`) |
| `BacklogService` | Interface | `list(projectId)`, `reorder(BacklogOrderRequest)`, `addToSprint(sprintId, issueId)`, `removeFromSprint(sprintId, issueId)` |

### `com.devtrack.board.api`

| Type | Kind | Purpose |
|---|---|---|
| `BoardCardDto` | Record | Board card projection (`issueId`, `issueKey`, `title`, `priority`, `assigneeId`, `storyPoints`, `columnId`, `position`, `version`) |
| `BoardColumnDto` | Record | Status column (`id`, `statusId`, `name`, `sortOrder`, `wipLimit`, `cards`) |
| `BoardDto` | Record | Project board (`id`, `projectId`, `name`, `columns`) |
| `MoveCardRequest` | Record | Validated move payload (`columnId`, `position` ≥ 0, `version`) |
| `BoardService` | Interface | `getBoard(projectId)`, `moveCard(issueId, MoveCardRequest)` |

---

## 2. AJAX Endpoints (`/api/v1/...`)

All AJAX endpoints return the shared `ApiResult` JSON envelope (`success`, `data`, `error`, `timestamp`) handled by `GlobalExceptionHandler`.

| Method & Endpoint | Request Body | Success Response (`200 OK`) | Error Codes |
|---|---|---|---|
| `POST /api/v1/sprints/{id}/issues/{issueId}` | None | `ApiResult.ok(null)` | `400`, `401`, `403`, `404`, `409` |
| `DELETE /api/v1/sprints/{id}/issues/{issueId}` | None | `ApiResult.ok(null)` | `400`, `401`, `403`, `404`, `409` |
| `PUT /api/v1/backlog/order` | `{ "projectId": 10, "issueIds": [101, 102] }` | `ApiResult.ok(null)` | `400`, `401`, `403`, `404`, `409` |
| `PATCH /api/v1/board/cards/{issueId}/move` | `{ "columnId": 2, "position": 0, "version": 1 }` | `ApiResult.ok(BoardCardDto)` | `400`, `401`, `403`, `404`, `409` |

### Sample `PATCH /api/v1/board/cards/{issueId}/move` Responses

**Success (`200 OK`):**
```json
{
  "success": true,
  "data": {
    "issueId": 100,
    "issueKey": "DT-1",
    "title": "Setup DB",
    "priority": "HIGH",
    "assigneeId": 2,
    "storyPoints": 5,
    "columnId": 2,
    "position": 0,
    "version": 2
  },
  "error": null,
  "timestamp": "2026-12-02T06:30:00Z"
}
```

**Optimistic Locking Conflict (`409 CONFLICT`):**
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "CONFLICT",
    "message": "This card was changed by someone else. Refresh the board."
  },
  "timestamp": "2026-12-02T06:30:00Z"
}
```

---

## 3. Agreed MVC Page Routes & View Models (with T3-M2)

After redirects, pages receive flash attributes (`success` / `error`).

| Route | Method | JSP View | Model Attributes |
|---|---|---|---|
| `/projects/{pid}/sprints` | `GET` | `sprint/list` | `project`, `sprints` (`List<SprintDto>`), `canManage` |
| `/projects/{pid}/sprints/new` | `GET`, `POST` | `sprint/form` (or `redirect:/sprints/{id}`) | `project`, `sprintForm` (`SprintFormDto`), `editMode` (`false`) |
| `/sprints/{id}/edit` | `GET`, `POST` | `sprint/form` (or `redirect:/sprints/{id}`) | `project`, `sprintForm` (`SprintFormDto`), `editMode` (`true`) |
| `/sprints/{id}` | `GET` | `sprint/detail` | `sprint` (`SprintDto`), `sprintIssues` (`List<IssueDto>`), `summary` (`SprintSummaryDto`), `canManage` |
| `/sprints/{id}/start`, `/sprints/{id}/complete` | `POST` | `redirect:/sprints/{id}` | Flash message |
| `/projects/{pid}/backlog` | `GET` | `sprint/backlog` | `project`, `backlogIssues` (`List<BacklogItemDto>`), `plannedSprints` (`List<SprintDto>`), `canManage` |
| `/projects/{pid}/board` | `GET` | `board/board` | `project`, `board` (`BoardDto`), `activeSprint` (`SprintDto`, nullable), `filter`, `canMove` |

---

## 4. Cross-Team Approval Checklist

- [ ] **T3-M2** — Sprint, backlog, and Kanban board page routes, JSP view names, model attributes, and AJAX payloads agreed
- [ ] **Team 1 Lead** — Role/permission boundaries and `ApiResult` / `400, 401, 403, 404, 409` error handling approved
- [ ] **Team 2 Lead** — `SprintService.findActiveByProject` (for `project/detail`), `BoardCardDto.version` (optimistic locking), and `IssueService.changeStatus` integration approved

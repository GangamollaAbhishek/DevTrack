# DevTrack UI Rules

**Status:** Proposed, not yet agreed. Reviewers: T1-M2, T2-M2.

Items marked **(Confirm)** need a team decision or a check against the code.

## 1. Basics
- Screens are JSP. Use Bootstrap 5.3 first; add custom CSS only when Bootstrap cannot do the job.
- Load one Bootstrap version through a shared include. **(Confirm: local copy in `static/vendor` or CDN, and the include's path. `index.jsp` currently uses CDN version 5.3.3.)**
- Keep custom CSS in `backend/src/main/resources/static/css/devtrack.css`, loaded after Bootstrap. **(Confirm file name.)**
- Custom classes start with `dt-`. Avoid inline styles, and do not edit Bootstrap files.

## JSP File Naming Convention
- Use kebab-case for JSP filenames.
- Use lowercase letters.
- Separate multiple words with hyphens (-).
- Examples: `employee-list.jsp`, `user-profile.jsp`, `project-details.jsp`.

## 2. Colours

| Token | Value | Use |
|---|---|---|
| `--dt-primary` | `#1d4ed8` | Main actions |
| `--dt-primary-hover` | `#1e40af` | Hover and pressed main actions |
| `--dt-page-bg` | `#f8f9fa` | Page background |
| `--dt-muted` | `#555e68` | Secondary text |

Use Bootstrap's colours for success, warning, danger and information. These tokens do not recolour other Bootstrap components such as links or pagination.

## 3. Spacing
Use Bootstrap utilities (`m-*`, `p-*`, `g-*`).

| Place | Class |
|---|---|
| Page container | `container-fluid py-4 px-3 px-md-4` |
| Between page sections | `mb-4` |
| Between form fields | `mb-3` |
| Inside cards | `card-body p-3` |
| Between buttons | `d-flex flex-wrap gap-2` |
| Grid gaps | `row g-3` |

The one custom spacing class is `dt-form`, which limits form width.

## 4. Buttons

| Action | Classes |
|---|---|
| Main (Save, Create) | `btn dt-btn-primary` |
| Secondary (Cancel, Back) | `btn btn-outline-secondary` |
| Destructive (Delete, Deactivate) | `btn btn-danger` |
| Table row action | Add `btn-sm` to one of the above |

- Aim for one main button per form or dialog.
- Label buttons with a verb. Icon-only buttons need an `aria-label`.
- Set `type="button"` or `type="submit"`.
- Disable the submit button while a request is in progress, and enable it again on failure.

## 5. Starting CSS

```css
:root {
  --dt-primary: #1d4ed8;
  --dt-primary-hover: #1e40af;
  --dt-page-bg: #f8f9fa;
  --dt-muted: #555e68;
}

body { background-color: var(--dt-page-bg); }
.dt-muted { color: var(--dt-muted); }
.dt-form { max-width: 40rem; }

.dt-btn-primary {
  --bs-btn-color: #fff;
  --bs-btn-bg: var(--dt-primary);
  --bs-btn-border-color: var(--dt-primary);
  --bs-btn-hover-color: #fff;
  --bs-btn-hover-bg: var(--dt-primary-hover);
  --bs-btn-hover-border-color: var(--dt-primary-hover);
  --bs-btn-active-color: #fff;
  --bs-btn-active-bg: var(--dt-primary-hover);
  --bs-btn-active-border-color: var(--dt-primary-hover);
  --bs-btn-disabled-color: #fff;
  --bs-btn-disabled-bg: var(--dt-primary);
  --bs-btn-disabled-border-color: var(--dt-primary);
  --bs-btn-focus-shadow-rgb: 29, 78, 216;
}
```

## 6. Shared tags
Proposed location: `backend/src/main/webapp/WEB-INF/tags/`. Check for existing tags before creating new ones.

```jsp
<%@ taglib prefix="dt" tagdir="/WEB-INF/tags" %>
```

The attributes below are a proposed contract. Assign one owner to each tag. **(Confirm)**

| Tag | Use for | Proposed attributes (* = required) | Owner |
|---|---|---|---|
| `formField` | Labelled form inputs | `name`*, `label`*, `type` (default `text`), `value`, `required` (default `false`), `error`, `help` | TBC |
| `confirmModal` | Confirming destructive actions | `id`*, `title`*, `message`*, `action`*, `confirmLabel` (default `Confirm`) | TBC |
| `statusBadge` | Showing a status | `status`* | TBC |
| `pagination` | Paged lists | `currentPage`* (starts at 0), `totalPages`*, `baseUrl`* | TBC |

Example:

```jsp
<dt:formField name="title" label="Title" required="true" />
<dt:statusBadge status="${issue.status}" />
```

### Rules for all tags
- Escape dynamic text and attribute values with `<c:out>` or `fn:escapeXml`.
- Change a shared tag through a pull request and tell the other frontend members.

### formField
- Connect the label to the input with `for` and `id`. IDs must be unique on the page.
- Show errors with `is-invalid` and `invalid-feedback`, linked by `aria-describedby`.
- Never refill password fields.
- First version covers single-line inputs. Select and textarea support: **(Confirm)**.

### confirmModal
- Use the Bootstrap modal, which needs Bootstrap's JavaScript.
- Cancel is the safe choice. The confirm button uses `btn-danger`.
- Submit changes with POST, never a GET link. A different HTTP method, CSRF protection and how the login token is sent: **(Confirm with backend)**.

### statusBadge
- Always show the status as text, not colour alone.
- Proposed colours: To Do `text-bg-secondary`, In Progress `text-bg-info`, Done `text-bg-success`.
- Unknown values use `text-bg-secondary`.
- The final status list and values, including project, user and sprint statuses: **(Confirm)**.

### pagination
- Keep search, filter and sort settings when changing pages.
- Disable Previous and Next at the ends, and mark the current page with `aria-current="page"`.
- Hide it when there is only one page or none.
- Page numbers shown to users start at 1. Match the API's paging format in `docs/conventions.md`. **(Confirm)**

## 7. All screens
- Include loading, empty and error states.
- Check widths of 360, 768 and 1280 px.
- Label all form fields, support keyboard use and keep text readable.
- Hiding a button by role is for usability only. The backend must check permissions.

## 8. Sign-off

| Reviewer | Agreed (Yes/No) | Date | Comments |
| -------- | --------------- | ---- | -------- |
| Author   |                 |      |          |
| T1-M2    |                 |      |          |
| T2-M2    |                 |      |          |


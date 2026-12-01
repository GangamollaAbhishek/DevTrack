[text](<jsp-js-conventions .md>) [text](<thin-controllers .md>)# JSP and JavaScript Conventions

**Status:** Proposed. Not agreed until every reviewer below has answered Yes.
**Author:** T2-M2  **Reviewers:** T1-M2, T3-M2

These rules apply to every JSP page and every JavaScript file in DevTrack.
They extend `docs/ui-rules.md`, which covers colours, spacing, buttons and shared tags.

## 1. Folder map

```
backend/src/main/
├── resources/static/
│   ├── css/    layout.css, devtrack.css
│   ├── js/     common.js, plus one <module>.js per module
│   ├── img/
│   └── vendor/ bootstrap/, bootstrap-icons/, sortablejs/, chartjs/
└── webapp/WEB-INF/
    ├── views/<module>/   list.jsp, form.jsp, detail.jsp ...
    ├── views/layout/     header.jsp, sidebar.jsp, footer.jsp, flash.jsp
    ├── views/error/      403.jsp, 404.jsp, 500.jsp
    └── tags/             formField.tag, statusBadge.tag, confirmModal.tag, pagination.tag
```

- Files in `static/` are reached by URL without a prefix: `/css/devtrack.css`, `/js/issue.js`, `/vendor/bootstrap/...`.
- Do not use a `/resources/` prefix.
- The empty `views/common/` folder is not used. Shared fragments live in `views/layout/`.

## 2. JSP rules

| Rule | Detail |
|---|---|
| View folder | One folder per module. Lowercase, singular, same as the Java package: `project`, `issue`, `sprint`, `board`, `notification`, `report`. |
| View file name | lowerCamelCase, named for the page: `list.jsp`, `form.jsp`, `detail.jsp`, `backlog.jsp`. Create and edit share `form.jsp`. |
| View name in a controller | `<folder>/<file>` without `.jsp`, for example `issue/detail`. |
| Page variables | Each page sets `pageTitle` and `pageScript` (request scope) before including the header. `pageScript` is the module script name, for example `issue`. |
| Output | Use `<c:out>` or `fn:escapeXml` for every dynamic value. |
| No scriptlets | No `<% %>`, no inline `onclick`, no inline `<script>`. |
| IDs | kebab-case, starting with the page area: `issue-filter-status`. Unique on the page. |
| JavaScript hooks | `data-dt-*` attributes, for example `data-dt-issue-id`. Never use styling classes as hooks. |
| CSS classes | `dt-` plus kebab-case, for example `dt-board-column`. |
| Taglib prefixes | `c` core, `fn` functions, `fmt` formatting, `dt` our tags (`tagdir="/WEB-INF/tags"`). |
| Links | Always `<c:url value="/projects/${p.id}"/>`. |
| Flash messages | Attribute names are `successMessage` and `errorMessage` (what `flash.jsp` reads). |

## 3. JavaScript and CSS rules

| Rule | Detail |
|---|---|
| Files | `static/js/common.js` plus one `static/js/<module>.js` per module. A module script loads only on that module's pages. |
| Loading | `footer.jsp` loads the Bootstrap bundle, `common.js`, then `/js/${pageScript}.js`. |
| Names | Functions and variables in camelCase. File names lowercase, no hyphens (`issue.js`). |
| Start-up | One `DOMContentLoaded` handler per file, calling one function per behaviour, for example `initIssueFilters`. |
| AJAX | Only through `dtFetch` in `common.js`. It adds the CSRF header and unwraps the `{success, data, error}` envelope. |
| Failures | Show an inline error and restore the previous screen state. |
| CSS order | Bootstrap, then `layout.css`, then `devtrack.css`. `layout.css` holds the page shell only. `devtrack.css` holds the `--dt-*` tokens and `dt-` components. |
| Shared files | `common.js`, `layout.css`, `devtrack.css` and the shared tags change only through a pull request reviewed by T1-M2. |

## 4. Page frame (decision needed from T1-M2)

Today `header.jsp` is only a navbar. It does not open `html` or `head`, so no page can use it. Proposed:

1. `header.jsp` opens `html` and `head` (title from `pageTitle`, Bootstrap, `layout.css`, `devtrack.css`, CSRF meta tags), then writes the navbar.
2. `sidebar.jsp` is included by pages that need it.
3. `footer.jsp` writes the modal host and the scripts, then closes `body` and `html`.
4. Page skeleton: set variables, include header, include sidebar, `<main>` containing the flash include and the content, include footer.

Alternative: a layout tag. Decision: ____________________

## 5. Shared tags (owners needed)

| Tag | Owner | Date it will exist |
|---|---|---|
| `formField` | TBC | TBC |
| `statusBadge` | TBC | TBC |
| `pagination` | TBC | TBC |
| `confirmModal` | TBC | TBC |

Until a tag exists, pages use plain Bootstrap markup that follows `docs/ui-rules.md`.

## 6. Sign-off

| Reviewer | Agreed (Yes/No) | Date | Comments |
|---|---|---|---|
| Author (T2-M2) | | | |
| T1-M2 | | | |
| T3-M2 | | | |

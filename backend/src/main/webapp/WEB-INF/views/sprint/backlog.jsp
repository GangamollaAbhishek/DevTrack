<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%--
  Backlog page. View name: sprint/backlog.   Route: GET /projects/{pid}/backlog
  Model (see docs/api-documentation/sprint-backlog-board-contract.md):
    project         ProjectDto
    backlogIssues   List<BacklogItemDto>  (id, projectId, issueId, position, issue : IssueDto)
    plannedSprints  List<SprintDto>
    canManage       boolean
  AJAX used here:
    POST /api/v1/sprints/{id}/issues/{issueId}   add an issue to a sprint
    PUT  /api/v1/backlog/order                   {projectId, issueIds[]}
  Records are read with method calls, for example ${b.issue().title()}.
--%>
<c:set var="pageTitle" value="Backlog" scope="request"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle}"/> - DevTrack</title>
    <c:if test="${not empty _csrf}">
        <meta name="_csrf" content="${_csrf.token}">
        <meta name="_csrf_header" content="${_csrf.headerName}">
    </c:if>

    <link rel="stylesheet" href="<c:url value='/vendor/bootstrap/css/bootstrap.min.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/layout.css'/>">
</head>
<body class="d-flex flex-column min-vh-100">

    <jsp:include page="/WEB-INF/views/layout/header.jsp"/>

    <div class="app-layout flex-grow-1">
        <jsp:include page="/WEB-INF/views/layout/sidebar.jsp"/>

        <main class="app-content">
            <jsp:include page="/WEB-INF/views/layout/flash.jsp"/>

            <nav aria-label="breadcrumb">
                <ol class="breadcrumb">
                    <li class="breadcrumb-item"><a href="<c:url value='/projects'/>">Projects</a></li>
                    <li class="breadcrumb-item"><c:out value="${project.key()}"/></li>
                    <li class="breadcrumb-item active" aria-current="page">Backlog</li>
                </ol>
            </nav>

            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <h1 class="h3 mb-0"><c:out value="${project.key()}"/> - <c:out value="${project.name()}"/> backlog</h1>
                <div class="d-flex gap-2">
                    <a class="btn btn-outline-secondary btn-sm" href="<c:url value='/projects/${project.id()}/sprints'/>">Sprints</a>
                    <a class="btn btn-outline-primary btn-sm" href="<c:url value='/projects/${project.id()}/board'/>">Open board</a>
                </div>
            </div>

            <div id="dt-alert" class="alert d-none" role="alert"></div>

            <c:choose>
                <c:when test="${empty backlogIssues}">
                    <div class="alert alert-info" role="status">
                        The backlog is empty. Issues that are not in a sprint appear here.
                    </div>
                </c:when>
                <c:otherwise>
                    <c:if test="${canManage and empty plannedSprints}">
                        <div class="alert alert-secondary" role="status">
                            There is no planned sprint yet. Create one on the
                            <a href="<c:url value='/projects/${project.id()}/sprints/new'/>">sprints page</a>
                            to plan these issues.
                        </div>
                    </c:if>

                    <div class="table-responsive">
                        <table class="table table-hover align-middle bg-white" id="backlog-table"
                               data-project-id="${project.id()}">
                            <thead class="table-light">
                                <tr>
                                    <th scope="col">#</th>
                                    <th scope="col">Key</th>
                                    <th scope="col">Title</th>
                                    <th scope="col">Type</th>
                                    <th scope="col">Priority</th>
                                    <th scope="col">Points</th>
                                    <th scope="col">Assignee (id)</th>
                                    <c:if test="${canManage}"><th scope="col">Plan</th></c:if>
                                </tr>
                            </thead>
                            <tbody id="backlog-body">
                                <c:forEach var="b" items="${backlogIssues}">
                                    <tr data-issue-id="${b.issueId()}">
                                        <td class="text-muted dt-pos"><c:out value="${b.position()}"/></td>
                                        <td class="fw-semibold"><c:out value="${b.issue().key()}"/></td>
                                        <td><c:out value="${b.issue().title()}"/></td>
                                        <td><c:out value="${b.issue().type()}"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${b.issue().priority() eq 'Critical'}"><c:set var="pc" value="text-bg-danger"/></c:when>
                                                <c:when test="${b.issue().priority() eq 'High'}"><c:set var="pc" value="text-bg-warning"/></c:when>
                                                <c:when test="${b.issue().priority() eq 'Medium'}"><c:set var="pc" value="text-bg-primary"/></c:when>
                                                <c:otherwise><c:set var="pc" value="text-bg-secondary"/></c:otherwise>
                                            </c:choose>
                                            <span class="badge ${pc}"><c:out value="${b.issue().priority()}"/></span>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty b.issue().storyPoints()}"><c:out value="${b.issue().storyPoints()}"/></c:when>
                                                <c:otherwise>-</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty b.issue().assigneeId()}"><c:out value="${b.issue().assigneeId()}"/></c:when>
                                                <c:otherwise><span class="text-muted">Unassigned</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <c:if test="${canManage}">
                                            <td class="text-nowrap">
                                                <div class="btn-group btn-group-sm me-2" role="group" aria-label="Reorder ${b.issue().key()}">
                                                    <button type="button" class="btn btn-outline-secondary" data-move="up"
                                                            aria-label="Move ${b.issue().key()} up">&uarr;</button>
                                                    <button type="button" class="btn btn-outline-secondary" data-move="down"
                                                            aria-label="Move ${b.issue().key()} down">&darr;</button>
                                                </div>
                                                <c:if test="${not empty plannedSprints}">
                                                    <label class="visually-hidden" for="sprint-${b.issueId()}">Sprint for ${b.issue().key()}</label>
                                                    <select class="form-select form-select-sm d-inline-block w-auto" id="sprint-${b.issueId()}">
                                                        <c:forEach var="s" items="${plannedSprints}">
                                                            <option value="${s.id()}"><c:out value="${s.name()}"/></option>
                                                        </c:forEach>
                                                    </select>
                                                    <button type="button" class="btn btn-primary btn-sm" data-add="${b.issueId()}">Add to sprint</button>
                                                </c:if>
                                            </td>
                                        </c:if>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <p id="backlog-empty" class="alert alert-info d-none" role="status">
                        The backlog is empty. Issues that are not in a sprint appear here.
                    </p>
                </c:otherwise>
            </c:choose>
        </main>
    </div>

    <jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

    <script src="<c:url value='/vendor/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
    <script>
    (function () {
        var api = '<c:url value="/api/v1"/>';
        var table = document.getElementById('backlog-table');
        if (!table) { return; }
        var body = document.getElementById('backlog-body');
        var alertBox = document.getElementById('dt-alert');

        function show(type, text) {
            alertBox.className = 'alert alert-' + type;
            alertBox.textContent = text;
        }
        function headers() {
            var h = {'Content-Type': 'application/json', 'Accept': 'application/json'};
            var t = document.querySelector('meta[name=_csrf]');
            var n = document.querySelector('meta[name=_csrf_header]');
            if (t && n) { h[n.content] = t.content; }
            return h;
        }
        function call(method, url, payload) {
            return fetch(url, {method: method, headers: headers(), credentials: 'same-origin',
                               body: payload ? JSON.stringify(payload) : undefined})
                .then(function (r) {
                    return r.json().catch(function () {
                        return {success: false, error: {message: 'Unexpected response (' + r.status + ')'}};
                    });
                });
        }
        function renumber() {
            var rows = body.querySelectorAll('tr');
            rows.forEach(function (r, i) { r.querySelector('.dt-pos').textContent = i; });
            document.getElementById('backlog-empty').classList.toggle('d-none', rows.length > 0);
            table.classList.toggle('d-none', rows.length === 0);
        }

        body.addEventListener('click', function (e) {
            var add = e.target.closest('[data-add]');
            var mv = e.target.closest('[data-move]');
            var row = e.target.closest('tr');
            if (add) {
                var issueId = add.getAttribute('data-add');
                var sprintId = row.querySelector('select').value;
                add.disabled = true;
                call('POST', api + '/sprints/' + sprintId + '/issues/' + issueId).then(function (res) {
                    if (res.success) {
                        row.remove(); renumber();
                        show('success', 'Issue added to the sprint.');
                    } else {
                        add.disabled = false;
                        show('danger', res.error ? res.error.message : 'Could not add the issue.');
                    }
                });
            } else if (mv) {
                var swapWith = mv.getAttribute('data-move') === 'up' ? row.previousElementSibling : row.nextElementSibling;
                if (!swapWith) { return; }
                var next = row.nextElementSibling, prev = row.previousElementSibling;
                if (mv.getAttribute('data-move') === 'up') { body.insertBefore(row, swapWith); }
                else { body.insertBefore(swapWith, row); }
                var ids = Array.prototype.map.call(body.querySelectorAll('tr'), function (r) {
                    return Number(r.getAttribute('data-issue-id'));
                });
                call('PUT', api + '/backlog/order', {projectId: Number(table.getAttribute('data-project-id')), issueIds: ids})
                    .then(function (res) {
                        if (res.success) { renumber(); show('success', 'Backlog order saved.'); }
                        else {
                            if (next) { body.insertBefore(row, next); } else if (prev) { prev.after(row); } else { body.appendChild(row); }
                            show('danger', res.error ? res.error.message : 'Could not save the order. Refresh the page.');
                        }
                    });
            }
        });
    })();
    </script>
</body>
</html>

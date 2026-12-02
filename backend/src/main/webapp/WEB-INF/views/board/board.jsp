<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%--
  Kanban board page. View name: board/board.   Route: GET /projects/{pid}/board
  Model (see docs/api-documentation/sprint-backlog-board-contract.md):
    project       ProjectDto
    board         BoardDto  (id, projectId, name, columns : BoardColumnDto[id, statusId, name, sortOrder, wipLimit, cards : BoardCardDto[]])
    activeSprint  SprintDto, may be null
    filter        current filter value, shown as text only
    canMove       boolean
  AJAX used here:
    PATCH /api/v1/board/cards/{issueId}/move   {columnId, position, version}  -> ApiResult<BoardCardDto>
    A 409 means someone else changed the card; the card is put back and a message is shown.
--%>
<c:set var="pageTitle" value="Board" scope="request"/>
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
    <style>
        .dt-board { display: flex; gap: 1rem; overflow-x: auto; align-items: flex-start; padding-bottom: .5rem; }
        .dt-col { flex: 0 0 18rem; max-width: 18rem; background: #f1f3f5; border-radius: .5rem; padding: .75rem; }
        .dt-col-cards { list-style: none; margin: 0; padding: 0; min-height: 3rem; display: grid; gap: .5rem; }
        .dt-card { background: #fff; border: 1px solid #dee2e6; border-radius: .4rem; padding: .6rem .7rem; }
        .dt-card[draggable="true"] { cursor: grab; }
        .dt-card.dt-dragging { opacity: .45; }
        .dt-col.dt-over { outline: 2px dashed #0d6efd; }
        @media (max-width: 768px) {
            .dt-board { flex-direction: column; overflow-x: visible; }
            .dt-col { flex: 1 1 auto; max-width: none; width: 100%; }
        }
    </style>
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
                    <li class="breadcrumb-item active" aria-current="page">Board</li>
                </ol>
            </nav>

            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <div>
                    <h1 class="h3 mb-1"><c:out value="${project.key()}"/> - <c:out value="${board.name()}"/></h1>
                    <c:choose>
                        <c:when test="${not empty activeSprint}">
                            <div class="text-muted small">
                                Active sprint: <strong><c:out value="${activeSprint.name()}"/></strong>
                                (<c:out value="${activeSprint.startDate()}"/> to <c:out value="${activeSprint.endDate()}"/>)
                                <c:if test="${not empty activeSprint.goal()}"> - <c:out value="${activeSprint.goal()}"/></c:if>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="text-muted small">No active sprint. Start a sprint to focus the team.</div>
                        </c:otherwise>
                    </c:choose>
                    <c:if test="${not empty filter}">
                        <div class="text-muted small">Filter: <c:out value="${filter}"/></div>
                    </c:if>
                </div>
                <div class="d-flex gap-2">
                    <a class="btn btn-outline-secondary btn-sm" href="<c:url value='/projects/${project.id()}/sprints'/>">Sprints</a>
                    <a class="btn btn-outline-primary btn-sm" href="<c:url value='/projects/${project.id()}/backlog'/>">Open backlog</a>
                </div>
            </div>

            <div id="dt-alert" class="alert d-none" role="alert"></div>

            <c:choose>
                <c:when test="${empty board.columns()}">
                    <div class="alert alert-info" role="status">This board has no columns yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="dt-board" id="dt-board" data-can-move="${canMove ? 'true' : 'false'}">
                        <c:forEach var="col" items="${board.columns()}">
                            <section class="dt-col" aria-labelledby="col-${col.id()}">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <h2 class="h6 mb-0" id="col-${col.id()}"><c:out value="${col.name()}"/></h2>
                                    <span class="badge text-bg-light dt-count"
                                          data-wip="${empty col.wipLimit() ? '' : col.wipLimit()}"><c:out value="${fn:length(col.cards())}"/><c:if test="${not empty col.wipLimit()}"> / <c:out value="${col.wipLimit()}"/></c:if></span>
                                </div>
                                <ul class="dt-col-cards" data-column-id="${col.id()}">
                                    <li class="text-muted small dt-empty ${empty col.cards() ? '' : 'd-none'}">No cards in this column.</li>
                                    <c:forEach var="card" items="${col.cards()}">
                                        <li class="dt-card" data-issue-id="${card.issueId()}" data-version="${card.version()}"
                                            data-key="${card.issueKey()}" draggable="${canMove ? 'true' : 'false'}">
                                            <div class="d-flex justify-content-between align-items-start">
                                                <strong><c:out value="${card.issueKey()}"/></strong>
                                                <c:choose>
                                                    <c:when test="${card.priority() eq 'Critical'}"><c:set var="pc" value="text-bg-danger"/></c:when>
                                                    <c:when test="${card.priority() eq 'High'}"><c:set var="pc" value="text-bg-warning"/></c:when>
                                                    <c:when test="${card.priority() eq 'Medium'}"><c:set var="pc" value="text-bg-primary"/></c:when>
                                                    <c:otherwise><c:set var="pc" value="text-bg-secondary"/></c:otherwise>
                                                </c:choose>
                                                <span class="badge ${pc}"><c:out value="${card.priority()}"/></span>
                                            </div>
                                            <div class="my-1"><c:out value="${card.title()}"/></div>
                                            <div class="d-flex justify-content-between small text-muted">
                                                <span>
                                                    <c:choose>
                                                        <c:when test="${not empty card.assigneeId()}">Assignee <c:out value="${card.assigneeId()}"/></c:when>
                                                        <c:otherwise>Unassigned</c:otherwise>
                                                    </c:choose>
                                                </span>
                                                <span>
                                                    <c:choose>
                                                        <c:when test="${not empty card.storyPoints()}"><c:out value="${card.storyPoints()}"/> pts</c:when>
                                                        <c:otherwise>- pts</c:otherwise>
                                                    </c:choose>
                                                </span>
                                            </div>
                                            <c:if test="${canMove}">
                                                <label class="visually-hidden" for="mv-${card.issueId()}">Move ${card.issueKey()} to column</label>
                                                <select class="form-select form-select-sm mt-2 dt-move" id="mv-${card.issueId()}">
                                                    <c:forEach var="opt" items="${board.columns()}">
                                                        <option value="${opt.id()}" ${opt.id() == col.id() ? 'selected' : ''}><c:out value="${opt.name()}"/></option>
                                                    </c:forEach>
                                                </select>
                                            </c:if>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </section>
                        </c:forEach>
                    </div>
                    <c:if test="${not canMove}">
                        <p class="text-muted small mt-2">You can view this board but not move cards.</p>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </main>
    </div>

    <jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

    <script src="<c:url value='/vendor/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
    <script>
    (function () {
        var api = '<c:url value="/api/v1"/>';
        var board = document.getElementById('dt-board');
        if (!board || board.getAttribute('data-can-move') !== 'true') { return; }
        var alertBox = document.getElementById('dt-alert');
        var dragging = null;

        function show(type, text) { alertBox.className = 'alert alert-' + type; alertBox.textContent = text; }
        function headers() {
            var h = {'Content-Type': 'application/json', 'Accept': 'application/json'};
            var t = document.querySelector('meta[name=_csrf]');
            var n = document.querySelector('meta[name=_csrf_header]');
            if (t && n) { h[n.content] = t.content; }
            return h;
        }
        function cardsOf(list) { return Array.prototype.slice.call(list.querySelectorAll(':scope > .dt-card')); }
        function refresh() {
            board.querySelectorAll('.dt-col').forEach(function (col) {
                var list = col.querySelector('.dt-col-cards');
                var n = cardsOf(list).length;
                list.querySelector('.dt-empty').classList.toggle('d-none', n > 0);
                var badge = col.querySelector('.dt-count');
                var wip = badge.getAttribute('data-wip');
                badge.textContent = wip ? n + ' / ' + wip : String(n);
                badge.className = 'badge dt-count ' + (wip && n > Number(wip) ? 'text-bg-danger' : 'text-bg-light');
            });
        }
        function syncSelect(card, list) {
            var s = card.querySelector('.dt-move');
            if (s) { s.value = list.getAttribute('data-column-id'); }
        }
        function moveCard(card, list, index) {
            var oldList = card.parentNode;
            var oldNext = card.nextSibling;
            var siblings = cardsOf(list).filter(function (c) { return c !== card; });
            if (index >= siblings.length) { list.appendChild(card); } else { list.insertBefore(card, siblings[index]); }
            syncSelect(card, list); refresh();

            fetch(api + '/board/cards/' + card.getAttribute('data-issue-id') + '/move', {
                method: 'PATCH', headers: headers(), credentials: 'same-origin',
                body: JSON.stringify({columnId: Number(list.getAttribute('data-column-id')),
                                      position: index, version: Number(card.getAttribute('data-version'))})
            }).then(function (r) {
                return r.json().catch(function () { return {success: false, error: {message: 'Unexpected response (' + r.status + ')'}}; });
            }).then(function (res) {
                if (res.success && res.data) {
                    card.setAttribute('data-version', res.data.version);
                    show('success', card.getAttribute('data-key') + ' moved.');
                } else {
                    oldList.insertBefore(card, oldNext);
                    syncSelect(card, oldList); refresh();
                    show('danger', res.error ? res.error.message : 'Could not move the card. Refresh the board.');
                }
            }).catch(function () {
                oldList.insertBefore(card, oldNext);
                syncSelect(card, oldList); refresh();
                show('danger', 'Network problem. The card was not moved.');
            });
        }

        board.addEventListener('dragstart', function (e) {
            var c = e.target.closest('.dt-card'); if (!c) { return; }
            dragging = c; c.classList.add('dt-dragging');
            e.dataTransfer.effectAllowed = 'move'; e.dataTransfer.setData('text/plain', c.getAttribute('data-key'));
        });
        board.addEventListener('dragend', function () {
            if (dragging) { dragging.classList.remove('dt-dragging'); }
            dragging = null;
            board.querySelectorAll('.dt-over').forEach(function (x) { x.classList.remove('dt-over'); });
        });
        board.addEventListener('dragover', function (e) {
            var col = e.target.closest('.dt-col'); if (!col || !dragging) { return; }
            e.preventDefault(); col.classList.add('dt-over');
        });
        board.addEventListener('dragleave', function (e) {
            var col = e.target.closest('.dt-col'); if (col && !col.contains(e.relatedTarget)) { col.classList.remove('dt-over'); }
        });
        board.addEventListener('drop', function (e) {
            var col = e.target.closest('.dt-col'); if (!col || !dragging) { return; }
            e.preventDefault(); col.classList.remove('dt-over');
            var list = col.querySelector('.dt-col-cards');
            var others = cardsOf(list).filter(function (c) { return c !== dragging; });
            var index = others.length;
            for (var i = 0; i < others.length; i++) {
                var box = others[i].getBoundingClientRect();
                if (e.clientY < box.top + box.height / 2) { index = i; break; }
            }
            moveCard(dragging, list, index);
        });
        board.addEventListener('change', function (e) {
            if (!e.target.classList.contains('dt-move')) { return; }
            var card = e.target.closest('.dt-card');
            var list = board.querySelector('.dt-col-cards[data-column-id="' + e.target.value + '"]');
            if (list) { moveCard(card, list, cardsOf(list).filter(function (c) { return c !== card; }).length); }
        });
        refresh();
    })();
    </script>
</body>
</html>

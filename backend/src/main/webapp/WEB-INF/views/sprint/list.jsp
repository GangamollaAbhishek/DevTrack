<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Sprint list page. View name: sprint/list.   Route: GET /projects/{pid}/sprints
  Model: project (ProjectDto), sprints (List<SprintDto>), canManage (boolean).
  Status badges: PLANNED = Planned, ACTIVE = Active, COMPLETED = Completed.
  Records are read with method calls, for example ${s.name()}.
--%>
<c:set var="pageTitle" value="Sprints" scope="request"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle}"/> - DevTrack</title>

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
                    <li class="breadcrumb-item active" aria-current="page">Sprints</li>
                </ol>
            </nav>

            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <h1 class="h3 mb-0"><c:out value="${project.name()}"/> sprints</h1>
                <div class="d-flex gap-2">
                    <a class="btn btn-outline-secondary btn-sm"
                       href="<c:url value='/projects/${project.id()}/backlog'/>">Backlog</a>
                    <c:if test="${canManage}">
                        <a class="btn btn-primary btn-sm" id="sprint-new-button"
                           href="<c:url value='/projects/${project.id()}/sprints/new'/>">New sprint</a>
                    </c:if>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty sprints}">
                    <div class="alert alert-info" role="status">No sprints yet. Create the first one.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle bg-white" id="sprint-list-table">
                            <thead class="table-light">
                                <tr>
                                    <th scope="col">Name</th>
                                    <th scope="col">Goal</th>
                                    <th scope="col">Start</th>
                                    <th scope="col">End</th>
                                    <th scope="col">Status</th>
                                    <th scope="col">Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="s" items="${sprints}">
                                    <tr data-dt-sprint-id="${s.id()}">
                                        <td class="fw-semibold"><c:out value="${s.name()}"/></td>
                                        <td class="text-muted"><c:out value="${s.goal()}"/></td>
                                        <td><c:out value="${s.startDate()}"/></td>
                                        <td><c:out value="${s.endDate()}"/></td>
                                        <td>
                                            <%-- TODO: replace with the shared statusBadge tag when it exists --%>
                                            <c:choose>
                                                <c:when test="${s.status() == 'ACTIVE'}">
                                                    <span class="badge text-bg-success">Active</span>
                                                </c:when>
                                                <c:when test="${s.status() == 'COMPLETED'}">
                                                    <span class="badge text-bg-secondary">Completed</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge text-bg-info">Planned</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <div class="d-flex flex-wrap gap-1">
                                                <c:if test="${canManage and s.status() != 'COMPLETED'}">
                                                    <a class="btn btn-sm btn-outline-primary"
                                                       href="<c:url value='/sprints/${s.id()}/edit'/>">Edit</a>
                                                </c:if>
                                                <c:if test="${canManage and s.status() == 'PLANNED'}">
                                                    <form method="post" action="<c:url value='/sprints/${s.id()}/start'/>">
                                                        <c:if test="${not empty _csrf}">
                                                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                                        </c:if>
                                                        <button type="submit" class="btn btn-sm btn-outline-success">Start</button>
                                                    </form>
                                                </c:if>
                                                <c:if test="${canManage and s.status() == 'ACTIVE'}">
                                                    <form method="post" action="<c:url value='/sprints/${s.id()}/complete'/>">
                                                        <c:if test="${not empty _csrf}">
                                                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                                        </c:if>
                                                        <button type="submit" class="btn btn-sm btn-outline-secondary">Complete</button>
                                                    </form>
                                                </c:if>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </main>
    </div>

    <jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

    <script src="<c:url value='/vendor/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
</body>
</html>

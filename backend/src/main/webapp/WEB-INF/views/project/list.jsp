<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Project list page. Route: GET /projects. View name: project/list.
  Model: projects (List<ProjectDto>).
  Note: records are read with method calls, for example ${p.name()}, because the
  record accessors are not JavaBean getters.
--%>
<c:set var="pageTitle" value="Projects" scope="request"/>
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

            <h1 class="h3 mb-4">Projects</h1>

            <c:choose>
                <c:when test="${empty projects}">
                    <div class="alert alert-info" role="status">No projects yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle bg-white" id="project-list-table">
                            <thead class="table-light">
                                <tr>
                                    <th scope="col">Key</th>
                                    <th scope="col">Name</th>
                                    <th scope="col">Description</th>
                                    <th scope="col">Owner (id)</th>
                                    <th scope="col">Status</th>
                                    <th scope="col">Issues</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="p" items="${projects}">
                                    <tr data-dt-project-id="${p.id()}">
                                        <td class="fw-semibold"><c:out value="${p.key()}"/></td>
                                        <td><c:out value="${p.name()}"/></td>
                                        <td class="text-muted"><c:out value="${p.description()}"/></td>
                                        <td><c:out value="${p.ownerId()}"/></td>
                                        <td>
                                            <%-- TODO: replace with the shared statusBadge tag when it exists --%>
                                            <c:choose>
                                                <c:when test="${p.isArchived()}">
                                                    <span class="badge text-bg-secondary">Archived</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge text-bg-success">Active</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <a class="btn btn-sm btn-outline-primary"
                                               href="<c:url value='/projects/${p.id()}/issues'/>">View issues</a>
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

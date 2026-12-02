<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%--
  Issue list page. View name: issue/list.
  Routes: GET /projects/{pid}/issues (project + issues) and GET /issues (issues only).
  Model: issues (List<IssueDto>), project (ProjectDto, only for the project route).
  Note: records are read with method calls, for example ${i.title()}, because the
  record accessors are not JavaBean getters.
--%>
<c:set var="pageTitle" value="Issues" scope="request"/>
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

            <c:choose>
                <c:when test="${not empty project}">
                    <nav aria-label="breadcrumb">
                        <ol class="breadcrumb">
                            <li class="breadcrumb-item"><a href="<c:url value='/projects'/>">Projects</a></li>
                            <li class="breadcrumb-item active" aria-current="page"><c:out value="${project.key()}"/></li>
                        </ol>
                    </nav>
                    <h1 class="h3 mb-4">
                        <c:out value="${project.key()}"/> - <c:out value="${project.name()}"/> issues
                    </h1>
                    <c:if test="${project.isArchived()}">
                        <div class="alert alert-secondary" role="status">
                            This project is archived, so its issues are read-only.
                        </div>
                    </c:if>
                </c:when>
                <c:otherwise>
                    <h1 class="h3 mb-4">All issues</h1>
                </c:otherwise>
            </c:choose>

            <c:choose>
                <c:when test="${empty issues}">
                    <div class="alert alert-info" role="status">No issues yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle bg-white" id="issue-list-table">
                            <thead class="table-light">
                                <tr>
                                    <th scope="col">Key</th>
                                    <th scope="col">Title</th>
                                    <th scope="col">Type</th>
                                    <th scope="col">Status</th>
                                    <th scope="col">Priority</th>
                                    <th scope="col">Assignee (id)</th>
                                    <th scope="col">Points</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="i" items="${issues}">
                                    <tr data-dt-issue-id="${i.id()}">
                                        <td class="fw-semibold"><c:out value="${i.key()}"/></td>
                                        <td><c:out value="${i.title()}"/></td>
                                        <td><c:out value="${i.type()}"/></td>
                                        <td>
                                            <%-- TODO: replace with the shared statusBadge tag when it exists --%>
                                            <c:choose>
                                                <c:when test="${i.status().name() eq 'DONE'}">
                                                    <c:set var="statusClass" value="text-bg-success"/>
                                                </c:when>
                                                <c:when test="${i.status().name() eq 'IN_PROGRESS'}">
                                                    <c:set var="statusClass" value="text-bg-primary"/>
                                                </c:when>
                                                <c:when test="${i.status().name() eq 'IN_REVIEW'}">
                                                    <c:set var="statusClass" value="text-bg-info"/>
                                                </c:when>
                                                <c:otherwise>
                                                    <c:set var="statusClass" value="text-bg-secondary"/>
                                                </c:otherwise>
                                            </c:choose>
                                            <span class="badge ${statusClass}"><c:out value="${fn:replace(i.status().name(), '_', ' ')}"/></span>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${i.priority() eq 'Critical'}">
                                                    <c:set var="priorityClass" value="text-bg-danger"/>
                                                </c:when>
                                                <c:when test="${i.priority() eq 'High'}">
                                                    <c:set var="priorityClass" value="text-bg-warning"/>
                                                </c:when>
                                                <c:when test="${i.priority() eq 'Medium'}">
                                                    <c:set var="priorityClass" value="text-bg-primary"/>
                                                </c:when>
                                                <c:otherwise>
                                                    <c:set var="priorityClass" value="text-bg-secondary"/>
                                                </c:otherwise>
                                            </c:choose>
                                            <span class="badge ${priorityClass}"><c:out value="${i.priority()}"/></span>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty i.assigneeId()}"><c:out value="${i.assigneeId()}"/></c:when>
                                                <c:otherwise><span class="text-muted">Unassigned</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty i.storyPoints()}"><c:out value="${i.storyPoints()}"/></c:when>
                                                <c:otherwise>-</c:otherwise>
                                            </c:choose>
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

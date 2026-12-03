<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Project list page. Route: GET /projects?q=&status=&page=&size=. View name: project/list.
  Model: projects (Page<ProjectDto>), q (search text), status (ProjectStatus or null).
  Note: records are read with method calls, for example ${p.name()}, because the
  record accessors are not JavaBean getters. The page object uses normal getters.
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

            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <h1 class="h3 mb-0">Projects</h1>
                <a id="project-new-button" class="btn btn-primary"
                   href="<c:url value='/projects/new'/>">New project</a>
            </div>

            <%-- Search and filter. Plain GET so the URL can be bookmarked. --%>
            <form id="project-search-form" class="row g-2 mb-3" method="get"
                  action="<c:url value='/projects'/>">
                <div class="col-12 col-md-5">
                    <label for="project-search-q" class="visually-hidden">Search projects</label>
                    <input id="project-search-q" type="search" name="q" class="form-control"
                           placeholder="Search by key or name"
                           value="<c:out value='${q}'/>">
                </div>
                <div class="col-8 col-md-3">
                    <label for="project-search-status" class="visually-hidden">Status</label>
                    <select id="project-search-status" name="status" class="form-select">
                        <option value="">All statuses</option>
                        <option value="ACTIVE" ${status eq 'ACTIVE' ? 'selected' : ''}>Active</option>
                        <option value="ARCHIVED" ${status eq 'ARCHIVED' ? 'selected' : ''}>Archived</option>
                    </select>
                </div>
                <input type="hidden" name="size" value="<c:out value='${projects.size}'/>">
                <div class="col-4 col-md-4 d-flex gap-2">
                    <button type="submit" class="btn btn-outline-primary">Search</button>
                    <a class="btn btn-outline-secondary" href="<c:url value='/projects'/>">Clear</a>
                </div>
            </form>

            <c:choose>
                <c:when test="${projects.totalElements == 0}">
                    <c:choose>
                        <c:when test="${not empty q or not empty status}">
                            <div class="alert alert-info" role="status">
                                No projects match your search.
                                <a href="<c:url value='/projects'/>">Clear the search</a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="alert alert-info" role="status">
                                No projects yet. <a href="<c:url value='/projects/new'/>">Create the first one</a>.
                            </div>
                        </c:otherwise>
                    </c:choose>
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
                                    <th scope="col">Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="p" items="${projects.content}">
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
                                        <td class="text-nowrap">
                                            <a class="btn btn-sm btn-outline-primary"
                                               href="<c:url value='/projects/${p.id()}/issues'/>">View issues</a>
                                            <%-- Archived projects are read-only, so no Edit button --%>
                                            <c:if test="${not p.isArchived()}">
                                                <a class="btn btn-sm btn-outline-secondary"
                                                   href="<c:url value='/projects/${p.id()}/edit'/>">Edit</a>
                                            </c:if>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <small class="text-muted" id="project-list-summary">
                            Showing
                            <c:out value="${projects.number * projects.size + 1}"/>
                            to
                            <c:out value="${projects.number * projects.size + projects.numberOfElements}"/>
                            of <c:out value="${projects.totalElements}"/> projects
                        </small>

                        <%-- Pagination keeps the search text, status and page size --%>
                        <c:if test="${projects.totalPages > 1}">
                            <nav aria-label="Project pages">
                                <ul class="pagination pagination-sm mb-0" id="project-pagination">
                                    <c:url var="prevUrl" value="/projects">
                                        <c:param name="q" value="${q}"/>
                                        <c:param name="status" value="${status}"/>
                                        <c:param name="page" value="${projects.number - 1}"/>
                                        <c:param name="size" value="${projects.size}"/>
                                    </c:url>
                                    <li class="page-item ${projects.number == 0 ? 'disabled' : ''}">
                                        <a class="page-link" href="${prevUrl}">Previous</a>
                                    </li>

                                    <c:forEach var="i" begin="0" end="${projects.totalPages - 1}">
                                        <c:url var="pageUrl" value="/projects">
                                            <c:param name="q" value="${q}"/>
                                            <c:param name="status" value="${status}"/>
                                            <c:param name="page" value="${i}"/>
                                            <c:param name="size" value="${projects.size}"/>
                                        </c:url>
                                        <li class="page-item ${i == projects.number ? 'active' : ''}">
                                            <a class="page-link" href="${pageUrl}"
                                               ${i == projects.number ? 'aria-current="page"' : ''}><c:out value="${i + 1}"/></a>
                                        </li>
                                    </c:forEach>

                                    <c:url var="nextUrl" value="/projects">
                                        <c:param name="q" value="${q}"/>
                                        <c:param name="status" value="${status}"/>
                                        <c:param name="page" value="${projects.number + 1}"/>
                                        <c:param name="size" value="${projects.size}"/>
                                    </c:url>
                                    <li class="page-item ${projects.number + 1 >= projects.totalPages ? 'disabled' : ''}">
                                        <a class="page-link" href="${nextUrl}">Next</a>
                                    </li>
                                </ul>
                            </nav>
                        </c:if>
                    </div>
                </c:otherwise>
            </c:choose>
        </main>
    </div>

    <jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

    <script src="<c:url value='/vendor/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
</body>
</html>

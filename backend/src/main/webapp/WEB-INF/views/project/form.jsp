<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Project create and edit form. View name: project/form.
  Routes: GET and POST /projects/new, GET and POST /projects/{id}/edit.
  Model: projectForm (ProjectForm), users (owner choices), editMode (boolean),
         projectId (edit only), fieldErrors (field name to message, after a failed save),
         errorMessage (optional, shown by the flash fragment).
  The form keeps what the person typed because every value is printed back from projectForm.
  novalidate: the browser's own checks are turned off so the server messages always show.
--%>
<c:choose>
    <c:when test="${editMode}">
        <c:set var="pageTitle" value="Edit project" scope="request"/>
        <c:url var="formAction" value="/projects/${projectId}/edit"/>
    </c:when>
    <c:otherwise>
        <c:set var="pageTitle" value="New project" scope="request"/>
        <c:url var="formAction" value="/projects/new"/>
    </c:otherwise>
</c:choose>
<c:set var="keyError" value="${fieldErrors['key']}"/>
<c:set var="nameError" value="${fieldErrors['name']}"/>
<c:set var="descriptionError" value="${fieldErrors['description']}"/>
<c:set var="ownerError" value="${fieldErrors['ownerId']}"/>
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
                    <li class="breadcrumb-item active" aria-current="page"><c:out value="${pageTitle}"/></li>
                </ol>
            </nav>
            <h1 class="h3 mb-4"><c:out value="${pageTitle}"/></h1>

            <c:if test="${not empty fieldErrors}">
                <div class="alert alert-danger" role="alert">Please fix the errors below and save again.</div>
            </c:if>

            <form id="project-form" method="post" action="${formAction}" novalidate
                  class="bg-white border rounded p-4" style="max-width: 640px;"
                  data-dt-project-form data-dt-edit-mode="${editMode}">
                <c:if test="${not empty _csrf}">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                </c:if>

                <div class="mb-3">
                    <label for="project-form-key" class="form-label">Key</label>
                    <input id="project-form-key" name="key" type="text"
                           class="form-control ${not empty keyError ? 'is-invalid' : ''}"
                           value="<c:out value='${projectForm.key}'/>"
                           required pattern="[A-Z]{2,10}" maxlength="10" autocomplete="off"
                           ${editMode ? 'readonly' : ''}
                           aria-describedby="project-form-key-help project-form-key-error"
                           data-dt-project-key>
                    <div id="project-form-key-help" class="form-text">
                        2 to 10 uppercase letters, for example DT.
                        <c:if test="${editMode}">The key cannot be changed.</c:if>
                    </div>
                    <div id="project-form-key-error" class="invalid-feedback">
                        <c:out value="${keyError}"/>
                    </div>
                </div>

                <div class="mb-3">
                    <label for="project-form-name" class="form-label">Name</label>
                    <input id="project-form-name" name="name" type="text"
                           class="form-control ${not empty nameError ? 'is-invalid' : ''}"
                           value="<c:out value='${projectForm.name}'/>"
                           required minlength="3" maxlength="100"
                           aria-describedby="project-form-name-error"
                           data-dt-project-name>
                    <div id="project-form-name-error" class="invalid-feedback">
                        <c:out value="${nameError}"/>
                    </div>
                </div>

                <div class="mb-3">
                    <label for="project-form-description" class="form-label">Description</label>
                    <textarea id="project-form-description" name="description" rows="4"
                              class="form-control ${not empty descriptionError ? 'is-invalid' : ''}"
                              maxlength="1000"
                              aria-describedby="project-form-description-error"><c:out value="${projectForm.description}"/></textarea>
                    <div id="project-form-description-error" class="invalid-feedback">
                        <c:out value="${descriptionError}"/>
                    </div>
                </div>

                <div class="mb-4">
                    <label for="project-form-owner" class="form-label">Owner</label>
                    <select id="project-form-owner" name="ownerId"
                            class="form-select ${not empty ownerError ? 'is-invalid' : ''}"
                            required aria-describedby="project-form-owner-error">
                        <option value="">Select an owner</option>
                        <c:forEach var="u" items="${users}">
                            <option value="${u.id()}" ${projectForm.ownerId == u.id() ? 'selected' : ''}>
                                <c:out value="${u.fullName()}"/> (<c:out value="${u.role()}"/>)
                            </option>
                        </c:forEach>
                    </select>
                    <div id="project-form-owner-error" class="invalid-feedback">
                        <c:out value="${ownerError}"/>
                    </div>
                </div>

                <div class="d-flex gap-2">
                    <button id="project-form-submit" type="submit" class="btn btn-primary">Save</button>
                    <a id="project-form-cancel" class="btn btn-outline-secondary"
                       href="<c:url value='/projects'/>">Cancel</a>
                </div>
            </form>
        </main>
    </div>

    <jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

    <script src="<c:url value='/vendor/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
    <script src="<c:url value='/js/project.js'/>"></script>
</body>
</html>

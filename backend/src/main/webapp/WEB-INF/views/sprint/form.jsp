<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Sprint create/edit form (shared). View name: sprint/form.
  Routes: GET/POST /projects/{pid}/sprints/new and GET/POST /sprints/{id}/edit
  Model: project (ProjectDto), sprintForm (SprintFormDto), editMode (boolean),
         sprintId (edit only), fieldErrors (Map field -> message), formErrors (List of messages).
  Follows docs/ui-rules.md: dt-form (limits width), card-body p-3, mb-3 between fields,
  btn dt-btn-primary for Save, btn-outline-secondary for Cancel, no inline styles.
  Rule shown to the user: the end date must be after the start date (checked on the server).
--%>
<c:set var="pageTitle" value="${editMode ? 'Edit sprint' : 'New sprint'}" scope="request"/>
<c:choose>
    <c:when test="${editMode}"><c:set var="formAction" value="/sprints/${sprintId}/edit"/></c:when>
    <c:otherwise><c:set var="formAction" value="/projects/${project.id()}/sprints/new"/></c:otherwise>
</c:choose>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle}"/> - DevTrack</title>

    <link rel="stylesheet" href="<c:url value='/vendor/bootstrap/css/bootstrap.min.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/layout.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/devtrack.css'/>">
</head>
<body class="d-flex flex-column min-vh-100">

    <jsp:include page="/WEB-INF/views/layout/header.jsp"/>

    <div class="app-layout flex-grow-1">
        <jsp:include page="/WEB-INF/views/layout/sidebar.jsp"/>

        <main class="app-content">
            <jsp:include page="/WEB-INF/views/layout/flash.jsp"/>

            <div class="container-fluid py-4 px-3 px-md-4">

            <nav aria-label="breadcrumb" class="mb-4">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="<c:url value='/projects'/>">Projects</a></li>
                    <li class="breadcrumb-item">
                        <a href="<c:url value='/projects/${project.id()}/sprints'/>"><c:out value="${project.key()}"/> sprints</a>
                    </li>
                    <li class="breadcrumb-item active" aria-current="page"><c:out value="${pageTitle}"/></li>
                </ol>
            </nav>

            <h1 class="h3 mb-4" id="sprint-form-title"><c:out value="${pageTitle}"/></h1>

            <c:forEach var="msg" items="${formErrors}">
                <div class="alert alert-danger mb-4" role="alert"><c:out value="${msg}"/></div>
            </c:forEach>

            <form method="post" action="<c:url value='${formAction}'/>" id="sprint-form"
                  class="dt-form card" novalidate>
              <div class="card-body p-3">
                <c:if test="${not empty _csrf}">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                </c:if>

                <div class="mb-3">
                    <label for="sprint-name" class="form-label">Name</label>
                    <input type="text" id="sprint-name" name="name" maxlength="60"
                           class="form-control ${empty fieldErrors['name'] ? '' : 'is-invalid'}"
                           value="<c:out value='${sprintForm.name()}'/>" required
                           aria-describedby="sprint-name-error">
                    <c:if test="${not empty fieldErrors['name']}">
                        <div class="invalid-feedback" id="sprint-name-error"><c:out value="${fieldErrors['name']}"/></div>
                    </c:if>
                </div>

                <div class="mb-3">
                    <label for="sprint-goal" class="form-label">Goal (optional)</label>
                    <textarea id="sprint-goal" name="goal" rows="3" maxlength="300" aria-describedby="sprint-goal-error"
                              class="form-control ${empty fieldErrors['goal'] ? '' : 'is-invalid'}"><c:out value="${sprintForm.goal()}"/></textarea>
                    <c:if test="${not empty fieldErrors['goal']}">
                        <div class="invalid-feedback" id="sprint-goal-error"><c:out value="${fieldErrors['goal']}"/></div>
                    </c:if>
                </div>

                <div class="row g-3">
                    <div class="col-md-6 mb-3">
                        <label for="sprint-start-date" class="form-label">Start date</label>
                        <input type="date" id="sprint-start-date" name="startDate"
                               class="form-control ${empty fieldErrors['startDate'] ? '' : 'is-invalid'}"
                               value="<c:out value='${sprintForm.startDate()}'/>" required
                               aria-describedby="sprint-start-date-error">
                        <c:if test="${not empty fieldErrors['startDate']}">
                            <div class="invalid-feedback" id="sprint-start-date-error"><c:out value="${fieldErrors['startDate']}"/></div>
                        </c:if>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label for="sprint-end-date" class="form-label">End date</label>
                        <input type="date" id="sprint-end-date" name="endDate"
                               class="form-control ${empty fieldErrors['endDate'] ? '' : 'is-invalid'}"
                               value="<c:out value='${sprintForm.endDate()}'/>" required
                               aria-describedby="sprint-end-date-error sprint-end-date-help">
                        <c:if test="${not empty fieldErrors['endDate']}">
                            <div class="invalid-feedback" id="sprint-end-date-error"><c:out value="${fieldErrors['endDate']}"/></div>
                        </c:if>
                        <div class="form-text" id="sprint-end-date-help">Must be after the start date.</div>
                    </div>
                </div>

                <div class="d-flex flex-wrap gap-2">
                    <button type="submit" class="btn dt-btn-primary" id="sprint-form-save-button">
                        <c:out value="${editMode ? 'Save changes' : 'Create sprint'}"/>
                    </button>
                    <a class="btn btn-outline-secondary" id="sprint-form-cancel-button"
                       href="<c:url value='/projects/${project.id()}/sprints'/>">Cancel</a>
                </div>
              </div>
            </form>
            </div>
        </main>
    </div>

    <jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

    <script src="<c:url value='/vendor/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
</body>
</html>

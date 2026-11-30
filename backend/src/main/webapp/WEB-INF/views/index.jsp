
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>
        <c:out value="${appName}" /> - Status
    </title>

    <!-- Local Bootstrap 5.3.3 CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/vendor/bootstrap/css/bootstrap.min.css">

    <!-- Custom Layout CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/layout.css">
</head>

<body class="bg-light d-flex align-items-center justify-content-center min-vh-100">

    <div class="card shadow-sm border-0" style="max-width: 520px; width: 100%;">
        <div class="card-body p-4 text-center">

            <span class="badge bg-success mb-3">ONLINE</span>

            <h1 class="h4 fw-bold mb-2">
                <c:out value="${appName}" />
            </h1>

            <p class="text-muted mb-0">
                <c:out value="${statusMessage}" />
            </p>

            <small class="text-secondary d-block mt-3">JSP &amp; JSTL Rendering Verified</small>

        </div>
    </div>

    <!-- Local Bootstrap 5.3.3 JavaScript Bundle -->
    <script src="${pageContext.request.contextPath}/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>

</body>
</html>

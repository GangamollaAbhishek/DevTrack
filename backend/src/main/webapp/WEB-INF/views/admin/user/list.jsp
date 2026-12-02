
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jsp" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>
        <c:out value="${pageTitle}" default="DevTrack - Users"/>
    </title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/vendor/bootstrap/css/bootstrap.min.css">

    <style>
        :root {
            --primary: #1E3A5F;
            --secondary: #0F9D8A;
            --background: #F4F6F9;
        }

        body {
            background-color: var(--background);
            font-family: Arial, sans-serif;
        }

        .navbar {
            background-color: var(--primary);
        }

        .brand {
            color: white;
            font-size: 22px;
            font-weight: 700;
        }

        .brand-accent {
            color: #35C6AE;
        }

        .page-heading {
            color: var(--primary);
            font-weight: 700;
        }

        .users-card {
            border: none;
            border-radius: 12px;
        }

        .btn-primary-custom {
            background-color: var(--primary);
            color: white;
            border: none;
        }

        .btn-primary-custom:hover {
            background-color: var(--secondary);
            color: white;
        }

        .status-active {
            background-color: #D1FAE5;
            color: #065F46;
        }

        .status-inactive {
            background-color: #FEE2E2;
            color: #991B1B;
        }

        .table thead th {
            background-color: #E9EEF5;
            color: var(--primary);
            white-space: nowrap;
        }

        .table td {
            vertical-align: middle;
        }
    </style>
</head>

<body>

<nav class="navbar navbar-dark px-3 py-3">
    <span class="brand">
        Dev<span class="brand-accent">Track</span>
    </span>

    <span class="text-white">Admin Panel</span>
</nav>

<div class="container-fluid px-3 px-md-4 py-4">

    <div class="d-flex flex-wrap justify-content-between
                align-items-center gap-3 mb-4">

        <div>
            <h3 class="page-heading mb-1">
                <c:out value="${pageTitle}" default="User Management"/>
            </h3>
            <p class="text-muted mb-0">
                Manage and view registered users.
            </p>
        </div>

        <button type="button" class="btn btn-primary-custom">
            Add User
        </button>

    </div>

    <div class="card users-card shadow-sm">
        <div class="card-body p-3 p-md-4">

            <div class="d-flex flex-wrap justify-content-between
                        align-items-center gap-2 mb-3">

                <h5 class="mb-0" style="color: #1E3A5F;">
                    All Users
                </h5>

                <span class="text-muted small">
                    Sample user records
                </span>

            </div>

            <div class="table-responsive">
                <table class="table table-hover align-middle">

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Full Name</th>
                            <th>Email</th>
                            <th>Role</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:choose>
                            <c:when test="${not empty users}">

                                <c:forEach var="user" items="${users}">
                                    <tr>
                                        <td><c:out value="${user.id}"/></td>
                                        <td><c:out value="${user.fullName}"/></td>
                                        <td><c:out value="${user.email}"/></td>
                                        <td><c:out value="${user.role}"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${user.active}">
                                                    <span class="badge status-active">
                                                        Active
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge status-inactive">
                                                        Inactive
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>

                            </c:when>

                            <c:otherwise>
                                <tr>
                                    <td>1</td>
                                    <td>Arun Kumar</td>
                                    <td>arun@example.com</td>
                                    <td>ADMIN</td>
                                    <td>
                                        <span class="badge status-active">
                                            Active
                                        </span>
                                    </td>
                                </tr>

                                <tr>
                                    <td>2</td>
                                    <td>Priya Sharma</td>
                                    <td>priya@example.com</td>
                                    <td>USER</td>
                                    <td>
                                        <span class="badge status-active">
                                            Active
                                        </span>
                                    </td>
                                </tr>

                                <tr>
                                    <td>3</td>
                                    <td>Rahul Kumar</td>
                                    <td>rahul@example.com</td>
                                    <td>USER</td>
                                    <td>
                                        <span class="badge status-inactive">
                                            Inactive
                                        </span>
                                    </td>
                                </tr>
                            </c:otherwise>
                        </c:choose>

                    </tbody>
                </table>
            </div>

        </div>
    </div>

</div>

</body>
</html>

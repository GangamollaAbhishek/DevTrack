
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jsp" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DevTrack - Login</title>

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
            min-height: 100vh;
        }

        .login-wrapper {
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 24px 16px;
        }

        .login-card {
            width: 100%;
            max-width: 430px;
            border: none;
            border-radius: 14px;
        }

        .brand {
            color: var(--primary);
            font-weight: 700;
        }

        .brand-accent {
            color: var(--secondary);
        }

        .btn-login {
            background-color: var(--primary);
            color: white;
            border: none;
        }

        .btn-login:hover {
            background-color: var(--secondary);
            color: white;
        }

        .form-control:focus {
            border-color: var(--secondary);
            box-shadow: 0 0 0 0.2rem rgba(15, 157, 138, 0.15);
        }

        /* Keyboard accessibility */
        .form-control:focus-visible,
        .btn-login:focus-visible,
        .register-link:focus-visible {
            outline: 3px solid rgba(15, 157, 138, 0.5);
            outline-offset: 3px;
        }

        .register-link {
            color: var(--secondary);
            text-decoration: none;
            font-weight: 600;
        }

        .register-link:hover {
            text-decoration: underline;
        }

        .alert {
            font-size: 14px;
        }
    </style>
</head>

<body>

<div class="login-wrapper">

    <div class="card login-card shadow">

        <div class="card-body p-4 p-md-5">

            <!-- Header -->
            <div class="text-center mb-4">
                <h2 class="brand">
                    Dev<span class="brand-accent">Track</span>
                </h2>

                <p class="text-muted mb-0">
                    Welcome back! Please login to continue.
                </p>
            </div>

            <!-- Session Expired Message -->
            <c:if test="${sessionExpired}">
                <div class="alert alert-warning" role="alert">
                    Your session has expired.
                    Please login again.
                </div>
            </c:if>

            <!-- Account Locked Message -->
            <c:if test="${accountLocked}">
                <div class="alert alert-danger" role="alert">
                    Your account is locked.
                    Please contact the administrator.
                </div>
            </c:if>

            <!-- Invalid Credentials Message -->
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger" role="alert">
                    <c:out value="${errorMessage}" />
                </div>
            </c:if>

            <!-- Login Form -->
            <form method="post"
                  action="${pageContext.request.contextPath}/login">

                <!-- CSRF Token -->
                <c:if test="${not empty _csrf}">
                    <input type="hidden"
                           name="${_csrf.parameterName}"
                           value="${_csrf.token}" />
                </c:if>

                <!-- Email -->
                <div class="mb-3">

                    <label for="email" class="form-label">
                        Email Address
                    </label>

                    <input type="email"
                           class="form-control"
                           id="email"
                           name="email"
                           placeholder="Enter your email"
                           value="<c:out value='${loginRequest.email}'/>"
                           autocomplete="username"
                           aria-required="true"
                           required>
                </div>

                <!-- Password -->
                <div class="mb-3">

                    <label for="password" class="form-label">
                        Password
                    </label>

                    <input type="password"
                           class="form-control"
                           id="password"
                           name="password"
                           placeholder="Enter your password"
                           autocomplete="current-password"
                           aria-required="true"
                           required>
                </div>

                <!-- Login Button -->
                <button type="submit"
                        class="btn btn-login w-100 py-2">
                    Login
                </button>

            </form>

            <!-- Register Link -->
            <div class="text-center mt-4">

                <span class="text-muted">
                    Don't have an account?
                </span>

                <a href="${pageContext.request.contextPath}/register"
                   class="register-link">
                    Register
                </a>

            </div>

        </div>
    </div>
</div>

</body>
</html>

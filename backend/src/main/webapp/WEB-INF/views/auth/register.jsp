
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jsp" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DevTrack - Register</title>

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

        .register-wrapper {
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 24px 16px;
        }

        .register-card {
            width: 100%;
            max-width: 460px;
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

        .btn-register {
            background-color: var(--primary);
            color: white;
            border: none;
        }

        .btn-register:hover {
            background-color: var(--secondary);
            color: white;
        }

        .form-control:focus {
            border-color: var(--secondary);
            box-shadow: 0 0 0 0.2rem rgba(15, 157, 138, 0.15);
        }

        /* Keyboard accessibility */
        .form-control:focus-visible,
        .btn-register:focus-visible,
        .login-link:focus-visible {
            outline: 3px solid rgba(15, 157, 138, 0.5);
            outline-offset: 3px;
        }

        .login-link {
            color: var(--secondary);
            text-decoration: none;
            font-weight: 600;
        }

        .login-link:hover {
            text-decoration: underline;
        }

        .alert {
            font-size: 14px;
        }
    </style>
</head>

<body>

<div class="register-wrapper">

    <div class="card register-card shadow">

        <div class="card-body p-4 p-md-5">

            <!-- Header -->
            <div class="text-center mb-4">

                <h2 class="brand">
                    Dev<span class="brand-accent">Track</span>
                </h2>

                <p class="text-muted mb-0">
                    Create your DevTrack account
                </p>

            </div>

            <!-- Error Message -->
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger" role="alert">
                    <c:out value="${errorMessage}" />
                </div>
            </c:if>

            <!-- Registration Form -->
            <form method="post"
                  action="${pageContext.request.contextPath}/register">

                <!-- CSRF Token -->
                <c:if test="${not empty _csrf}">
                    <input type="hidden"
                           name="${_csrf.parameterName}"
                           value="${_csrf.token}" />
                </c:if>

                <!-- Full Name -->
                <div class="mb-3">

                    <label for="fullName" class="form-label">
                        Full Name
                    </label>

                    <input type="text"
                           class="form-control"
                           id="fullName"
                           name="fullName"
                           placeholder="Enter your full name"
                           value="<c:out value='${registerRequest.fullName}'/>"
                           maxlength="120"
                           autocomplete="name"
                           aria-required="true"
                           required>

                </div>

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
                           value="<c:out value='${registerRequest.email}'/>"
                           maxlength="180"
                           autocomplete="email"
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
                           placeholder="Create a password"
                           minlength="8"
                           maxlength="100"
                           autocomplete="new-password"
                           aria-required="true"
                           required>

                    <small class="text-muted">
                        Password must contain at least 8 characters.
                    </small>

                </div>

                <!-- Register Button -->
                <button type="submit"
                        class="btn btn-register w-100 py-2">
                    Create Account
                </button>

            </form>

            <!-- Login Link -->
            <div class="text-center mt-4">

                <span class="text-muted">
                    Already have an account?
                </span>

                <a href="${pageContext.request.contextPath}/login"
                   class="login-link">
                    Login
                </a>

            </div>

        </div>
    </div>
</div>

</body>
</html>

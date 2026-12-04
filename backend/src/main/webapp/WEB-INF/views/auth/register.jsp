
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ include file="/WEB-INF/views/common/taglibs.jsp" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>DevTrack - Register</title>

    <!-- Local Bootstrap CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/vendor/bootstrap/css/bootstrap.min.css">

    <!-- Shared Authentication CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/auth-common.css">

    <!-- Register-specific CSS -->
    <style>
        .register-form-container {
            width: 100%;
            max-width: 390px;
        }

        .register-title {
            color: #171a43;
            font-size: 29px;
            font-weight: 800;
            margin-bottom: 5px;
        }

        .register-subtitle {
            color: #77788e;
            font-size: 14px;
            margin-bottom: 20px;
        }

        /* Preserve registration page heading appearance */
        .register-container .brand-heading {
            font-size: 30px;
            line-height: 1.4;
            margin-bottom: 12px;
        }

        .register-container .brand-description {
            font-size: 15px;
        }

        .required {
            color: #dc3545;
        }

        .password-help {
            display: block;
            color: #88889a;
            font-size: 11px;
            margin-top: -8px;
            margin-bottom: 15px;
        }

        .btn-register {
            width: 100%;
            padding: 10px;
            border: none;
            border-radius: 6px;
            color: white;
            font-weight: 600;
            font-size: 14px;
            background: linear-gradient(90deg, #7048e8, #6540d5);
        }

        .btn-register:hover {
            background: #5632bd;
            color: white;
        }

        .login-text {
            text-align: center;
            font-size: 12px;
            color: #77788e;
            margin-top: 16px;
            margin-bottom: 0;
        }

        .login-link {
            color: #7048e8;
            text-decoration: none;
            font-weight: 600;
        }

        .login-link:hover {
            text-decoration: underline;
        }

        @media (max-width: 768px) {
            .register-title {
                font-size: 25px;
            }

            .register-container .brand-heading {
                font-size: 25px;
            }
        }

        @media (max-width: 400px) {
            .register-title {
                font-size: 22px;
            }

            .register-container .brand-heading {
                font-size: 22px;
            }
        }
    </style>

</head>

<body>

<div class="register-container auth-container">

    <!-- LEFT BRANDING PANEL -->
    <div class="brand-panel">

        <div class="brand-logo">
            <span class="brand-icon">&lt;/&gt;</span>DevTrack
        </div>

        <h1 class="brand-heading">
            Build. <span>Collaborate.</span> Grow.
        </h1>

        <p class="brand-description">
            Create your DevTrack account and get started
            with your team today.
        </p>

        <!-- Developer Illustration -->
        <div class="illustration">

            <div class="floating-card">
                &#9745; &nbsp; &#10003; &nbsp; &#10003;
            </div>

            <div class="plant">
                &#127793;
            </div>

            <div class="laptop">
                <span class="laptop-icon">&lt;/&gt;</span>
            </div>

            <div class="github-icon">
                GitHub
            </div>

        </div>

    </div>

    <!-- RIGHT REGISTRATION PANEL -->
    <div class="form-panel">

        <div class="register-form-container">

            <h2 class="register-title">
                Create an Account
            </h2>

            <p class="register-subtitle">
                Join DevTrack and streamline your development workflow.
            </p>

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
                <label for="fullName" class="form-label">
                    Full Name <span class="required">*</span>
                </label>

                <div class="input-group">

                    <span class="input-group-text" aria-hidden="true">
                        &#128100;
                    </span>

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
                <label for="email" class="form-label">
                    Email Address <span class="required">*</span>
                </label>

                <div class="input-group">

                    <span class="input-group-text" aria-hidden="true">
                        &#9993;
                    </span>

                    <input type="email"
                           class="form-control"
                           id="email"
                           name="email"
                           placeholder="Enter your email address"
                           value="<c:out value='${registerRequest.email}'/>"
                           maxlength="180"
                           autocomplete="email"
                           aria-required="true"
                           required>

                </div>

                <!-- Password -->
                <label for="password" class="form-label">
                    Password <span class="required">*</span>
                </label>

                <div class="input-group">

                    <span class="input-group-text" aria-hidden="true">
                        &#128274;
                    </span>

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

                </div>

                <small class="password-help">
                    Password must contain at least 8 characters.
                </small>

                <!-- Create Account Button -->
                <button type="submit" class="btn btn-register">
                    Create Account
                </button>

            </form>

            <!-- Divider -->
            <div class="divider">
                OR
            </div>

            <!-- Login Link -->
            <p class="login-text">
                Already have an account?

                <a href="${pageContext.request.contextPath}/login"
                   class="login-link">
                    Sign In
                </a>
            </p>

        </div>

    </div>

</div>

</body>
</html>

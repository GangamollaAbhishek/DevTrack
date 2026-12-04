
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ include file="/WEB-INF/views/common/taglibs.jsp" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>DevTrack - Login</title>

    <!-- Local Bootstrap CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/vendor/bootstrap/css/bootstrap.min.css">

    <!-- Shared Authentication CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/auth-common.css">

    <!-- Login-specific CSS -->
    <style>
        .login-form-container {
            width: 100%;
            max-width: 390px;
        }

        .login-title {
            color: #171a43;
            font-size: 29px;
            font-weight: 800;
            margin-bottom: 5px;
        }

        .login-subtitle {
            color: #77788e;
            font-size: 14px;
            margin-bottom: 20px;
        }

        .form-options {
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 12px;
            margin-bottom: 17px;
        }

        .form-options label {
            margin-bottom: 0;
        }

        .forgot-link,
        .signup-link {
            color: #7048e8;
            text-decoration: none;
            font-weight: 600;
        }

        .forgot-link:hover,
        .signup-link:hover {
            text-decoration: underline;
        }

        .btn-signin {
            width: 100%;
            padding: 10px;
            border: none;
            border-radius: 6px;
            color: white;
            font-weight: 600;
            font-size: 14px;
            background: linear-gradient(90deg, #7048e8, #6540d5);
        }

        .btn-signin:hover {
            background: #5632bd;
            color: white;
        }

        .btn-github {
            width: 100%;
            padding: 9px;
            background: white;
            border: 1px solid #e3e3eb;
            border-radius: 6px;
            font-size: 13px;
            color: #292941;
        }

        .btn-github:hover {
            background: #f7f6fc;
        }

        .signup-text {
            text-align: center;
            font-size: 12px;
            color: #77788e;
            margin-top: 16px;
            margin-bottom: 0;
        }

        @media (max-width: 768px) {
            .login-title {
                font-size: 25px;
            }
        }

        @media (max-width: 400px) {
            .login-title {
                font-size: 22px;
            }
        }
    </style>

</head>

<body>

<div class="login-container auth-container">

    <!-- LEFT PANEL -->
    <div class="brand-panel">

        <div class="brand-logo">
            <span class="brand-icon">&lt;/&gt;</span>DevTrack
        </div>

        <h1 class="brand-heading">
            Track. <span>Manage.</span> Deliver.
        </h1>

        <p class="brand-description">
            Keep your development workflow organized
            and your team aligned.
        </p>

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

    <!-- RIGHT PANEL -->
    <div class="form-panel">

        <div class="login-form-container">

            <h2 class="login-title">Welcome Back</h2>

            <p class="login-subtitle">
                Sign in to your DevTrack account
            </p>

            <!-- Session Expired -->
            <c:if test="${sessionExpired}">
                <div class="alert alert-warning" role="alert">
                    Your session has expired. Please login again.
                </div>
            </c:if>

            <!-- Account Locked -->
            <c:if test="${accountLocked}">
                <div class="alert alert-danger" role="alert">
                    Your account is locked.
                    Please contact the administrator.
                </div>
            </c:if>

            <!-- Error Message -->
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger" role="alert">
                    <c:out value="${errorMessage}" />
                </div>
            </c:if>

            <!-- LOGIN FORM -->
            <form method="post"
                  action="${pageContext.request.contextPath}/login">

                <!-- CSRF Token -->
                <c:if test="${not empty _csrf}">
                    <input type="hidden"
                           name="${_csrf.parameterName}"
                           value="${_csrf.token}" />
                </c:if>

                <!-- Email -->
                <label for="email" class="form-label">
                    Email Address
                </label>

                <div class="input-group">

                    <span class="input-group-text" aria-hidden="true">
                        &#9993;
                    </span>

                    <input type="email"
                           class="form-control"
                           id="email"
                           name="email"
                           placeholder="Email address"
                           autocomplete="username"
                           required>

                </div>

                <!-- Password -->
                <label for="password" class="form-label">
                    Password
                </label>

                <div class="input-group">

                    <span class="input-group-text" aria-hidden="true">
                        &#128274;
                    </span>

                    <input type="password"
                           class="form-control"
                           id="password"
                           name="password"
                           placeholder="Password"
                           autocomplete="current-password"
                           required>

                </div>

                <!-- Remember Me and Forgot Password -->
                <div class="form-options">

                    <label>
                        <input type="checkbox" name="remember-me">
                        Remember me
                    </label>

                    <a href="#" class="forgot-link">
                        Forgot password?
                    </a>

                </div>

                <!-- Sign In -->
                <button type="submit" class="btn btn-signin">
                    Sign In
                </button>

            </form>

            <!-- OR Divider -->
            <div class="divider">OR</div>

            <!-- GitHub Button -->
            <button type="button" class="btn btn-github">
                Continue with GitHub
            </button>

            <!-- Sign Up -->
            <p class="signup-text">
                Don't have an account?

                <a href="${pageContext.request.contextPath}/register"
                   class="signup-link">
                    Sign up
                </a>
            </p>

        </div>

    </div>

</div>

</body>
</html>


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

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            min-height: 100vh;
            background: #f4f3fb;
            font-family: Arial, sans-serif;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 15px;
        }

        /* Main Registration Container */

        .register-container {
            width: 100%;
            max-width: 1050px;
            min-height: 560px;
            display: flex;
            background: #fff;
            border-radius: 18px;
            overflow: hidden;
            box-shadow: 0 12px 40px rgba(40, 30, 90, 0.12);
        }

        /* Left Branding Panel */

        .brand-panel {
            width: 50%;
            padding: 35px 35px;
            background: linear-gradient(145deg, #f5f2ff, #e9e4ff);
            display: flex;
            flex-direction: column;
            justify-content: center;
        }

        .brand-logo {
            font-size: 25px;
            font-weight: 800;
            color: #171a43;
            margin-bottom: 28px;
        }

        .brand-icon {
            color: #7048e8;
            margin-right: 8px;
            font-size: 29px;
        }

        .brand-heading {
            font-size: 30px;
            font-weight: 800;
            color: #171a43;
            line-height: 1.4;
            margin-bottom: 12px;
        }

        .brand-heading span {
            color: #7048e8;
        }

        .brand-description {
            color: #62647e;
            font-size: 15px;
            line-height: 1.6;
            max-width: 340px;
            margin-bottom: 0;
        }

        /* Illustration */

        .illustration {
            height: 210px;
            margin-top: 18px;
            display: flex;
            align-items: center;
            justify-content: center;
            position: relative;
            background: #e5dfff;
            border-radius: 100px 100px 65px 65px;
        }

        .laptop {
            width: 220px;
            height: 140px;
            background: #35266f;
            border: 7px solid #51408f;
            border-radius: 12px;
            box-shadow: 0 10px 18px rgba(50, 30, 100, 0.2);
            display: flex;
            justify-content: center;
            align-items: center;
            position: relative;
        }

        .laptop-icon {
            color: #d9d0ff;
            font-size: 45px;
            font-weight: bold;
        }

        .laptop::after {
            content: "";
            position: absolute;
            bottom: -19px;
            left: -18px;
            width: 240px;
            height: 12px;
            background: #8b7ac7;
            border-radius: 4px 4px 12px 12px;
        }

        .plant {
            position: absolute;
            bottom: 30px;
            left: 20px;
            color: #6550bc;
            font-size: 50px;
        }

        .github-icon {
            position: absolute;
            right: 20px;
            top: 65px;
            background: white;
            color: #171a43;
            width: 55px;
            height: 55px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 12px;
            font-weight: bold;
            box-shadow: 0 5px 15px rgba(0,0,0,0.08);
        }

        .floating-card {
            position: absolute;
            top: 10px;
            left: 75px;
            background: white;
            color: #7048e8;
            padding: 11px 15px;
            border-radius: 10px;
            box-shadow: 0 5px 15px rgba(70, 50, 120, 0.12);
        }

        /* Right Registration Panel */

        .form-panel {
            width: 50%;
            padding: 25px 30px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: #fff;
        }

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

        /* Form Fields */

        .form-label {
            font-weight: 600;
            font-size: 13px;
            color: #353650;
            margin-bottom: 6px;
        }

        .required {
            color: #dc3545;
        }

        .input-group {
            margin-bottom: 14px;
        }

        .input-group-text {
            background: #fff;
            color: #77788e;
            border-right: none;
            min-width: 42px;
            justify-content: center;
        }

        .form-control {
            border-left: none;
            padding: 10px;
            font-size: 13px;
        }

        .form-control:focus {
            box-shadow: none;
            border-color: #7048e8;
        }

        .input-group:focus-within .input-group-text {
            border-color: #7048e8;
        }

        .password-help {
            display: block;
            color: #88889a;
            font-size: 11px;
            margin-top: -8px;
            margin-bottom: 15px;
        }

        /* Create Account Button */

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

        /* Divider */

        .divider {
            display: flex;
            align-items: center;
            gap: 12px;
            color: #9292a5;
            font-size: 12px;
            margin: 15px 0;
        }

        .divider::before,
        .divider::after {
            content: "";
            flex: 1;
            height: 1px;
            background: #e6e6ed;
        }

        /* Login Link */

        .login-text {
            text-align: center;
            font-size: 12px;
            color: #77788e;
            margin-top: 16px;
        }

        .login-link {
            color: #7048e8;
            text-decoration: none;
            font-weight: 600;
        }

        .login-link:hover {
            text-decoration: underline;
        }

        .alert {
            font-size: 13px;
            padding: 9px 12px;
            margin-bottom: 12px;
        }

        /* Keyboard Accessibility */

        .form-control:focus-visible,
        .btn-register:focus-visible,
        .login-link:focus-visible {
            outline: 3px solid rgba(112, 72, 232, 0.45);
            outline-offset: 3px;
        }

        /* Responsive Design */

        @media (max-width: 768px) {

            body {
                padding: 15px;
            }

            .register-container {
                flex-direction: column;
            }

            .brand-panel,
            .form-panel {
                width: 100%;
            }

            .brand-panel {
                padding: 25px;
            }

            .brand-logo {
                margin-bottom: 18px;
            }

            .brand-heading {
                font-size: 25px;
            }

            .illustration {
                height: 180px;
            }

            .form-panel {
                padding: 25px;
            }
        }

        @media (max-width: 400px) {

            .brand-heading {
                font-size: 22px;
            }

            .laptop {
                width: 175px;
                height: 120px;
            }

            .laptop::after {
                width: 195px;
            }

            .plant {
                font-size: 35px;
                left: 8px;
            }

            .github-icon {
                right: 8px;
            }

            .floating-card {
                left: 35px;
            }
        }

    </style>
</head>

<body>

<div class="register-container">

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

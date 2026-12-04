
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

        /* Main Login Container */

        .login-container {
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
            font-size: 29px;
            font-weight: 800;
            color: #171a43;
            line-height: 1.3;
            margin-bottom: 10px;
        }

        .brand-heading span {
            color: #7048e8;
        }

        .brand-description {
            color: #62647e;
            font-size: 14px;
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

        /* Right Login Panel */

        .form-panel {
            width: 50%;
            padding: 25px 30px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: #fff;
        }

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

        .form-label {
            font-weight: 600;
            font-size: 13px;
            color: #353650;
            margin-bottom: 6px;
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

        /* Sign In Button */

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

        /* GitHub Button */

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

        /* Sign Up */

        .signup-text {
            text-align: center;
            font-size: 12px;
            color: #77788e;
            margin-top: 16px;
            margin-bottom: 0;
        }

        .alert {
            font-size: 13px;
            padding: 9px 12px;
            margin-bottom: 12px;
        }

        /* Keyboard Accessibility */

        .form-control:focus-visible,
        .btn-signin:focus-visible,
        .btn-github:focus-visible,
        .forgot-link:focus-visible,
        .signup-link:focus-visible {
            outline: 3px solid rgba(112, 72, 232, 0.45);
            outline-offset: 3px;
        }

        /* Responsive Design */

        @media (max-width: 768px) {

            body {
                padding: 15px;
            }

            .login-container {
                flex-direction: column;
                min-height: auto;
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

<div class="login-container">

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

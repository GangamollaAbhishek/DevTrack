
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>500 - Internal Server Error</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/vendor/bootstrap/css/bootstrap.min.css">
</head>

<body>

    <div class="container text-center mt-5">
        <h1 class="display-1 fw-bold text-danger">500</h1>
        <h2>Internal Server Error</h2>
        <p class="text-muted">
            Something went wrong on our server. Please try again later.
        </p>

        <a href="${pageContext.request.contextPath}/"
           class="btn btn-primary">
            Go to Home
        </a>
    </div>

</body>
</html>

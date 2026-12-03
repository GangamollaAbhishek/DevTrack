<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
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
 
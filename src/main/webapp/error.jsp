<%@ page isErrorPage="true" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Something went wrong</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="auth-page">
<%@ include file="logo_defs.jspf" %>
<%@ include file="bg3d.jspf" %>
<div class="auth-wrapper">
    <div class="auth-box" style="text-align:center;">
        <h1>Krupa Care</h1>
        <p class="subtitle">Something went wrong</p>
        <div class="error-box" style="text-align:left;">
            An unexpected error occurred while processing your request.
            <% if (exception != null) { %>
                <br><br><span style="opacity:0.8;font-size:11px;"><%= exception.getClass().getSimpleName() %>: <%= exception.getMessage() %></span>
            <% } %>
        </div>
        <a href="dashboard" class="btn" style="width:100%;">Back to workspace</a>
        <a href="login.jsp" class="btn secondary" style="width:100%;margin-top:8px;">Back to login</a>
    </div>
</div>
</body>
</html>

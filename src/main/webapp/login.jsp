<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Login</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body class="auth-page">
<%@ include file="logo_defs.jspf" %>
<%@ include file="bg3d.jspf" %>
<div class="auth-wrapper">

    <div class="auth-box">
        <div class="logo-mark-large"><svg viewBox="0 0 100 100"><use href="#krupaLogoSymbol"/></svg></div>
        <h1>Krupa Care</h1>
        <p class="subtitle">Diagnostic Lab Management System</p>

        <%
            String error = (String) request.getAttribute("errorMsg");
            if (error != null) {
        %>
            <div class="error-box"><%= error %></div>
        <%
            }
            if ("true".equals(request.getParameter("registered"))) {
        %>
            <div class="success-box">Account created successfully. Please log in.</div>
        <%
            }
            if ("true".equals(request.getParameter("loggedout"))) {
        %>
            <div class="success-box">You have been logged out.</div>
        <%
            }
        %>

        <form action="login" method="post">
            <label>Username</label>
            <input type="text" name="username" required>

            <label>Password</label>
            <div class="password-field">
                <input type="password" name="password" id="passwordInput" required>
                <button type="button" class="show-password-toggle" id="passwordToggleBtn" onclick="togglePassword('passwordInput', this)" aria-label="Show password">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="18" height="18">
                        <path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7-11-7-11-7z"/>
                        <circle cx="12" cy="12" r="3"/>
                    </svg>
                </button>
            </div>

            <button type="submit" class="btn" style="width:100%;">Login</button>
        </form>

        <p class="auth-switch">Don't have an account? <a href="register.jsp">Register here</a></p>
        <p class="auth-switch" style="margin-top:6px;">Default admin login: admin / admin123</p>
    </div>
</div>
<script>
    var EYE_OPEN_ICON = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="18" height="18">' +
        '<path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7-11-7-11-7z"/><circle cx="12" cy="12" r="3"/></svg>';
    var EYE_CLOSED_ICON = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="18" height="18">' +
        '<path d="M17.94 17.94A10.94 10.94 0 0 1 12 20c-7 0-11-8-11-8a21.8 21.8 0 0 1 5.06-6.06M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a21.8 21.8 0 0 1-3.22 4.44M14.12 14.12a3 3 0 1 1-4.24-4.24"/>' +
        '<line x1="1" y1="1" x2="23" y2="23"/></svg>';

    function togglePassword(inputId, btn) {
        var input = document.getElementById(inputId);
        var isHidden = input.type === "password";
        input.type = isHidden ? "text" : "password";
        btn.innerHTML = isHidden ? EYE_CLOSED_ICON : EYE_OPEN_ICON;
        btn.setAttribute("aria-label", isHidden ? "Hide password" : "Show password");
    }
</script>
</body>
</html>

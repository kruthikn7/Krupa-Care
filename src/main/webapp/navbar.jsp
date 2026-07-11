<%@ page import="com.krupacare.model.User" %>
<%
    User loggedInUser = (User) session.getAttribute("user");
    if (loggedInUser == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<%@ include file="logo_defs.jspf" %>
<%@ include file="bg3d.jspf" %>
<div class="navbar">
    <div class="glass-logo">
        <span class="logo-mark">
            <svg viewBox="0 0 100 100"><use href="#krupaLogoSymbol"/></svg>
        </span>
        <span class="logo-text">Krupa<span>Care</span></span>
    </div>
    <div class="nav-links">
        <a href="dashboard">Workspace</a>
        <a href="patient">Patients</a>
        <a href="patient?action=add">New Order</a>
        <a href="report">Reports</a>
        <a href="bills">Bills</a>

        <div class="nav-dropdown" id="statsDropdown">
            <span class="nav-dropdown-toggle" onclick="toggleDropdown('statsDropdown')">Statistics</span>
            <div class="nav-dropdown-menu">
                <a href="statistics?type=dayclosing">Day Closing Summary</a>
                <a href="statistics?type=duereport">Bill Due Report</a>
                <a href="statistics?type=receipts">Receipts</a>
                <a href="statistics?type=revenuerange">Revenue by Date Range</a>
            </div>
        </div>

        <div class="nav-dropdown" id="settingsDropdown">
            <span class="nav-dropdown-toggle" onclick="toggleDropdown('settingsDropdown')">Settings</span>
            <div class="nav-dropdown-menu">
                <a href="reportmaster">Report Master</a>
                <a href="pricelist">Lab Test Price Lists</a>
            </div>
        </div>

        <a href="logout">Logout</a>
        <span class="user-chip">Hi, <%= loggedInUser.getFullName() %></span>
    </div>
</div>
<script>
    function toggleDropdown(id) {
        var el = document.getElementById(id);
        var wasOpen = el.classList.contains('open');
        document.querySelectorAll('.nav-dropdown.open').forEach(function (d) { d.classList.remove('open'); });
        if (!wasOpen) el.classList.add('open');
    }
    document.addEventListener('click', function (e) {
        if (!e.target.closest('.nav-dropdown')) {
            document.querySelectorAll('.nav-dropdown.open').forEach(function (d) { d.classList.remove('open'); });
        }
    });
</script>

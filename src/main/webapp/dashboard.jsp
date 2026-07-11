<%@ page import="com.krupacare.model.Bill, java.util.List, java.text.SimpleDateFormat, java.text.DecimalFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Workspace</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container wide">
    <h2 style="margin-bottom:18px;color:#ffffff;font-size:20px;">Welcome back, <%= loggedInUser.getFullName() %></h2>

    <%
        DecimalFormat df = new DecimalFormat("#,##0.00");
    %>
    <div class="stats-grid">
        <div class="stat-card">
            <div class="stat-value">Rs. <%= df.format(request.getAttribute("todayRevenue")) %></div>
            <div class="stat-label">Today's revenue</div>
        </div>
        <div class="stat-card">
            <div class="stat-value"><%= request.getAttribute("todayOrderCount") %></div>
            <div class="stat-label">Orders today</div>
        </div>
        <div class="stat-card">
            <div class="stat-value"><%= request.getAttribute("totalPatients") %></div>
            <div class="stat-label">Total patients</div>
        </div>
        <div class="stat-card">
            <div class="stat-value">Rs. <%= df.format(request.getAttribute("dueTotal")) %></div>
            <div class="stat-label">Total due</div>
        </div>
    </div>

    <div class="card">
        <h2>Quick actions</h2>
        <div class="quick-links">
            <a href="patient?action=add">New Order</a>
            <a href="patient?action=register">Register Patient</a>
            <a href="patient">View all patients</a>
            <a href="report">Lab Reports</a>
            <a href="bills">Bills</a>
            <a href="statistics?type=dayclosing">Day Closing Summary</a>
        </div>
    </div>

    <div class="card">
        <h2>Recent orders</h2>
        <%
            List<Bill> recentBills = (List<Bill>) request.getAttribute("recentBills");
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm a");
            if (recentBills == null || recentBills.isEmpty()) {
        %>
            <p class="empty-msg">No orders yet. Click "New Order" to register your first patient visit.</p>
        <%
            } else {
        %>
        <table>
            <tr>
                <th>#</th><th>Patient</th><th>Patient No</th><th>Referred by</th>
                <th>Order date</th><th>Status</th><th>Amount</th><th>Printed</th><th></th>
            </tr>
            <%
                for (Bill b : recentBills) {
            %>
            <tr>
                <td>#<%= b.getBillId() %></td>
                <td><%= b.getPatientName() %></td>
                <td><%= b.getPatientNo() != null ? b.getPatientNo() : "-" %></td>
                <td><%= b.getDoctorName() != null ? b.getDoctorName() : "Self" %></td>
                <td><%= sdf.format(b.getBillDate()) %></td>
                <td><span class="badge <%= "DUE".equals(b.getStatus()) ? "due" : "paid" %>"><%= b.getStatus() %></span></td>
                <td>Rs. <%= df.format(b.getTotalAmount()) %> <span style="color:#9aa;font-size:11px;">(<%= b.getPaymentMode() %>)</span></td>
                <td><%= b.isPrinted() ? "<span class=\"badge completed\">Printed</span>" : "<span class=\"badge pending\">Not printed</span>" %></td>
                <td><a class="btn small secondary" href="bill?id=<%= b.getBillId() %>">Details</a></td>
            </tr>
            <%
                }
            %>
        </table>
        <%
            }
        %>
    </div>
</div>
<footer>Krupa Care - Diagnostic Lab Management System</footer>
</body>
</html>

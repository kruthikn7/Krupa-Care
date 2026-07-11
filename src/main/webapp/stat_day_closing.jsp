<%@ page import="com.krupacare.model.Bill, java.util.List, java.text.SimpleDateFormat, java.text.DecimalFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Day Closing Summary</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container">
    <div class="card">
        <h2>Day closing summary</h2>
        <form class="search-bar" action="statistics" method="get">
            <input type="hidden" name="type" value="dayclosing">
            <input type="date" name="date" value="<%= request.getAttribute("selectedDate") %>">
            <button type="submit" class="btn">View</button>
        </form>
    </div>

    <%
        DecimalFormat df = new DecimalFormat("#,##0.00");
    %>
    <div class="total-banner">
        Rs. <%= df.format(request.getAttribute("total")) %>
        <span>Total collected on <%= request.getAttribute("selectedDate") %></span>
    </div>

    <div class="card">
        <h2>Payment mode breakdown</h2>
        <div class="mini-stats">
            <div class="mini">Cash<br><b>Rs. <%= df.format(request.getAttribute("cash")) %></b></div>
            <div class="mini">Card<br><b>Rs. <%= df.format(request.getAttribute("card")) %></b></div>
            <div class="mini">UPI<br><b>Rs. <%= df.format(request.getAttribute("upi")) %></b></div>
        </div>
    </div>

    <div class="card">
        <h2>Orders on this day</h2>
        <%
            List<Bill> bills = (List<Bill>) request.getAttribute("bills");
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
            if (bills == null || bills.isEmpty()) {
        %>
            <p class="empty-msg">No orders on this date.</p>
        <%
            } else {
        %>
        <table>
            <tr><th>Time</th><th>Patient</th><th>Amount</th><th>Mode</th><th>Status</th></tr>
            <%
                for (Bill b : bills) {
            %>
            <tr>
                <td><%= sdf.format(b.getBillDate()) %></td>
                <td><%= b.getPatientName() %></td>
                <td>Rs. <%= df.format(b.getTotalAmount()) %></td>
                <td><%= b.getPaymentMode() %></td>
                <td><span class="badge <%= "DUE".equals(b.getStatus()) ? "due" : "paid" %>"><%= b.getStatus() %></span></td>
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
</body>
</html>

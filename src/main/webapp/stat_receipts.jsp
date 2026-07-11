<%@ page import="com.krupacare.model.Bill, java.util.List, java.text.SimpleDateFormat, java.text.DecimalFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Receipts</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container">
    <div class="card">
        <h2>Receipts</h2>
        <form class="search-bar" action="statistics" method="get">
            <input type="hidden" name="type" value="receipts">
            <input type="date" name="date" value="<%= request.getAttribute("selectedDate") %>">
            <button type="submit" class="btn">View</button>
        </form>

        <%
            List<Bill> bills = (List<Bill>) request.getAttribute("bills");
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
            DecimalFormat df = new DecimalFormat("#,##0.00");
            if (bills == null || bills.isEmpty()) {
        %>
            <p class="empty-msg">No receipts on this date.</p>
        <%
            } else {
        %>
        <table>
            <tr><th>Time</th><th>Receipt no</th><th>Patient</th><th>Amount</th><th>Mode</th></tr>
            <%
                for (Bill b : bills) {
            %>
            <tr>
                <td><%= sdf.format(b.getBillDate()) %></td>
                <td>RCPT-<%= b.getBillId() %></td>
                <td><%= b.getPatientName() %></td>
                <td>Rs. <%= df.format(b.getAmountPaid()) %></td>
                <td><%= b.getPaymentMode() %></td>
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

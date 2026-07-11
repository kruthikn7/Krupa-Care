<%@ page import="com.krupacare.model.Bill, java.util.List, java.text.SimpleDateFormat, java.text.DecimalFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Bill Due Report</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container">
    <%
        DecimalFormat df = new DecimalFormat("#,##0.00");
    %>
    <div class="total-banner">
        Rs. <%= df.format(request.getAttribute("totalDue")) %>
        <span>Total outstanding across all due bills</span>
    </div>

    <div class="card">
        <h2>Bill due report</h2>
        <%
            List<Bill> dueBills = (List<Bill>) request.getAttribute("dueBills");
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm a");
            if (dueBills == null || dueBills.isEmpty()) {
        %>
            <p class="empty-msg">No due bills. Everything is settled.</p>
        <%
            } else {
        %>
        <table>
            <tr><th>Bill no</th><th>Patient</th><th>Date</th><th>Total</th><th>Paid</th><th>Due</th><th></th></tr>
            <%
                for (Bill b : dueBills) {
            %>
            <tr>
                <td>#<%= b.getBillId() %></td>
                <td><%= b.getPatientName() %></td>
                <td><%= sdf.format(b.getBillDate()) %></td>
                <td>Rs. <%= df.format(b.getTotalAmount()) %></td>
                <td>Rs. <%= df.format(b.getAmountPaid()) %></td>
                <td><span class="badge due">Rs. <%= df.format(b.getDueAmount()) %></span></td>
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
</body>
</html>

<%@ page import="com.krupacare.model.Bill, java.util.List, java.text.SimpleDateFormat, java.text.DecimalFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Bills</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container wide">
    <div class="card">
        <h2>Bills</h2>

        <form class="search-bar" action="bills" method="get">
            <input type="text" name="patientName" placeholder="Patient name / mobile" value="<%= request.getParameter("patientName") != null ? request.getParameter("patientName") : "" %>">
            <input type="text" name="patientNo" placeholder="Patient no." value="<%= request.getParameter("patientNo") != null ? request.getParameter("patientNo") : "" %>">
            <input type="text" name="billId" placeholder="Bill no." value="<%= request.getParameter("billId") != null ? request.getParameter("billId") : "" %>">
            <input type="text" name="labNo" placeholder="Lab no." value="<%= request.getParameter("labNo") != null ? request.getParameter("labNo") : "" %>">
            <select name="status">
                <option value="">All statuses</option>
                <option value="PAID" <%= "PAID".equals(request.getParameter("status")) ? "selected" : "" %>>Paid</option>
                <option value="DUE" <%= "DUE".equals(request.getParameter("status")) ? "selected" : "" %>>Due</option>
            </select>
            <button type="submit" class="btn">Search</button>
        </form>

        <%
            List<Bill> bills = (List<Bill>) request.getAttribute("bills");
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm a");
            DecimalFormat df = new DecimalFormat("#,##0.00");
            if (bills == null || bills.isEmpty()) {
        %>
            <p class="empty-msg">No bills found.</p>
        <%
            } else {
        %>
        <table>
            <tr>
                <th>Bill no</th><th>Patient</th><th>Patient no</th><th>Referred by</th>
                <th>Date</th><th>Amount</th><th>Payment mode</th><th>Status</th><th></th>
            </tr>
            <%
                for (Bill b : bills) {
            %>
            <tr>
                <td>#<%= b.getBillId() %></td>
                <td><%= b.getPatientName() %></td>
                <td><%= b.getPatientNo() != null ? b.getPatientNo() : "-" %></td>
                <td><%= b.getDoctorName() != null ? b.getDoctorName() : "Self" %></td>
                <td><%= sdf.format(b.getBillDate()) %></td>
                <td>Rs. <%= df.format(b.getTotalAmount()) %></td>
                <td><%= b.getPaymentMode() %></td>
                <td><span class="badge <%= "DUE".equals(b.getStatus()) ? "due" : "paid" %>"><%= b.getStatus() %></span></td>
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

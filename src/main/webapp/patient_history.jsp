<%@ page import="com.krupacare.model.Patient, com.krupacare.model.PatientTest, com.krupacare.model.Bill, java.util.List, java.text.SimpleDateFormat, java.text.DecimalFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Patient History</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container">
    <%
        Patient patient = (Patient) request.getAttribute("patient");
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm a");
        DecimalFormat df = new DecimalFormat("#,##0.00");
    %>
    <% if (patient == null) { %>
        <div class="card"><p class="empty-msg">Patient not found.</p></div>
    <% } else { %>

    <div class="card">
        <h2>Patient details</h2>
        <div class="form-row">
            <div><strong>Name:</strong> <%= patient.getInitial() != null ? patient.getInitial() + " " : "" %><%= patient.getName() %></div>
            <div><strong>Patient No:</strong> <%= patient.getPatientNo() != null ? patient.getPatientNo() : "-" %></div>
        </div>
        <div class="form-row" style="margin-top:10px;">
            <div><strong>Age / Sex:</strong> <%= patient.getAgeDisplay() %> / <%= patient.getSex() %></div>
            <div><strong>Doctor:</strong> <%= patient.getDoctorName() != null ? patient.getDoctorName() : "Self" %></div>
        </div>
        <div class="form-row" style="margin-top:10px;">
            <div><strong>Mobile:</strong> <%= patient.getMobile() != null ? patient.getMobile() : "-" %></div>
            <div><strong>Email:</strong> <%= patient.getEmail() != null ? patient.getEmail() : "-" %></div>
        </div>
        <div style="margin-top:10px;"><strong>Address:</strong> <%= patient.getAddress() != null ? patient.getAddress() : "-" %></div>
        <div style="margin-top:10px;"><strong>Registered on:</strong> <%= patient.getCreatedAt() != null ? sdf.format(patient.getCreatedAt()) : "-" %></div>
        <a href="patient?action=add" class="btn small" style="margin-top:16px;">Add new order</a>
    </div>

    <div class="card">
        <h2>Test history</h2>
        <%
            List<PatientTest> tests = (List<PatientTest>) request.getAttribute("testHistory");
            if (tests == null || tests.isEmpty()) {
        %>
            <p class="empty-msg">No tests recorded yet for this patient.</p>
        <%
            } else {
        %>
        <table>
            <tr><th>Test name</th><th>Price</th><th>Date</th><th>Status</th><th>Value / result</th></tr>
            <%
                for (PatientTest t : tests) {
            %>
            <tr>
                <td><%= t.getTestName() %></td>
                <td>Rs. <%= df.format(t.getPrice()) %></td>
                <td><%= t.getTestDate() != null ? sdf.format(t.getTestDate()) : "-" %></td>
                <td><span class="badge <%= "COMPLETED".equalsIgnoreCase(t.getStatus()) ? "completed" : "pending" %>"><%= t.getStatus() %></span></td>
                <td><%= t.getResult() != null ? t.getResult() : "-" %></td>
            </tr>
            <%
                }
            %>
        </table>
        <%
            }
        %>
    </div>

    <div class="card">
        <h2>Billing history</h2>
        <%
            List<Bill> bills = (List<Bill>) request.getAttribute("billHistory");
            if (bills == null || bills.isEmpty()) {
        %>
            <p class="empty-msg">No bills generated yet for this patient.</p>
        <%
            } else {
        %>
        <table>
            <tr><th>Bill ID</th><th>Date</th><th>Amount</th><th>Due</th><th>Payment mode</th><th>Status</th><th></th></tr>
            <%
                for (Bill b : bills) {
            %>
            <tr>
                <td>#<%= b.getBillId() %></td>
                <td><%= sdf.format(b.getBillDate()) %></td>
                <td>Rs. <%= df.format(b.getTotalAmount()) %></td>
                <td><%= b.getDueAmount() > 0 ? "Rs. " + df.format(b.getDueAmount()) : "-" %></td>
                <td><%= b.getPaymentMode() %></td>
                <td><span class="badge <%= "DUE".equals(b.getStatus()) ? "due" : "paid" %>"><%= b.getStatus() %></span></td>
                <td><a class="btn small secondary" href="bill?id=<%= b.getBillId() %>">View invoice</a></td>
            </tr>
            <%
                }
            %>
        </table>
        <%
            }
        %>
    </div>
    <% } %>
</div>
</body>
</html>

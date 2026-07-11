<%@ page import="com.krupacare.model.Bill, java.util.List, java.util.Map, java.text.SimpleDateFormat, java.text.DecimalFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Revenue by Date Range</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container">
    <div class="card">
        <h2>Revenue by date range</h2>
        <form action="statistics" method="get" class="search-bar">
            <input type="hidden" name="type" value="revenuerange">

            <select name="fromMonth" style="min-width:130px;">
                <%
                    String[] months = {"January","February","March","April","May","June","July","August","September","October","November","December"};
                    Integer selFromMonth = (Integer) request.getAttribute("fromMonth");
                    for (int m = 1; m <= 12; m++) {
                %>
                <option value="<%= m %>" <%= (selFromMonth != null && selFromMonth == m) ? "selected" : "" %>><%= months[m-1] %></option>
                <% } %>
            </select>
            <input type="number" name="fromYear" style="width:100px;" value="<%= request.getAttribute("fromYear") %>" placeholder="From year">

            <span style="align-self:center;color:#6B7280;font-weight:700;font-size:13px;">to</span>

            <select name="toMonth" style="min-width:130px;">
                <%
                    Integer selToMonth = (Integer) request.getAttribute("toMonth");
                    for (int m = 1; m <= 12; m++) {
                %>
                <option value="<%= m %>" <%= (selToMonth != null && selToMonth == m) ? "selected" : "" %>><%= months[m-1] %></option>
                <% } %>
            </select>
            <input type="number" name="toYear" style="width:100px;" value="<%= request.getAttribute("toYear") %>" placeholder="To year">

            <button type="submit" class="btn">View</button>
        </form>
    </div>

    <%
        DecimalFormat df = new DecimalFormat("#,##0.00");
    %>
    <div class="total-banner">
        Rs. <%= df.format(request.getAttribute("total")) %>
        <span>Total revenue from <%= request.getAttribute("fromDate") %> to <%= request.getAttribute("toDate") %></span>
    </div>

    <div class="card">
        <h2>Category-wise breakdown</h2>
        <%
            Map<String, Double> categoryTotals = (Map<String, Double>) request.getAttribute("categoryTotals");
            if (categoryTotals == null || categoryTotals.isEmpty()) {
        %>
            <p class="empty-msg">No billing data for this period.</p>
        <%
            } else {
        %>
        <table>
            <tr><th>Category</th><th>Revenue</th></tr>
            <%
                for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            %>
            <tr>
                <td><%= entry.getKey() %></td>
                <td>Rs. <%= df.format(entry.getValue()) %></td>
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
        <h2>Bills in this period</h2>
        <%
            List<Bill> bills = (List<Bill>) request.getAttribute("bills");
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm a");
            if (bills == null || bills.isEmpty()) {
        %>
            <p class="empty-msg">No bills found for this period.</p>
        <%
            } else {
        %>
        <table>
            <tr><th>Bill no</th><th>Patient</th><th>Date</th><th>Amount</th><th>Mode</th><th>Status</th></tr>
            <%
                for (Bill b : bills) {
            %>
            <tr>
                <td>#<%= b.getBillId() %></td>
                <td><%= b.getPatientName() %></td>
                <td><%= sdf.format(b.getBillDate()) %></td>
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

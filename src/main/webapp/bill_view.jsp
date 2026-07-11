<%@ page import="com.krupacare.model.BillItem, com.krupacare.model.PatientTest, java.util.List, java.text.DecimalFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Invoice</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container">
    <div class="card">
        <h2>Order #<%= request.getAttribute("billId") %></h2>
        <%
            List<BillItem> items = (List<BillItem>) request.getAttribute("items");
            List<PatientTest> results = (List<PatientTest>) request.getAttribute("testResults");
            DecimalFormat df = new DecimalFormat("#,##0.00");
            double total = 0;
        %>
        <table>
            <tr><th>Test name</th><th>Category</th><th>Price</th><th>Value / result</th></tr>
            <%
                if (items != null) {
                    for (BillItem item : items) {
                        total += item.getPrice();
                        String resultValue = "-";
                        if (results != null) {
                            for (PatientTest pt : results) {
                                if (pt.getTestId() == item.getTestId()) {
                                    resultValue = pt.getResult() != null ? pt.getResult() : "-";
                                    break;
                                }
                            }
                        }
            %>
            <tr>
                <td><%= item.getTestName() %></td>
                <td><%= item.getCategory() %></td>
                <td>Rs. <%= df.format(item.getPrice()) %></td>
                <td><%= resultValue %></td>
            </tr>
            <%
                    }
                }
            %>
        </table>
        <h3 style="text-align:right;margin-top:15px;color:#2563EB;">Total: Rs. <%= df.format(total) %></h3>
        <button class="btn" onclick="window.print()">Print invoice</button>
    </div>
</div>
</body>
</html>

<%@ page import="com.krupacare.model.Bill, com.krupacare.model.BillItem, java.util.List, java.util.Map, java.text.SimpleDateFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Reports</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container wide">
    <div class="card">
        <h2>Reports</h2>

        <form class="search-bar" action="report" method="get">
            <input type="text" name="patientNo" placeholder="Patient no." value="<%= request.getParameter("patientNo") != null ? request.getParameter("patientNo") : "" %>">
            <input type="text" name="labNo" placeholder="Lab no." value="<%= request.getParameter("labNo") != null ? request.getParameter("labNo") : "" %>">
            <input type="text" name="mobile" placeholder="Mobile no." value="<%= request.getParameter("mobile") != null ? request.getParameter("mobile") : "" %>">
            <select name="category">
                <option value="">All categories</option>
                <%
                    List<String> categories = (List<String>) request.getAttribute("categories");
                    String selectedCat = request.getParameter("category");
                    if (categories != null) {
                        for (String c : categories) {
                %>
                <option value="<%= c %>" <%= c.equals(selectedCat) ? "selected" : "" %>><%= c %></option>
                <%
                        }
                    }
                %>
            </select>
            <button type="submit" class="btn">Search</button>
        </form>

        <%
            List<Bill> bills = (List<Bill>) request.getAttribute("bills");
            Map<Integer, List<BillItem>> itemsByBill = (Map<Integer, List<BillItem>>) request.getAttribute("itemsByBill");
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            if (bills == null || bills.isEmpty()) {
        %>
            <p class="empty-msg">No lab orders found.</p>
        <%
            } else {
        %>
        <table>
            <tr>
                <th>Date</th><th>Printed</th><th>Patient</th><th>Reg / Lab no</th>
                <th>Lab order tests</th><th></th>
            </tr>
            <%
                for (Bill b : bills) {
                    List<BillItem> items = itemsByBill.get(b.getBillId());
                    StringBuilder testNames = new StringBuilder();
                    if (items != null) {
                        for (int i = 0; i < items.size(); i++) {
                            if (i > 0) testNames.append(", ");
                            testNames.append(items.get(i).getTestName());
                        }
                    }
            %>
            <tr>
                <td><%= sdf.format(b.getBillDate()) %></td>
                <td><%= b.isPrinted() ? "<span class=\"badge completed\">Printed</span>" : "<span class=\"badge pending\">Not printed</span>" %></td>
                <td><%= b.getPatientName() %><br><span style="color:#9aa;font-size:11px;"><%= b.getPatientNo() != null ? b.getPatientNo() : "" %></span></td>
                <td><%= b.getPatientNo() != null ? b.getPatientNo() : "-" %> / <%= b.getLabNo() != null ? b.getLabNo() : "-" %></td>
                <td><%= testNames.length() > 0 ? testNames.toString() : "-" %></td>
                <td>
                    <a class="btn small secondary" href="bill?id=<%= b.getBillId() %>">Show</a>
                    <a class="btn small secondary" href="bill?id=<%= b.getBillId() %>">Print</a>
                </td>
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

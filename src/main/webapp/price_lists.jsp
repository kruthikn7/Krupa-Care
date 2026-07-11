<%@ page import="com.krupacare.model.TestType, java.util.List, java.util.Map" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Price Lists</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container">
    <div class="card">
        <h2>Lab test price lists</h2>
        <%
            if ("true".equals(request.getParameter("saved"))) {
        %>
        <div class="success-box">Prices updated.</div>
        <%
            }
        %>
        <p style="color:#6B7280;font-size:13px;margin-bottom:14px;">Edit any price below, then click "Save all prices" once at the bottom to update everything at once.</p>

        <form action="pricelist" method="post">
            <%
                Map<String, List<TestType>> grouped = (Map<String, List<TestType>>) request.getAttribute("groupedTests");
                if (grouped != null) {
                    for (Map.Entry<String, List<TestType>> entry : grouped.entrySet()) {
            %>
            <h2 style="font-size:14px;margin-top:20px;"><%= entry.getKey().toUpperCase() %></h2>
            <table>
                <%
                    for (TestType t : entry.getValue()) {
                %>
                <tr>
                    <td style="width:70%;"><%= t.getTestName() %></td>
                    <td>
                        <input type="hidden" name="testId" value="<%= t.getTestId() %>">
                        <input type="number" step="0.01" name="price" value="<%= t.getPrice() %>">
                    </td>
                </tr>
                <%
                    }
                %>
            </table>
            <%
                }
            }
            %>
            <button type="submit" class="btn" style="margin-top:20px;">Save all prices</button>
        </form>
    </div>
</div>
</body>
</html>

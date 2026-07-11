<%@ page import="com.krupacare.model.TestType, java.util.List, java.util.Map" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Report Master</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container wide">
    <div class="card">
        <h2>Add a lab test</h2>
        <form action="reportmaster" method="post">
            <div class="form-row">
                <div>
                    <label>Test name</label>
                    <input type="text" name="testName" required>
                </div>
                <div>
                    <label>Category</label>
                    <select name="category">
                        <option value="">-- choose existing --</option>
                        <%
                            List<String> categories = (List<String>) request.getAttribute("categories");
                            if (categories != null) {
                                for (String c : categories) {
                        %>
                        <option value="<%= c %>"><%= c %></option>
                        <%
                                }
                            }
                        %>
                    </select>
                </div>
                <div>
                    <label>Or new category</label>
                    <input type="text" name="newCategory" placeholder="e.g. Immunology">
                </div>
                <div>
                    <label>Price (Rs.)</label>
                    <input type="number" step="0.01" name="price" required>
                </div>
            </div>
            <button type="submit" class="btn">Add test</button>
        </form>
    </div>

    <%
        Map<String, List<TestType>> grouped = (Map<String, List<TestType>>) request.getAttribute("groupedTests");
        if (grouped == null || grouped.isEmpty()) {
    %>
        <div class="card"><p class="empty-msg">No categories yet. Add your first lab test above.</p></div>
    <%
        } else {
            for (Map.Entry<String, List<TestType>> entry : grouped.entrySet()) {
    %>
    <div class="card">
        <h2><%= entry.getKey().toUpperCase() %></h2>
        <table>
            <tr><th>Test name</th><th>Price</th><th></th></tr>
            <%
                for (TestType t : entry.getValue()) {
                    String formId = "editForm" + t.getTestId();
            %>
            <tr>
                <td>
                    <input form="<%= formId %>" type="text" name="testName" value="<%= t.getTestName() %>" style="min-width:260px;">
                </td>
                <td>
                    <input form="<%= formId %>" type="number" step="0.01" name="price" value="<%= t.getPrice() %>" style="width:110px;">
                </td>
                <td>
                    <button form="<%= formId %>" type="submit" class="btn small">Save</button>
                    <a class="btn small secondary" href="reportmaster?delete=<%= t.getTestId() %>"
                       onclick="return confirm('Remove this test?');">Delete</a>
                </td>
            </tr>
            <%
                }
            %>
        </table>

        <%
            // Each row's inputs above are linked to one of these empty forms via the
            // HTML5 form="..." attribute, so they can live outside the <table> where
            // a <form> element is actually valid, while still visually sitting in the row.
            for (TestType t : entry.getValue()) {
                String formId = "editForm" + t.getTestId();
        %>
        <form id="<%= formId %>" action="reportmaster" method="post" style="display:none;">
            <input type="hidden" name="formAction" value="edit">
            <input type="hidden" name="testId" value="<%= t.getTestId() %>">
            <input type="hidden" name="category" value="<%= entry.getKey() %>">
        </form>
        <%
            }
        %>
    </div>
    <%
            }
        }
    %>
</div>
</body>
</html>

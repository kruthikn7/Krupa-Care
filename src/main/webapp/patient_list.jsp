<%@ page import="com.krupacare.model.Patient, java.util.List, java.text.SimpleDateFormat" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Patients</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container wide">
    <div class="card">
        <h2>Patients</h2>

        <form class="search-bar" action="patient" method="get">
            <input type="text" name="name" placeholder="Name search" value="<%= request.getParameter("name") != null ? request.getParameter("name") : "" %>">
            <input type="text" name="patientNo" placeholder="Patient No. search" value="<%= request.getParameter("patientNo") != null ? request.getParameter("patientNo") : "" %>">
            <input type="text" name="mobile" placeholder="Mobile No." value="<%= request.getParameter("mobile") != null ? request.getParameter("mobile") : "" %>">
            <input type="text" name="email" placeholder="Email search" value="<%= request.getParameter("email") != null ? request.getParameter("email") : "" %>">
            <button type="submit" class="btn">Search</button>
            <a href="patient?action=exportcsv" class="btn secondary">CSV</a>
            <a href="patient?action=add" class="btn">New Order</a>
            <a href="patient?action=register" class="btn secondary">Register Patient</a>
        </form>

        <%
            List<Patient> patients = (List<Patient>) request.getAttribute("patients");
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm a");
            if (patients == null || patients.isEmpty()) {
        %>
            <p class="empty-msg">No patients found.</p>
        <%
            } else {
        %>
        <table>
            <tr>
                <th>Name</th><th>Patient No</th><th>Age</th><th>Sex</th><th>Mobile</th>
                <th>Doctor</th><th>Registered On</th><th></th>
            </tr>
            <%
                for (Patient p : patients) {
            %>
            <tr>
                <td><%= p.getInitial() != null ? p.getInitial() + " " : "" %><%= p.getName() %></td>
                <td><%= p.getPatientNo() != null ? p.getPatientNo() : "-" %></td>
                <td><%= p.getAgeDisplay() %></td>
                <td><%= p.getSex() %></td>
                <td><%= p.getMobile() != null ? p.getMobile() : "-" %></td>
                <td><%= p.getDoctorName() != null ? p.getDoctorName() : "Self" %></td>
                <td><%= p.getCreatedAt() != null ? sdf.format(p.getCreatedAt()) : "-" %></td>
                <td><a class="btn small" href="patient?action=history&id=<%= p.getPatientId() %>">Details</a></td>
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

<%@ page import="com.krupacare.model.Doctor, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Krupa Care | Register Patient</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container">
    <div class="card">
        <h2>Register Patient</h2>
        <div class="info-box">This saves just the patient's details. Use "New Order" from the Workspace when you're ready to order tests for them.</div>

        <form action="patient" method="post">
            <input type="hidden" name="action" value="register">

            <div class="form-row">
                <div style="max-width:110px;">
                    <label>Initial</label>
                    <select name="initial">
                        <option value="Mr.">Mr.</option>
                        <option value="Mrs.">Mrs.</option>
                        <option value="Miss.">Miss.</option>
                        <option value="Master">Master</option>
                        <option value="Baby">Baby</option>
                    </select>
                </div>
                <div style="flex:2;">
                    <label>Name</label>
                    <input type="text" name="name" required>
                </div>
                <div>
                    <label>Gender</label>
                    <select name="sex" required>
                        <option value="Male">Male</option>
                        <option value="Female">Female</option>
                        <option value="Other">Other</option>
                    </select>
                </div>
            </div>

            <div class="form-row">
                <div>
                    <label>Mobile</label>
                    <div style="display:flex;gap:6px;">
                        <span style="padding:11px 10px;background:#F3F4F6;border-radius:10px;font-size:13px;color:#6B7280;">+91</span>
                        <input type="tel" name="mobile" placeholder="10-digit mobile number">
                    </div>
                </div>
                <div>
                    <label>Email</label>
                    <input type="email" name="email">
                </div>
            </div>

            <label>Age</label>
            <div class="inline-3">
                <input type="number" name="ageYears" min="0" max="120" placeholder="Years">
                <input type="number" name="ageMonths" min="0" max="11" placeholder="Months">
                <input type="number" name="ageDays" min="0" max="30" placeholder="Days">
            </div>

            <label>Address</label>
            <textarea name="address" rows="2"></textarea>

            <label>Referring doctor</label>
            <select name="doctorId">
                <option value="0">Self / Walk-in</option>
                <%
                    List<Doctor> doctors = (List<Doctor>) request.getAttribute("doctors");
                    if (doctors != null) {
                        for (Doctor d : doctors) {
                %>
                <option value="<%= d.getDoctorId() %>"><%= d.getName() %> (<%= d.getSpecialization() %>)</option>
                <%
                        }
                    }
                %>
            </select>

            <button type="submit" class="btn">Save patient</button>
            <a href="patient" class="btn secondary">Cancel</a>
        </form>
    </div>
</div>
</body>
</html>

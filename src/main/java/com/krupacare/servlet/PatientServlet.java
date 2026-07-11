package com.krupacare.servlet;

import com.krupacare.dao.*;
import com.krupacare.dao.impl.*;
import com.krupacare.model.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Handles:
 *  GET  /patient                        -> list / search patients
 *  GET  /patient?action=add             -> "New Order" form (patient + doctor + tests in one go)
 *  POST /patient?action=add             -> save new order (patient, bill, tests)
 *  GET  /patient?action=register        -> "Register Patient" form (patient only, no tests)
 *  POST /patient?action=register        -> save patient only
 *  GET  /patient?action=history&id=..   -> a single patient's full history
 *  GET  /patient?action=exportcsv       -> download all patients as CSV
 */
@WebServlet("/patient")
public class PatientServlet extends HttpServlet {

    private PatientDAO patientDAO = new PatientDAOImpl();
    private DoctorDAO doctorDAO = new DoctorDAOImpl();
    private RefCenterDAO refCenterDAO = new RefCenterDAOImpl();
    private TestDAO testDAO = new TestDAOImpl();
    private PatientTestDAO patientTestDAO = new PatientTestDAOImpl();
    private BillDAO billDAO = new BillDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getSession().getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");

        if ("add".equals(action)) {
            request.setAttribute("doctors", doctorDAO.getAllDoctors());
            request.setAttribute("refCenters", refCenterDAO.getAllRefCenters());
            request.setAttribute("tests", testDAO.getAllTests());
            request.getRequestDispatcher("add_patient.jsp").forward(request, response);
            return;
        }

        if ("register".equals(action)) {
            request.setAttribute("doctors", doctorDAO.getAllDoctors());
            request.getRequestDispatcher("register_patient.jsp").forward(request, response);
            return;
        }

        if ("history".equals(action)) {
            int patientId = Integer.parseInt(request.getParameter("id"));
            Patient patient = patientDAO.getPatientById(patientId);
            List<PatientTest> tests = patientTestDAO.getTestsByPatient(patientId);
            List<Bill> bills = billDAO.getBillsByPatient(patientId);

            request.setAttribute("patient", patient);
            request.setAttribute("testHistory", tests);
            request.setAttribute("billHistory", bills);
            request.getRequestDispatcher("patient_history.jsp").forward(request, response);
            return;
        }

        if ("exportcsv".equals(action)) {
            exportCsv(response);
            return;
        }

        // default: list / search patients
        String name = request.getParameter("name");
        String patientNo = request.getParameter("patientNo");
        String mobile = request.getParameter("mobile");
        String email = request.getParameter("email");

        List<Patient> patients;
        boolean hasFilter = notEmpty(name) || notEmpty(patientNo) || notEmpty(mobile) || notEmpty(email);
        if (hasFilter) {
            patients = patientDAO.searchPatients(name, patientNo, mobile, email);
        } else {
            patients = patientDAO.getAllPatients();
        }
        request.setAttribute("patients", patients);
        request.getRequestDispatcher("patient_list.jsp").forward(request, response);
    }

    private boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private void exportCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"patients.csv\"");
        PrintWriter out = response.getWriter();
        out.println("Patient No,Name,Age,Sex,Mobile,Email,Doctor,Registered On");
        for (Patient p : patientDAO.getAllPatients()) {
            out.println(String.join(",",
                    csv(p.getPatientNo()), csv(p.getName()), csv(p.getAgeDisplay()), csv(p.getSex()),
                    csv(p.getMobile()), csv(p.getEmail()),
                    csv(p.getDoctorName() == null ? "" : p.getDoctorName()),
                    csv(p.getCreatedAt() == null ? "" : p.getCreatedAt().toString())));
        }
        out.flush();
    }

    private String csv(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");
        if ("register".equals(action)) {
            handleRegisterOnly(request, response, user);
        } else {
            handleNewOrder(request, response, user);
        }
    }

    /** Register Patient - patient demographic capture only, no tests/bill. */
    private void handleRegisterOnly(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        Patient patient = buildPatientFromRequest(request, user);
        int patientId = patientDAO.addPatient(patient);
        if (patientId <= 0) {
            request.setAttribute("errorMsg", "Could not save the patient. Please check the details and try again.");
            try {
                request.getRequestDispatcher("register_patient.jsp").forward(request, response);
            } catch (ServletException e) {
                response.sendRedirect("patient?action=register");
            }
            return;
        }
        response.sendRedirect("patient?action=history&id=" + patientId);
    }

    /** New Order - patient + doctor + tests + bill, all captured together. */
    private void handleNewOrder(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        Patient patient = buildPatientFromRequest(request, user);
        int patientId = patientDAO.addPatient(patient);
        if (patientId <= 0) {
            request.setAttribute("errorMsg", "Could not save the patient. Please check the details and try again.");
            try {
                request.setAttribute("doctors", doctorDAO.getAllDoctors());
                request.setAttribute("refCenters", refCenterDAO.getAllRefCenters());
                request.setAttribute("tests", testDAO.getAllTests());
                request.getRequestDispatcher("add_patient.jsp").forward(request, response);
            } catch (ServletException e) {
                response.sendRedirect("patient?action=add");
            }
            return;
        }

        String[] selectedTestIds = request.getParameterValues("testIds");
        String[] selectedTestValues = request.getParameterValues("testValues");

        Bill bill = new Bill();
        bill.setPatientId(patientId);
        bill.setCreatedBy(user.getUserId());
        bill.setLabNo(request.getParameter("labNo"));
        bill.setDoctorId(parseIntOrZero(request.getParameter("doctorId")));
        String refCenterIdStr = request.getParameter("refCenterId");
        if (notEmpty(refCenterIdStr)) bill.setRefCenterId(Integer.parseInt(refCenterIdStr));
        bill.setRegistrationType(request.getParameter("registrationType"));
        bill.setInsuranceProvider(request.getParameter("insurance"));
        bill.setProvisionalDiagnosis(request.getParameter("provisionalDiagnosis"));
        bill.setNotes(request.getParameter("notes"));
        bill.setRemark(request.getParameter("remark"));
        bill.setEmergencyFlag(request.getParameter("emergencyReport") != null);
        bill.setMlcFlag(request.getParameter("medicoLegalCase") != null);
        String collectionType = request.getParameter("officeCollection") != null ? "Office"
                : (request.getParameter("homeCollection") != null ? "Home" : "Office");
        bill.setCollectionType(collectionType);
        String orderDateStr = request.getParameter("orderDate");
        if (notEmpty(orderDateStr)) bill.setOrderDate(java.sql.Date.valueOf(orderDateStr));
        bill.setPaymentMode(request.getParameter("paymentMode") == null ? "Cash" : request.getParameter("paymentMode"));
        bill.setStatus("DUE".equals(request.getParameter("billStatus")) ? "DUE" : "PAID");

        BillItemDAO billItemDAO = new BillItemDAOImpl();
        double totalAmount = 0;

        if (selectedTestIds != null && selectedTestIds.length > 0 && patientId > 0) {
            for (String tid : selectedTestIds) {
                TestType t = testDAO.getTestById(Integer.parseInt(tid));
                if (t != null) totalAmount += t.getPrice();
            }
            bill.setTotalAmount(totalAmount);
            bill.setAmountPaid("DUE".equals(bill.getStatus()) ? 0 : totalAmount);
            int billId = billDAO.addBill(bill);

            for (int i = 0; i < selectedTestIds.length; i++) {
                int testId = Integer.parseInt(selectedTestIds[i]);
                TestType t = testDAO.getTestById(testId);
                if (t == null) continue;

                String enteredValue = (selectedTestValues != null && i < selectedTestValues.length)
                        ? selectedTestValues[i].trim() : "";

                PatientTest pt = new PatientTest();
                pt.setPatientId(patientId);
                pt.setBillId(billId);
                pt.setTestId(testId);
                pt.setResult(enteredValue.isEmpty() ? null : enteredValue);
                pt.setStatus(enteredValue.isEmpty() ? "PENDING" : "COMPLETED");
                patientTestDAO.addPatientTest(pt);

                BillItem item = new BillItem(testId, t.getTestName(), t.getCategory(), t.getPrice());
                item.setBillId(billId);
                billItemDAO.addBillItem(item);
            }
        } else {
            // no tests picked, but still register the order at zero value
            bill.setTotalAmount(0);
            billDAO.addBill(bill);
        }

        response.sendRedirect("patient?action=history&id=" + patientId);
    }

    private int parseIntOrZero(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }

    private Patient buildPatientFromRequest(HttpServletRequest request, User user) {
        Patient patient = new Patient();
        patient.setInitial(request.getParameter("initial"));
        patient.setName(request.getParameter("name"));
        patient.setAgeYears(parseIntOrZero(request.getParameter("ageYears")));
        patient.setAgeMonths(parseIntOrZero(request.getParameter("ageMonths")));
        patient.setAgeDays(parseIntOrZero(request.getParameter("ageDays")));
        patient.setSex(request.getParameter("sex"));
        patient.setMobile(request.getParameter("mobile"));
        patient.setEmail(request.getParameter("email"));
        patient.setAddress(request.getParameter("address"));
        patient.setDoctorId(parseIntOrZero(request.getParameter("doctorId")));
        patient.setCreatedBy(user.getUserId());
        return patient;
    }
}

package com.krupacare.servlet;

import com.krupacare.dao.BillDAO;
import com.krupacare.dao.BillItemDAO;
import com.krupacare.dao.PatientTestDAO;
import com.krupacare.dao.impl.BillDAOImpl;
import com.krupacare.dao.impl.BillItemDAOImpl;
import com.krupacare.dao.impl.PatientTestDAOImpl;
import com.krupacare.model.Bill;
import com.krupacare.model.BillItem;
import com.krupacare.model.PatientTest;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * GET /bill?id=5   -> shows the printable invoice / lab order for a single bill
 */
@WebServlet("/bill")
public class BillServlet extends HttpServlet {

    private BillItemDAO billItemDAO = new BillItemDAOImpl();
    private BillDAO billDAO = new BillDAOImpl();
    private PatientTestDAO patientTestDAO = new PatientTestDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getSession().getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int billId = Integer.parseInt(request.getParameter("id"));
        List<BillItem> items = billItemDAO.getItemsByBill(billId);
        List<PatientTest> testResults = patientTestDAO.getTestsByBill(billId);

        billDAO.markPrinted(billId);

        request.setAttribute("billId", billId);
        request.setAttribute("items", items);
        request.setAttribute("testResults", testResults);
        request.getRequestDispatcher("bill_view.jsp").forward(request, response);
    }
}

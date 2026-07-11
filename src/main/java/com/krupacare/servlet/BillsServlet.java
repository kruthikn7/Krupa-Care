package com.krupacare.servlet;

import com.krupacare.dao.BillDAO;
import com.krupacare.dao.impl.BillDAOImpl;
import com.krupacare.model.Bill;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * The "Bills" workspace - a searchable ledger of every order/bill,
 * mirroring the Ayuslab Workspace/Bills screen (patient, doctor, order
 * date/time, Paid/Due badge, amount, payment mode, Lab Tests + Details actions).
 */
@WebServlet("/bills")
public class BillsServlet extends HttpServlet {

    private BillDAO billDAO = new BillDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getSession().getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String patientName = request.getParameter("patientName");
        String patientNo = request.getParameter("patientNo");
        String billId = request.getParameter("billId");
        String labNo = request.getParameter("labNo");
        String status = request.getParameter("status");

        boolean hasFilter = notEmpty(patientName) || notEmpty(patientNo) || notEmpty(billId) || notEmpty(labNo) || notEmpty(status);
        List<Bill> bills = hasFilter
                ? billDAO.searchBills(patientName, patientNo, billId, labNo, status)
                : billDAO.getRecentBills(50);

        request.setAttribute("bills", bills);
        request.getRequestDispatcher("bills.jsp").forward(request, response);
    }

    private boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
}

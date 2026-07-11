package com.krupacare.servlet;

import com.krupacare.dao.BillDAO;
import com.krupacare.dao.TestDAO;
import com.krupacare.dao.impl.BillDAOImpl;
import com.krupacare.dao.impl.BillItemDAOImpl;
import com.krupacare.dao.BillItemDAO;
import com.krupacare.dao.impl.TestDAOImpl;
import com.krupacare.model.Bill;
import com.krupacare.model.BillItem;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

/**
 * "Reports" screen - one row per lab order showing which tests were run,
 * with Print / Download / Show actions - mirrors the Ayuslab Reports page.
 * Filters: patient no, lab no, mobile, referred-by doctor, category.
 */
@WebServlet("/report")
public class ReportServlet extends HttpServlet {

    private BillDAO billDAO = new BillDAOImpl();
    private BillItemDAO billItemDAO = new BillItemDAOImpl();
    private TestDAO testDAO = new TestDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getSession().getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String patientNo = request.getParameter("patientNo");
        String labNo = request.getParameter("labNo");
        String mobile = request.getParameter("mobile");
        String category = request.getParameter("category");

        boolean hasFilter = notEmpty(patientNo) || notEmpty(labNo) || notEmpty(mobile);
        List<Bill> bills = hasFilter
                ? billDAO.searchBills(mobile, patientNo, null, labNo, null)
                : billDAO.getRecentBills(50);

        // attach the tests billed under each order, for the "Lab Order Tests" column
        Map<Integer, List<BillItem>> itemsByBill = new LinkedHashMap<>();
        for (Bill b : bills) {
            List<BillItem> items = billItemDAO.getItemsByBill(b.getBillId());
            if (notEmpty(category)) {
                items.removeIf(i -> !category.equalsIgnoreCase(i.getCategory()));
                if (items.isEmpty()) continue;
            }
            itemsByBill.put(b.getBillId(), items);
        }
        bills.removeIf(b -> !itemsByBill.containsKey(b.getBillId()));

        request.setAttribute("bills", bills);
        request.setAttribute("itemsByBill", itemsByBill);
        request.setAttribute("categories", testDAO.getDistinctCategories());
        request.getRequestDispatcher("reports.jsp").forward(request, response);
    }

    private boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
}

package com.krupacare.servlet;

import com.krupacare.dao.BillDAO;
import com.krupacare.dao.PatientDAO;
import com.krupacare.dao.impl.BillDAOImpl;
import com.krupacare.dao.impl.PatientDAOImpl;
import com.krupacare.model.Bill;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private BillDAO billDAO = new BillDAOImpl();
    private PatientDAO patientDAO = new PatientDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        if (session.getAttribute("user") == null) {
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        List<Bill> recentBills = billDAO.getRecentBills(12);
        double todayRevenue = billDAO.getTotalRevenue(today, today);
        int todayOrderCount = billDAO.getBillsByDate(today).size();
        int totalPatients = patientDAO.getAllPatients().size();
        double dueTotal = billDAO.getDueBills().stream().mapToDouble(Bill::getDueAmount).sum();

        request.setAttribute("recentBills", recentBills);
        request.setAttribute("todayRevenue", todayRevenue);
        request.setAttribute("todayOrderCount", todayOrderCount);
        request.setAttribute("totalPatients", totalPatients);
        request.setAttribute("dueTotal", dueTotal);

        request.getRequestDispatcher("dashboard.jsp").forward(request, response);
    }
}

package com.krupacare.servlet;

import com.krupacare.dao.BillDAO;
import com.krupacare.dao.impl.BillDAOImpl;
import com.krupacare.model.Bill;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Statistics dropdown menu: Day Closing Summary, Bill Due Report, Receipts,
 * and Revenue by Date Range are all wired to live data here.
 */
@WebServlet("/statistics")
public class StatisticsServlet extends HttpServlet {

    private BillDAO billDAO = new BillDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getSession().getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String type = request.getParameter("type");
        if (type == null) type = "dayclosing";

        switch (type) {
            case "duereport": {
                List<Bill> dueBills = billDAO.getDueBills();
                double totalDue = dueBills.stream().mapToDouble(Bill::getDueAmount).sum();
                request.setAttribute("dueBills", dueBills);
                request.setAttribute("totalDue", totalDue);
                request.getRequestDispatcher("stat_due_report.jsp").forward(request, response);
                return;
            }
            case "receipts": {
                String date = request.getParameter("date");
                if (date == null || date.isEmpty()) date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
                List<Bill> bills = billDAO.getBillsByDate(date);
                request.setAttribute("bills", bills);
                request.setAttribute("selectedDate", date);
                request.getRequestDispatcher("stat_receipts.jsp").forward(request, response);
                return;
            }
            case "revenuerange": {
                Calendar cal = Calendar.getInstance();
                int currentYear = cal.get(Calendar.YEAR);
                int currentMonth = cal.get(Calendar.MONTH) + 1;

                int fromYear = parseIntOrDefault(request.getParameter("fromYear"), currentYear);
                int fromMonth = parseIntOrDefault(request.getParameter("fromMonth"), currentMonth);
                int toYear = parseIntOrDefault(request.getParameter("toYear"), currentYear);
                int toMonth = parseIntOrDefault(request.getParameter("toMonth"), currentMonth);

                Calendar fromCal = Calendar.getInstance();
                fromCal.clear();
                fromCal.set(fromYear, fromMonth - 1, 1);

                Calendar toCal = Calendar.getInstance();
                toCal.clear();
                toCal.set(toYear, toMonth - 1, 1);
                toCal.set(Calendar.DAY_OF_MONTH, toCal.getActualMaximum(Calendar.DAY_OF_MONTH));

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String fromDate = sdf.format(fromCal.getTime());
                String toDate = sdf.format(toCal.getTime());

                // if the range was entered backwards, swap so the query still makes sense
                if (fromDate.compareTo(toDate) > 0) {
                    String tmp = fromDate; fromDate = toDate; toDate = tmp;
                }

                List<Bill> bills = billDAO.getBillsByDateRange(fromDate, toDate);
                double total = billDAO.getTotalRevenue(fromDate, toDate);
                Map<String, Double> categoryTotals = billDAO.getCategoryWiseTotal(fromDate, toDate);

                request.setAttribute("bills", bills);
                request.setAttribute("total", total);
                request.setAttribute("categoryTotals", categoryTotals);
                request.setAttribute("fromDate", fromDate);
                request.setAttribute("toDate", toDate);
                request.setAttribute("fromMonth", fromMonth);
                request.setAttribute("fromYear", fromYear);
                request.setAttribute("toMonth", toMonth);
                request.setAttribute("toYear", toYear);
                request.getRequestDispatcher("stat_revenue_range.jsp").forward(request, response);
                return;
            }
            case "dayclosing":
            default: {
                String date = request.getParameter("date");
                if (date == null || date.isEmpty()) date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
                List<Bill> bills = billDAO.getBillsByDate(date);
                double total = billDAO.getTotalRevenue(date, date);
                double cash = bills.stream().filter(b -> "Cash".equalsIgnoreCase(b.getPaymentMode())).mapToDouble(Bill::getTotalAmount).sum();
                double card = bills.stream().filter(b -> "Card".equalsIgnoreCase(b.getPaymentMode())).mapToDouble(Bill::getTotalAmount).sum();
                double upi = bills.stream().filter(b -> "UPI".equalsIgnoreCase(b.getPaymentMode())).mapToDouble(Bill::getTotalAmount).sum();
                request.setAttribute("bills", bills);
                request.setAttribute("selectedDate", date);
                request.setAttribute("total", total);
                request.setAttribute("cash", cash);
                request.setAttribute("card", card);
                request.setAttribute("upi", upi);
                request.getRequestDispatcher("stat_day_closing.jsp").forward(request, response);
            }
        }
    }

    private int parseIntOrDefault(String val, int def) {
        try {
            return Integer.parseInt(val);
        } catch (Exception e) {
            return def;
        }
    }
}

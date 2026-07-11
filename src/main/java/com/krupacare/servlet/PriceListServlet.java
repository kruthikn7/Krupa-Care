package com.krupacare.servlet;

import com.krupacare.dao.TestDAO;
import com.krupacare.dao.impl.TestDAOImpl;
import com.krupacare.model.TestType;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

/**
 * Settings > Lab Test Price Lists
 * Shows every test grouped by category with an editable price box next to
 * each one, plus a single "Save all prices" bulk update - mirrors the
 * Ayuslab Price Lists screen.
 */
@WebServlet("/pricelist")
public class PriceListServlet extends HttpServlet {

    private TestDAO testDAO = new TestDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getSession().getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        List<TestType> allTests = testDAO.getAllTests();
        Map<String, List<TestType>> grouped = new TreeMap<>();
        for (TestType t : allTests) {
            grouped.computeIfAbsent(t.getCategory(), k -> new ArrayList<>()).add(t);
        }
        request.setAttribute("groupedTests", grouped);
        request.getRequestDispatcher("price_lists.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getSession().getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String[] testIds = request.getParameterValues("testId");
        String[] prices = request.getParameterValues("price");

        if (testIds != null && prices != null) {
            for (int i = 0; i < testIds.length && i < prices.length; i++) {
                try {
                    int id = Integer.parseInt(testIds[i]);
                    double price = Double.parseDouble(prices[i]);
                    testDAO.updatePrice(id, price);
                } catch (NumberFormatException ignored) {}
            }
        }

        response.sendRedirect("pricelist?saved=true");
    }
}

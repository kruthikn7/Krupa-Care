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
 * Settings > Report Master
 * Lists every test grouped by category, with inline add/edit/delete -
 * mirrors the "Report Master" screen (categories such as HAEMATOLOGY
 * listing individual lab tests underneath).
 */
@WebServlet("/reportmaster")
public class ReportMasterServlet extends HttpServlet {

    private TestDAO testDAO = new TestDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getSession().getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String deleteId = request.getParameter("delete");
        if (deleteId != null) {
            testDAO.deleteTest(Integer.parseInt(deleteId));
            response.sendRedirect("reportmaster");
            return;
        }

        List<TestType> allTests = testDAO.getAllTests();
        Map<String, List<TestType>> grouped = new TreeMap<>();
        for (TestType t : allTests) {
            grouped.computeIfAbsent(t.getCategory(), k -> new ArrayList<>()).add(t);
        }

        request.setAttribute("groupedTests", grouped);
        request.setAttribute("categories", testDAO.getDistinctCategories());
        request.getRequestDispatcher("report_master.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getSession().getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String formAction = request.getParameter("formAction");

        if ("edit".equals(formAction)) {
            TestType t = new TestType();
            t.setTestId(Integer.parseInt(request.getParameter("testId")));
            t.setTestName(request.getParameter("testName"));
            t.setCategory(request.getParameter("category"));
            t.setPrice(Double.parseDouble(request.getParameter("price")));
            testDAO.updateTest(t);
        } else {
            // add - category can be picked from the existing list or typed fresh (New Category)
            String category = request.getParameter("category");
            String newCategory = request.getParameter("newCategory");
            if (newCategory != null && !newCategory.trim().isEmpty()) {
                category = newCategory.trim();
            }
            if (category == null || category.trim().isEmpty()) {
                category = "Uncategorized";
            }
            TestType t = new TestType(
                    request.getParameter("testName"),
                    category,
                    Double.parseDouble(request.getParameter("price"))
            );
            testDAO.addTest(t);
        }

        response.sendRedirect("reportmaster");
    }
}

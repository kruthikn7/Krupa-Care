package com.krupacare.servlet;

import com.krupacare.dao.UserDAO;
import com.krupacare.dao.impl.UserDAOImpl;
import com.krupacare.model.User;
import com.krupacare.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAOImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        User user = userDAO.getUserByUsername(username);

        if (user != null && PasswordUtil.verify(password, user.getPassword())) {
            HttpSession session = request.getSession();
            session.setAttribute("user", user);

            // if the user was trying to do something before being asked to log in
            // (e.g. generate a bill), send them back there.
            String redirectAction = request.getParameter("redirectAction");
            if (redirectAction != null && !redirectAction.isEmpty()) {
                response.sendRedirect(redirectAction);
            } else {
                response.sendRedirect("dashboard");
            }
        } else {
            request.setAttribute("errorMsg", "Invalid username or password.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}

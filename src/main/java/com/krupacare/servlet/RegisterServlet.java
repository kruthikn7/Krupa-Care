package com.krupacare.servlet;

import com.krupacare.dao.UserDAO;
import com.krupacare.dao.impl.UserDAOImpl;
import com.krupacare.model.User;
import com.krupacare.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAOImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String email = request.getParameter("email");

        // check username already exists
        User existing = userDAO.getUserByUsername(username);
        if (existing != null) {
            request.setAttribute("errorMsg", "Username already exists. Please choose another one.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        String hashedPassword = PasswordUtil.hash(password);
        User user = new User(fullName, username, hashedPassword, email, "STAFF");
        int id = userDAO.addUser(user);

        if (id > 0) {
            response.sendRedirect("login.jsp?registered=true");
        } else {
            response.sendRedirect("register.jsp?error=true");
        }
    }
}

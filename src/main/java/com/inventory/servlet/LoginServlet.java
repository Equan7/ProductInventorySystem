package com.inventory.servlet;

import com.inventory.dao.UserDAO;
import com.inventory.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check if already logged in
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            System.out.println("User already logged in - redirecting to dashboard");
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // Show login page
        System.out.println("Showing login page");
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        System.out.println("=================================");
        System.out.println("LOGIN ATTEMPT - DO POST CALLED");
        System.out.println("Username from form: '" + username + "'");
        System.out.println("Password from form: '" + password + "'");
        System.out.println("=================================");

        // Server-side validation [REQUIREMENT]
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {

            System.out.println("VALIDATION FAILED: Username or password empty");
            request.setAttribute("error", "Username and password are required");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        System.out.println("Calling userDAO.authenticateUser with: " + username);

        // Authenticate user
        User user = userDAO.authenticateUser(username, password);

        if (user != null) {
            System.out.println("=================================");
            System.out.println("✅ LOGIN SUCCESSFUL!");
            System.out.println("User ID: " + user.getId());
            System.out.println("Username: " + user.getUsername());
            System.out.println("Full Name: " + user.getFullName());
            System.out.println("Email: " + user.getEmail());
            System.out.println("Role: " + user.getRole());
            System.out.println("=================================");

            // Login successful - create session
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("userRole", user.getRole());
            session.setMaxInactiveInterval(30 * 60); // 30 minutes

            // Create cookie for remember me (optional)
            if ("on".equals(request.getParameter("remember"))) {
                Cookie userCookie = new Cookie("rememberedUser", username);
                userCookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
                response.addCookie(userCookie);
                System.out.println("Remember me cookie created");
            }

            System.out.println("Redirecting to: " + request.getContextPath() + "/dashboard");
            response.sendRedirect(request.getContextPath() + "/dashboard");

        } else {
            System.out.println("=================================");
            System.out.println("❌ LOGIN FAILED for username: " + username);
            System.out.println("=================================");

            // Login failed
            request.setAttribute("error", "Invalid username or password");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        }
    }
}
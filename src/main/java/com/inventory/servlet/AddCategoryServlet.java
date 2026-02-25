package com.inventory.servlet;

import com.inventory.dao.CategoryDAO;
import com.inventory.model.Category;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/add-category")
public class AddCategoryServlet extends HttpServlet {

    private CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String name = request.getParameter("name");
        String description = request.getParameter("description");

        if (name == null || name.trim().isEmpty()) {
            session.setAttribute("message", "Category name is required");
            session.setAttribute("messageType", "error");
            response.sendRedirect(request.getContextPath() + "/categories");
            return;
        }

        Category category = new Category();
        category.setName(name);
        category.setDescription(description);

        boolean success = categoryDAO.addCategory(category);

        if (success) {
            session.setAttribute("message", "Category added successfully!");
            session.setAttribute("messageType", "success");
        } else {
            session.setAttribute("message", "Failed to add category!");
            session.setAttribute("messageType", "error");
        }

        response.sendRedirect(request.getContextPath() + "/categories");
    }
}
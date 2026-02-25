package com.inventory.servlet;

import com.inventory.dao.CategoryDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/delete-category")
public class DeleteCategoryServlet extends HttpServlet {

    private CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/categories");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            boolean success = categoryDAO.deleteCategory(id);

            if (success) {
                session.setAttribute("message", "Category deleted successfully!");
                session.setAttribute("messageType", "success");
            } else {
                session.setAttribute("message", "Failed to delete category!");
                session.setAttribute("messageType", "error");
            }

            response.sendRedirect(request.getContextPath() + "/categories");

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/categories");
        }
    }
}
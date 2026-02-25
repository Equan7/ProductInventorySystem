package com.inventory.servlet;

import com.inventory.dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/delete-product")
public class DeleteProductServlet extends HttpServlet {

    private ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Check login
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Get product ID
        String idStr = request.getParameter("id");
        String confirm = request.getParameter("confirm");

        if (idStr == null || idStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);

            // Check if confirmation is required
            if (confirm == null || !confirm.equals("yes")) {
                // Show confirmation page [REQUIREMENT - Delete confirmation]
                request.setAttribute("productId", id);
                request.setAttribute("productName", productDAO.getProductById(id).getName());
                request.getRequestDispatcher("/WEB-INF/views/delete-confirm.jsp").forward(request, response);
                return;
            }

            // Perform delete
            boolean success = productDAO.deleteProduct(id);

            if (success) {
                session.setAttribute("message", "Product deleted successfully!");
                session.setAttribute("messageType", "success");
            } else {
                session.setAttribute("message", "Failed to delete product!");
                session.setAttribute("messageType", "error");
            }

            response.sendRedirect(request.getContextPath() + "/products");

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/products");
        }
    }
}
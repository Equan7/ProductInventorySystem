package com.inventory.servlet;

import com.inventory.dao.CategoryDAO;
import com.inventory.dao.ProductDAO;
import com.inventory.model.Category;
import com.inventory.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/edit-product")
public class EditProductServlet extends HttpServlet {

    private ProductDAO productDAO = new ProductDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();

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
        if (idStr == null || idStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            Product product = productDAO.getProductById(id);

            if (product == null) {
                response.sendRedirect(request.getContextPath() + "/products");
                return;
            }

            // Get all categories for dropdown
            List<Category> categories = categoryDAO.getAllCategories();

            request.setAttribute("product", product);
            request.setAttribute("categories", categories);

            request.getRequestDispatcher("/WEB-INF/views/edit-product.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/products");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Check login
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Get form parameters
        String idStr = request.getParameter("id");
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String priceStr = request.getParameter("price");
        String quantityStr = request.getParameter("quantity");
        String categoryIdStr = request.getParameter("categoryId");

        // Server-side validation [REQUIREMENT]
        boolean hasError = false;
        StringBuilder errorMessage = new StringBuilder();

        int id = 0;
        try {
            id = Integer.parseInt(idStr);
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        if (name == null || name.trim().isEmpty()) {
            hasError = true;
            errorMessage.append("Product name is required. ");
        }

        BigDecimal price = null;
        try {
            price = new BigDecimal(priceStr);
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                hasError = true;
                errorMessage.append("Price cannot be negative. ");
            }
        } catch (Exception e) {
            hasError = true;
            errorMessage.append("Invalid price format. ");
        }

        int quantity = 0;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity < 0) {
                hasError = true;
                errorMessage.append("Quantity cannot be negative. ");
            }
        } catch (Exception e) {
            hasError = true;
            errorMessage.append("Invalid quantity format. ");
        }

        int categoryId = 0;
        try {
            categoryId = Integer.parseInt(categoryIdStr);
        } catch (Exception e) {
            hasError = true;
            errorMessage.append("Please select a category. ");
        }

        // If validation fails, return to form with errors
        if (hasError) {
            request.setAttribute("error", errorMessage.toString());

            Product product = new Product();
            product.setId(id);
            product.setName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setQuantity(quantity);
            product.setCategoryId(categoryId);

            request.setAttribute("product", product);

            List<Category> categories = categoryDAO.getAllCategories();
            request.setAttribute("categories", categories);

            request.getRequestDispatcher("/WEB-INF/views/edit-product.jsp").forward(request, response);
            return;
        }

        // Create product object
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setCategoryId(categoryId);

        // Update in database
        boolean success = productDAO.updateProduct(product);

        if (success) {
            // Redirect to product list with success message
            session.setAttribute("message", "Product updated successfully!");
            session.setAttribute("messageType", "success");
            response.sendRedirect(request.getContextPath() + "/products");
        } else {
            // Show error
            request.setAttribute("error", "Failed to update product. Please try again.");
            request.setAttribute("product", product);

            List<Category> categories = categoryDAO.getAllCategories();
            request.setAttribute("categories", categories);

            request.getRequestDispatcher("/WEB-INF/views/edit-product.jsp").forward(request, response);
        }
    }
}
package com.inventory.servlet;

import com.inventory.dao.ProductDAO;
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

@WebServlet("/products")
public class ProductListServlet extends HttpServlet {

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

        // PAGINATION PARAMETERS
        int page = 1;
        int recordsPerPage = 5; // Show 5 products per page

        if (request.getParameter("page") != null) {
            try {
                page = Integer.parseInt(request.getParameter("page"));
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        // Handle search if present [REQUIREMENT 4]
        String searchKeyword = request.getParameter("search");
        List<Product> products;
        int totalRecords;
        int totalPages;

        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            // SEARCH WITH PAGINATION
            products = productDAO.searchProductsWithPagination(searchKeyword, page, recordsPerPage);
            totalRecords = productDAO.getSearchResultCount(searchKeyword);
            request.setAttribute("searchKeyword", searchKeyword);
        } else {
            // NORMAL PAGINATION
            products = productDAO.getProductsWithPagination(page, recordsPerPage);
            totalRecords = productDAO.getTotalProductCount();
        }

        // Calculate total pages
        totalPages = (int) Math.ceil(totalRecords * 1.0 / recordsPerPage);

        // CALCULATION FEATURE - Get total inventory value [REQUIREMENT 6]
        BigDecimal totalValue = productDAO.getTotalInventoryValue();

        // Set attributes for JSP
        request.setAttribute("products", products);
        request.setAttribute("totalValue", totalValue);
        request.setAttribute("productCount", products.size());
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("recordsPerPage", recordsPerPage);

        // Forward to JSP
        request.getRequestDispatcher("/WEB-INF/views/product-list.jsp").forward(request, response);
    }
}
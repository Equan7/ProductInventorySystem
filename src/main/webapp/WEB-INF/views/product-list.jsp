<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.math.BigDecimal, com.inventory.model.Product" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Products - Inventory System</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: Arial, sans-serif;
            background-color: #f4f4f4;
        }

        .navbar {
            background-color: #333;
            color: white;
            padding: 15px;
            overflow: hidden;
        }

        .navbar a {
            color: white;
            text-decoration: none;
            padding: 10px 15px;
            float: left;
        }

        .navbar a:hover {
            background-color: #555;
            border-radius: 4px;
        }

        .navbar .user-info {
            float: right;
            padding: 10px 15px;
        }

        .navbar .logout {
            float: right;
            background-color: #dc3545;
            border-radius: 4px;
        }

        .container {
            padding: 20px;
            max-width: 1200px;
            margin: 0 auto;
        }

        h1 {
            color: #333;
            margin-bottom: 20px;
        }

        .message {
            padding: 10px;
            margin-bottom: 20px;
            border-radius: 4px;
        }

        .success {
            background-color: #d4edda;
            color: #155724;
            border: 1px solid #c3e6cb;
        }

        .error {
            background-color: #f8d7da;
            color: #721c24;
            border: 1px solid #f5c6cb;
        }

        .search-section {
            background-color: white;
            padding: 20px;
            border-radius: 5px;
            margin-bottom: 20px;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }

        .search-form {
            display: flex;
            gap: 10px;
        }

        .search-form input[type="text"] {
            flex: 1;
            padding: 10px;
            border: 1px solid #ddd;
            border-radius: 4px;
        }

        .search-form button {
            padding: 10px 20px;
            background-color: #007bff;
            color: white;
            border: none;
            border-radius: 4px;
            cursor: pointer;
        }

        .search-form button:hover {
            background-color: #0056b3;
        }

        .action-bar {
            margin-bottom: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 10px;
        }

        .btn {
            padding: 10px 20px;
            background-color: #28a745;
            color: white;
            text-decoration: none;
            border-radius: 4px;
            display: inline-block;
            border: none;
            cursor: pointer;
            font-size: 14px;
        }

        .btn:hover {
            background-color: #218838;
        }

        .btn-primary {
            background-color: #007bff;
        }

        .btn-primary:hover {
            background-color: #0056b3;
        }

        .btn-info {
            background-color: #17a2b8;
        }

        .btn-info:hover {
            background-color: #138496;
        }

        .btn-edit {
            background-color: #ffc107;
            color: #333;
            padding: 5px 10px;
            text-decoration: none;
            border-radius: 3px;
            margin-right: 5px;
        }

        .btn-edit:hover {
            background-color: #e0a800;
        }

        .btn-delete {
            background-color: #dc3545;
            color: white;
            padding: 5px 10px;
            text-decoration: none;
            border-radius: 3px;
        }

        .btn-delete:hover {
            background-color: #c82333;
        }

        table {
            width: 100%;
            background-color: white;
            border-collapse: collapse;
            border-radius: 5px;
            overflow: hidden;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }

        th {
            background-color: #007bff;
            color: white;
            padding: 12px;
            text-align: left;
        }

        td {
            padding: 12px;
            border-bottom: 1px solid #ddd;
        }

        tr:hover {
            background-color: #f5f5f5;
        }

        .total-value {
            margin-top: 20px;
            background-color: white;
            padding: 15px;
            border-radius: 5px;
            text-align: right;
            font-size: 18px;
            font-weight: bold;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }

        .total-value span {
            color: #28a745;
            font-size: 24px;
            margin-left: 10px;
        }

        .no-results {
            text-align: center;
            padding: 40px;
            background-color: white;
            border-radius: 5px;
            color: #777;
        }

        /* Pagination Styles */
        .pagination {
            display: flex;
            justify-content: center;
            margin: 30px 0 20px;
            gap: 5px;
            flex-wrap: wrap;
        }

        .pagination a, .pagination span {
            padding: 8px 12px;
            text-decoration: none;
            border-radius: 4px;
            transition: background-color 0.3s;
            min-width: 40px;
            text-align: center;
        }

        .pagination a {
            background-color: #007bff;
            color: white;
        }

        .pagination a:hover {
            background-color: #0056b3;
        }

        .pagination .current {
            background-color: #28a745;
            color: white;
            font-weight: bold;
        }

        .pagination .disabled {
            background-color: #6c757d;
            color: white;
            opacity: 0.5;
            cursor: not-allowed;
        }

        .page-info {
            text-align: center;
            margin: 10px 0;
            color: #666;
            font-size: 14px;
        }

        /* Export Dropdown */
        .export-dropdown {
            position: relative;
            display: inline-block;
        }

        .export-menu {
            display: none;
            position: absolute;
            right: 0;
            background-color: white;
            min-width: 160px;
            box-shadow: 0 8px 16px rgba(0,0,0,0.2);
            border-radius: 4px;
            z-index: 1000;
        }

        .export-menu a {
            color: #333;
            padding: 12px 16px;
            text-decoration: none;
            display: block;
            border-bottom: 1px solid #eee;
        }

        .export-menu a:hover {
            background-color: #f8f9fa;
        }

        .export-menu a:last-child {
            border-bottom: none;
        }

        .btn-group {
            display: flex;
            gap: 10px;
            align-items: center;
        }

        .records-info {
            font-size: 14px;
            color: #666;
            margin-left: 10px;
        }
    </style>
</head>
<body>
<div class="navbar">
    <a href="${pageContext.request.contextPath}/dashboard">Home</a>
    <a href="${pageContext.request.contextPath}/products">Products</a>
    <a href="${pageContext.request.contextPath}/categories">Categories</a>
    <span class="user-info">Welcome, ${sessionScope.user.fullName}</span>
    <a href="${pageContext.request.contextPath}/logout" class="logout">Logout</a>
</div>

<div class="container">
    <h1>Product Inventory</h1>

    <%-- Display messages --%>
    <c:if test="${sessionScope.message != null}">
        <div class="message ${sessionScope.messageType}">
                ${sessionScope.message}
        </div>
        <% session.removeAttribute("message"); %>
        <% session.removeAttribute("messageType"); %>
    </c:if>

    <%-- SEARCH FEATURE [REQUIREMENT 4] --%>
    <div class="search-section">
        <form class="search-form" action="${pageContext.request.contextPath}/products" method="get">
            <input type="hidden" name="page" value="1">
            <input type="text" name="search" placeholder="Search by product name, description, or category..."
                   value="${searchKeyword}">
            <button type="submit">Search</button>
            <c:if test="${searchKeyword != null}">
                <a href="${pageContext.request.contextPath}/products" style="padding: 10px; color: #666;">Clear</a>
            </c:if>
        </form>
    </div>

    <div class="action-bar">
        <div>
            <h2 style="display: inline-block;">Product List</h2>
            <span class="records-info">(Total: ${totalRecords} items)</span>
        </div>
        <div class="btn-group">
            <a href="${pageContext.request.contextPath}/add-product" class="btn">+ Add New Product</a>

            <%-- EXPORT DROPDOWN --%>
            <div class="export-dropdown">
                <button class="btn btn-info" onclick="toggleExportMenu()">Export ▼</button>
                <div id="exportMenu" class="export-menu">
                    <a href="${pageContext.request.contextPath}/export-products?format=pdf">Export to PDF</a>
                    <a href="${pageContext.request.contextPath}/export-products?format=excel">Export to Excel</a>
                </div>
            </div>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty products}">
            <div class="no-results">
                <h3>No products found</h3>
                <p>Try adjusting your search or add a new product.</p>
            </div>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Description</th>
                    <th>Price (RM)</th>
                    <th>Quantity</th>
                    <th>Category</th>
                    <th>Total Value (RM)</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="product" items="${products}">
                    <tr>
                        <td>${product.id}</td>
                        <td>${product.name}</td>
                        <td>${product.description}</td>
                        <td>RM${product.price}</td>
                        <td>${product.quantity}</td>
                        <td>${product.categoryName}</td>
                        <td>RM${product.price * product.quantity}</td>
                        <td>
                            <a href="${pageContext.request.contextPath}/edit-product?id=${product.id}" class="btn-edit">Edit</a>
                            <a href="${pageContext.request.contextPath}/delete-product?id=${product.id}" class="btn-delete"
                               onclick="return confirm('Are you sure you want to delete ${product.name}?');">Delete</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>

            <%-- PAGINATION --%>
            <c:if test="${totalPages > 1}">
                <div class="page-info">
                    Showing page ${currentPage} of ${totalPages} (${recordsPerPage} items per page)
                </div>
                <div class="pagination">
                        <%-- Previous button --%>
                    <c:if test="${currentPage > 1}">
                        <a href="${pageContext.request.contextPath}/products?page=${currentPage - 1}${not empty searchKeyword ? '&search='.concat(searchKeyword) : ''}">Previous</a>
                    </c:if>
                    <c:if test="${currentPage == 1}">
                        <span class="disabled">Previous</span>
                    </c:if>

                        <%-- Page numbers --%>
                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <c:choose>
                            <c:when test="${i == currentPage}">
                                <span class="current">${i}</span>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/products?page=${i}${not empty searchKeyword ? '&search='.concat(searchKeyword) : ''}">${i}</a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>

                        <%-- Next button --%>
                    <c:if test="${currentPage < totalPages}">
                        <a href="${pageContext.request.contextPath}/products?page=${currentPage + 1}${not empty searchKeyword ? '&search='.concat(searchKeyword) : ''}">Next</a>
                    </c:if>
                    <c:if test="${currentPage == totalPages}">
                        <span class="disabled">Next</span>
                    </c:if>
                </div>
            </c:if>

            <%-- CALCULATION FEATURE [REQUIREMENT 6] --%>
            <div class="total-value">
                Total Inventory Value: <span>RM${totalValue}</span>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<script>
    // Auto-hide messages after 3 seconds
    setTimeout(function() {
        var messages = document.querySelectorAll('.message');
        messages.forEach(function(msg) {
            msg.style.display = 'none';
        });
    }, 3000);

    // Toggle export menu
    function toggleExportMenu() {
        var menu = document.getElementById('exportMenu');
        if (menu.style.display === 'none' || menu.style.display === '') {
            menu.style.display = 'block';
        } else {
            menu.style.display = 'none';
        }
    }

    // Close menu when clicking outside
    window.onclick = function(event) {
        if (!event.target.matches('.btn-info')) {
            var menu = document.getElementById('exportMenu');
            if (menu && menu.style.display === 'block') {
                menu.style.display = 'none';
            }
        }
    }
</script>
</body>
</html>
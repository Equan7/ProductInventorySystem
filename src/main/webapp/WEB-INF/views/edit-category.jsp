<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Category - Inventory System</title>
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
        }
        .navbar .user-info {
            float: right;
            padding: 10px 15px;
        }
        .navbar .logout {
            float: right;
            background-color: #dc3545;
        }
        .container {
            padding: 20px;
            max-width: 600px;
            margin: 0 auto;
        }
        h1 {
            color: #333;
            margin-bottom: 20px;
        }
        .form-container {
            background-color: white;
            padding: 30px;
            border-radius: 5px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .form-group {
            margin-bottom: 20px;
        }
        label {
            display: block;
            margin-bottom: 5px;
            font-weight: bold;
        }
        input, textarea {
            width: 100%;
            padding: 8px;
            border: 1px solid #ddd;
            border-radius: 4px;
        }
        textarea {
            height: 100px;
            resize: vertical;
        }
        .error {
            color: #dc3545;
            background-color: #f8d7da;
            padding: 10px;
            border-radius: 4px;
            margin-bottom: 20px;
        }
        .form-actions {
            display: flex;
            gap: 10px;
        }
        .btn {
            padding: 10px 20px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            text-decoration: none;
            text-align: center;
            flex: 1;
        }
        .btn-primary {
            background-color: #007bff;
            color: white;
        }
        .btn-secondary {
            background-color: #6c757d;
            color: white;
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
    <h1>Edit Category</h1>

    <div class="form-container">
        <c:if test="${error != null}">
            <div class="error">${error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/edit-category" method="post">
            <input type="hidden" name="id" value="${category.id}">

            <div class="form-group">
                <label for="name">Category Name *</label>
                <input type="text" id="name" name="name" value="${category.name}" required>
            </div>

            <div class="form-group">
                <label for="description">Description</label>
                <textarea id="description" name="description">${category.description}</textarea>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Update Category</button>
                <a href="${pageContext.request.contextPath}/categories" class="btn btn-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>
</body>
</html>
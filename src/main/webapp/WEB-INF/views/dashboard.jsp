<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.inventory.model.User" %>
<%@ page import="java.math.BigDecimal" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Dashboard - Inventory System</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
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

    .navbar .logout:hover {
      background-color: #c82333;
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

    .welcome-message {
      background-color: #d4edda;
      color: #155724;
      padding: 15px;
      border-radius: 4px;
      margin-bottom: 20px;
      border: 1px solid #c3e6cb;
    }

    .stats-container {
      display: flex;
      gap: 20px;
      margin-top: 20px;
    }

    .stat-card {
      background-color: white;
      border-radius: 5px;
      box-shadow: 0 2px 10px rgba(0,0,0,0.1);
      padding: 20px;
      flex: 1;
      text-align: center;
    }

    .stat-card h3 {
      color: #555;
      margin-bottom: 10px;
    }

    .stat-card .stat-value {
      font-size: 32px;
      font-weight: bold;
      color: #007bff;
    }

    .stat-card .stat-label {
      color: #777;
      margin-top: 10px;
    }

    .quick-actions {
      margin-top: 30px;
    }

    .quick-actions h2 {
      color: #333;
      margin-bottom: 15px;
    }

    .action-buttons {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
    }

    .btn {
      padding: 10px 20px;
      background-color: #007bff;
      color: white;
      text-decoration: none;
      border-radius: 4px;
      display: inline-block;
    }

    .btn:hover {
      background-color: #0056b3;
    }

    .btn-success {
      background-color: #28a745;
    }

    .btn-success:hover {
      background-color: #218838;
    }

    .btn-info {
      background-color: #17a2b8;
    }

    .btn-info:hover {
      background-color: #138496;
    }
  </style>
</head>
<body>
<%
  User user = (User) session.getAttribute("user");
  Integer totalProducts = (Integer) request.getAttribute("totalProducts");
  BigDecimal totalValue = (BigDecimal) request.getAttribute("totalValue");
%>

<div class="navbar">
  <a href="${pageContext.request.contextPath}/dashboard">Home</a>
  <a href="${pageContext.request.contextPath}/products">Products</a>
  <a href="${pageContext.request.contextPath}/categories">Categories</a>
  <span class="user-info">Welcome, <%= user.getFullName() %> (<%= user.getUsername() %>)</span>
  <a href="${pageContext.request.contextPath}/logout" class="logout">Logout</a>
</div>

<div class="container">
  <h1>Dashboard</h1>

  <div class="welcome-message">
    Welcome to the Product Inventory Management System. You are logged in as <strong><%= user.getRole() %></strong>.
  </div>

  <div class="stats-container">
    <div class="stat-card">
      <h3>Total Products</h3>
      <div class="stat-value"><%= totalProducts != null ? totalProducts : 0 %></div>
      <div class="stat-label">Products in inventory</div>
    </div>

    <div class="stat-card">
      <h3>Total Inventory Value</h3>
      <div class="stat-value">RM<%= totalValue != null ? totalValue : "0.00" %></div>
      <div class="stat-label">Calculation Feature</div>
    </div>
  </div>

  <div class="quick-actions">
    <h2>Quick Actions</h2>
    <div class="action-buttons">
      <a href="${pageContext.request.contextPath}/add-product" class="btn btn-success">Add New Product</a>
      <a href="${pageContext.request.contextPath}/products" class="btn btn-info">View All Products</a>
      <a href="${pageContext.request.contextPath}/categories" class="btn">Manage Categories</a>
    </div>
  </div>
</div>
</body>
</html>
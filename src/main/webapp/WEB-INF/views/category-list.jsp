<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, com.inventory.model.Category" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Categories - Inventory System</title>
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

    .action-bar {
      margin-bottom: 20px;
      display: flex;
      justify-content: space-between;
      align-items: center;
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
    }

    .btn:hover {
      background-color: #218838;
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

    .form-container {
      background-color: white;
      padding: 20px;
      border-radius: 5px;
      margin-bottom: 30px;
      box-shadow: 0 2px 5px rgba(0,0,0,0.1);
    }

    .form-group {
      margin-bottom: 15px;
    }

    label {
      display: block;
      margin-bottom: 5px;
      font-weight: bold;
    }

    input[type="text"], textarea {
      width: 100%;
      padding: 8px;
      border: 1px solid #ddd;
      border-radius: 4px;
    }

    textarea {
      height: 80px;
      resize: vertical;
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
  <h1>Category Management</h1>

  <%-- Display messages --%>
  <c:if test="${sessionScope.message != null}">
    <div class="message ${sessionScope.messageType}">
        ${sessionScope.message}
    </div>
    <% session.removeAttribute("message"); %>
    <% session.removeAttribute("messageType"); %>
  </c:if>

  <%-- Add Category Form --%>
  <div class="form-container">
    <h2>Add New Category</h2>
    <form action="${pageContext.request.contextPath}/add-category" method="post">
      <div class="form-group">
        <label for="name">Category Name:</label>
        <input type="text" id="name" name="name" required>
      </div>
      <div class="form-group">
        <label for="description">Description:</label>
        <textarea id="description" name="description"></textarea>
      </div>
      <button type="submit" class="btn">Add Category</button>
    </form>
  </div>

  <%-- Categories List --%>
  <div class="action-bar">
    <h2>Categories List</h2>
  </div>

  <c:choose>
    <c:when test="${empty categories}">
      <p>No categories found. Please add a category.</p>
    </c:when>
    <c:otherwise>
      <table>
        <thead>
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th>Description</th>
          <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="category" items="${categories}">
          <tr>
            <td>${category.id}</td>
            <td>${category.name}</td>
            <td>${category.description}</td>
            <td>
              <a href="${pageContext.request.contextPath}/edit-category?id=${category.id}" class="btn-edit">Edit</a>
              <a href="${pageContext.request.contextPath}/delete-category?id=${category.id}" class="btn-delete"
                 onclick="return confirm('Are you sure you want to delete ${category.name}?');">Delete</a>
            </td>
          </tr>
        </c:forEach>
        </tbody>
      </table>
    </c:otherwise>
  </c:choose>
</div>

<script>
  setTimeout(function() {
    var messages = document.querySelectorAll('.message');
    messages.forEach(function(msg) {
      msg.style.display = 'none';
    });
  }, 3000);
</script>
</body>
</html>
package com.inventory.dao;

import com.inventory.model.User;
import com.inventory.util.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class UserDAO {

    // Register new user with encrypted password
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (username, password, full_name, email, role) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;

        System.out.println("--- UserDAO.registerUser ---");
        System.out.println("Registering user: " + user.getUsername());

        try {
            conn = DBConnection.getInstance().getConnection();
            System.out.println("Database connection: OK");

            ps = conn.prepareStatement(sql);

            String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
            System.out.println("Password hashed successfully");

            ps.setString(1, user.getUsername());
            ps.setString(2, hashedPassword);
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getRole() != null ? user.getRole() : "USER");

            int result = ps.executeUpdate();
            System.out.println("Insert result: " + result + " row(s) affected");
            return result > 0;

        } catch (SQLException e) {
            System.out.println("❌ SQL Exception in registerUser:");
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // Authenticate user during login
    public User authenticateUser(String username, String plainPassword) {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        System.out.println("=================================");
        System.out.println("--- UserDAO.authenticateUser ---");
        System.out.println("Looking for username: '" + username + "'");
        System.out.println("Password provided: '" + plainPassword + "'");
        System.out.println("=================================");

        try {
            conn = DBConnection.getInstance().getConnection();
            System.out.println("Database connection: OK");

            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            System.out.println("Executing query: " + sql);

            rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("✅ User FOUND in database!");

                String storedHash = rs.getString("password");
                String dbUsername = rs.getString("username");
                String dbFullName = rs.getString("full_name");
                String dbEmail = rs.getString("email");
                String dbRole = rs.getString("role");
                int dbId = rs.getInt("id");

                System.out.println("Database record:");
                System.out.println("  - ID: " + dbId);
                System.out.println("  - Username: " + dbUsername);
                System.out.println("  - Full Name: " + dbFullName);
                System.out.println("  - Email: " + dbEmail);
                System.out.println("  - Role: " + dbRole);
                System.out.println("  - Stored hash: " + storedHash.substring(0, Math.min(30, storedHash.length())) + "...");

                System.out.println("Checking password with BCrypt...");
                boolean passwordMatches = BCrypt.checkpw(plainPassword, storedHash);
                System.out.println("Password matches: " + passwordMatches);

                if (passwordMatches) {
                    System.out.println("✅✅✅ PASSWORD CORRECT! Login successful!");

                    User user = new User();
                    user.setId(dbId);
                    user.setUsername(dbUsername);
                    user.setPassword(storedHash);
                    user.setFullName(dbFullName);
                    user.setEmail(dbEmail);
                    user.setRole(dbRole);

                    return user;
                } else {
                    System.out.println("❌❌❌ PASSWORD INCORRECT!");
                    System.out.println("Provided password: '" + plainPassword + "'");
                    System.out.println("Stored hash: " + storedHash);
                }
            } else {
                System.out.println("❌ User NOT found in database for username: '" + username + "'");

                // Check if any users exist at all
                Statement checkStmt = null;
                ResultSet checkRs = null;
                try {
                    checkStmt = conn.createStatement();
                    checkRs = checkStmt.executeQuery("SELECT COUNT(*) as count FROM users");
                    if (checkRs.next()) {
                        int totalUsers = checkRs.getInt("count");
                        System.out.println("Total users in database: " + totalUsers);

                        if (totalUsers > 0) {
                            Statement listStmt = null;
                            ResultSet listRs = null;
                            try {
                                listStmt = conn.createStatement();
                                listRs = listStmt.executeQuery("SELECT username FROM users");
                                System.out.println("Available usernames:");
                                while (listRs.next()) {
                                    System.out.println("  - " + listRs.getString("username"));
                                }
                            } finally {
                                if (listRs != null) listRs.close();
                                if (listStmt != null) listStmt.close();
                            }
                        }
                    }
                } finally {
                    if (checkRs != null) checkRs.close();
                    if (checkStmt != null) checkStmt.close();
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ SQL Exception in authenticateUser:");
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        return null;
    }

    // Get user by ID
    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        System.out.println("--- UserDAO.getUserById ---");
        System.out.println("Looking for user ID: " + id);

        try {
            conn = DBConnection.getInstance().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));

                System.out.println("✅ User found: " + user.getUsername());
                return user;
            } else {
                System.out.println("❌ User not found with ID: " + id);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        return null;
    }
}
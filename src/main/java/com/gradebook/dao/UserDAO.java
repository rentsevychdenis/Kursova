package com.gradebook.dao;

import com.gradebook.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User authenticate(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("subject"),
                        rs.getString("studentGroup") // Зчитуємо групу
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Метод для отримання всіх користувачів з бази
    public java.util.List<User> getAllUsers() {
        java.util.List<User> users = new java.util.ArrayList<>();
        String query = "SELECT * FROM users";

        try (Connection conn = DatabaseConnection.getConnection();
             java.sql.Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("subject"),
                        rs.getString("studentGroup") // Зчитуємо групу
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    // Головний метод для додавання нового користувача (з 5 параметрами)
    public boolean addUser(String username, String password, String role, String subject, String studentGroup) {
        String query = "INSERT INTO users (username, password, role, subject, studentGroup) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);
            pstmt.setString(4, subject); // Предмет (для вчителя)
            pstmt.setString(5, studentGroup); // Група (для студента)

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Помилка при додаванні користувача: " + e.getMessage());
            return false;
        }
    }

    // ПЕРЕВАНТАЖЕНІ МЕТОДИ (щоб не зламати AdminController)
    public boolean addUser(String username, String password, String role, String subject) {
        return addUser(username, password, role, subject, null);
    }

    public boolean addUser(String username, String password, String role) {
        return addUser(username, password, role, null, null);
    }

    // Метод для видалення користувача
    public boolean deleteUser(String username) {
        String query = "DELETE FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            int rowsAffected = pstmt.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Помилка при видаленні користувача: " + e.getMessage());
            return false;
        }
    }
}
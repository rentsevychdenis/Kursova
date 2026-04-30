package com.gradebook.dao;

import com.gradebook.model.Grade;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO {

    public GradeDAO() {
        // Оновлено під PostgreSQL: SERIAL замість AUTOINCREMENT, VARCHAR замість TEXT
        String query = "CREATE TABLE IF NOT EXISTS grades (" +
                "id SERIAL PRIMARY KEY, " +
                "student_username VARCHAR(50) NOT NULL, " +
                "subject VARCHAR(100) NOT NULL, " +
                "grade_value REAL NOT NULL, " +
                "control_type VARCHAR(50), " +
                "teacher_username VARCHAR(50), " +
                "date_graded VARCHAR(50))";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(query);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<Grade> getAllGrades() {
        List<Grade> grades = new ArrayList<>();
        // Оновлено studentGroup на student_group
        String query = "SELECT g.*, u.student_group " +
                "FROM grades g " +
                "LEFT JOIN users u ON g.student_username = u.username";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String group = rs.getString("student_group"); // Зчитуємо з нової назви колонки
                if (group == null) group = "Немає групи";

                grades.add(new Grade(
                        rs.getInt("id"),
                        rs.getString("student_username"),
                        group,
                        rs.getString("subject"),
                        rs.getDouble("grade_value"),
                        rs.getString("control_type"),
                        rs.getString("teacher_username"),
                        rs.getString("date_graded")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return grades;
    }

    public List<Grade> getStudentGrades(String studentUsername) {
        List<Grade> grades = new ArrayList<>();
        // Оновлено studentGroup на student_group
        String query = "SELECT g.*, u.student_group " +
                "FROM grades g " +
                "LEFT JOIN users u ON g.student_username = u.username " +
                "WHERE g.student_username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, studentUsername);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String group = rs.getString("student_group"); // Зчитуємо з нової назви колонки
                if (group == null) group = "Немає групи";

                grades.add(new Grade(
                        rs.getInt("id"),
                        rs.getString("student_username"),
                        group,
                        rs.getString("subject"),
                        rs.getDouble("grade_value"),
                        rs.getString("control_type"),
                        rs.getString("teacher_username"),
                        rs.getString("date_graded")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return grades;
    }

    // --- ОНОВЛЕНО: Тепер перевіряє, чи існує студент у базі ---
    public boolean addGrade(String student, String subject, double grade, String controlType, String teacher, String date) {
        String checkQuery = "SELECT 1 FROM users WHERE username = ?";
        String insertQuery = "INSERT INTO grades (student_username, subject, grade_value, control_type, teacher_username, date_graded) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {

            // 1. Перевіряємо, чи є такий користувач у таблиці users
            checkStmt.setString(1, student);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) {
                    // Якщо результат порожній, студента не існує!
                    System.out.println("Помилка БД: Користувача з логіном '" + student + "' не знайдено.");
                    return false;
                }
            }

            // 2. Якщо ми дійшли сюди, значить студент існує. Записуємо оцінку!
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setString(1, student);
                insertStmt.setString(2, subject);
                insertStmt.setDouble(3, grade);
                insertStmt.setString(4, controlType);
                insertStmt.setString(5, teacher);
                insertStmt.setString(6, date);
                return insertStmt.executeUpdate() > 0;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteGrade(int id) {
        String query = "DELETE FROM grades WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    // --- МЕТОД ДЛЯ ОНОВЛЕННЯ ОЦІНКИ В БАЗІ ДАНИХ ---
    public boolean updateGrade(int id, double newValue, String newControlType) {
        String query = "UPDATE grades SET grade_value = ?, control_type = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setDouble(1, newValue);
            pstmt.setString(2, newControlType);
            pstmt.setInt(3, id);

            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
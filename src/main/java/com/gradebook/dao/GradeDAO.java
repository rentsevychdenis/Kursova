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
        String query = "CREATE TABLE IF NOT EXISTS grades (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "student_username TEXT NOT NULL, " +
                "subject TEXT NOT NULL, " +
                "grade_value REAL NOT NULL, " +
                "control_type TEXT, " +
                "teacher_username TEXT, " +
                "date_graded TEXT)";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(query);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<Grade> getAllGrades() {
        List<Grade> grades = new ArrayList<>();
        // Використовуємо LEFT JOIN, щоб "підтягнути" групу з таблиці users
        String query = "SELECT g.*, u.studentGroup " +
                "FROM grades g " +
                "LEFT JOIN users u ON g.student_username = u.username";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String group = rs.getString("studentGroup");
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
        String query = "SELECT g.*, u.studentGroup " +
                "FROM grades g " +
                "LEFT JOIN users u ON g.student_username = u.username " +
                "WHERE g.student_username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, studentUsername);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String group = rs.getString("studentGroup");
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

    public boolean addGrade(String student, String subject, double grade, String controlType, String teacher, String date) {
        String query = "INSERT INTO grades (student_username, subject, grade_value, control_type, teacher_username, date_graded) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, student);
            pstmt.setString(2, subject);
            pstmt.setDouble(3, grade);
            pstmt.setString(4, controlType);
            pstmt.setString(5, teacher);
            pstmt.setString(6, date);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public boolean deleteGrade(int id) {
        String query = "DELETE FROM grades WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    // --- НОВИЙ МЕТОД ДЛЯ ОНОВЛЕННЯ ОЦІНКИ В БАЗІ ДАНИХ ---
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
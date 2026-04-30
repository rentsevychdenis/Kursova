package com.gradebook.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // Твої дані для підключення через Pooler (IPv4)
    private static final String HOST = "aws-1-eu-central-1.pooler.supabase.com";
    private static final String PORT = "6543";
    private static final String DB_NAME = "postgres";
    private static final String USER = "postgres.folsmxtpsovanpiokbrv";

    // !!! ВПИШИ СВІЙ ПАРОЛЬ ТУТ !!!
    private static final String PASSWORD = "wkw321nmb645ker098";

    // Рядок підключення для PostgreSQL
    private static final String URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB_NAME + "?prepareThreshold=0";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initializeDatabase() {
        // Створення таблиці користувачів (PostgreSQL синтаксис)
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id SERIAL PRIMARY KEY," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "password VARCHAR(255) NOT NULL," +
                "role VARCHAR(20) NOT NULL," +
                "subject VARCHAR(100)," +
                "student_group VARCHAR(20)" +
                ");";

        // Створення таблиці оцінок
        String createGradesTable = "CREATE TABLE IF NOT EXISTS grades (" +
                "id SERIAL PRIMARY KEY," +
                "student_username VARCHAR(50) NOT NULL," +
                "subject VARCHAR(100) NOT NULL," +
                "grade_value REAL NOT NULL," +
                "control_type VARCHAR(50)," +
                "teacher_username VARCHAR(50)," +
                "date_graded VARCHAR(50)" +
                ");";

        // Додавання адміна за замовчуванням
        String insertAdmin = "INSERT INTO users (username, password, role) " +
                "VALUES ('admin', 'admin123', 'ADMIN') " +
                "ON CONFLICT (username) DO NOTHING;";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createUsersTable);
            stmt.execute(createGradesTable);
            stmt.execute(insertAdmin);


        } catch (SQLException e) {
            System.err.println("ПОМИЛКА підключення до Supabase: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
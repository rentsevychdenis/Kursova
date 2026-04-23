package com.gradebook.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:gradebook.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {
        // Оновлений запит для створення таблиці (з колонкою studentGroup)
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL," +
                "role TEXT NOT NULL," +
                "subject TEXT," +
                "studentGroup TEXT" + // <--- НОВА КОЛОНКА
                ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Створюємо таблицю (якщо бази ще немає)
            stmt.execute(createUsersTable);

            // 2. ХИТРИЙ ТРЮК: Оновлюємо існуючу таблицю
            // Пробуємо додати нову колонку. Якщо вона вже є, помилку просто ігноруємо.
            try {
                stmt.execute("ALTER TABLE users ADD COLUMN studentGroup TEXT;");
                System.out.println("Колонку studentGroup успішно додано до бази!");
            } catch (SQLException e) {
                // Все добре, колонка вже існує
            }

            // 3. Створення адміна
            stmt.execute("INSERT OR IGNORE INTO users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN');");

            System.out.println("База даних успішно ініціалізована!");
        } catch (SQLException e) {
            System.out.println("Помилка ініціалізації БД: " + e.getMessage());
        }
    }
}
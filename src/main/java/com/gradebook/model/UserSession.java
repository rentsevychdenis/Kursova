package com.gradebook.model;

public class UserSession {
    private static User currentUser;
    private static String currentGroup; // Додано поле для збереження обраного класу

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    // --- НОВІ МЕТОДИ ДЛЯ ОБРАНОЇ ГРУПИ ---
    public static void setCurrentGroup(String group) {
        currentGroup = group;
    }

    public static String getCurrentGroup() {
        return currentGroup;
    }

    public static void cleanUserSession() {
        currentUser = null; // Очищаємо користувача при виході з системи
        currentGroup = null; // Очищаємо обрану групу при виході
    }
}
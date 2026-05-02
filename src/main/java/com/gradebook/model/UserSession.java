package com.gradebook.model;

public class UserSession {
    private static User currentUser;
    private static String currentGroup;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentGroup(String group) {
        currentGroup = group;
    }

    public static String getCurrentGroup() {
        return currentGroup;
    }

    public static void cleanUserSession() {
        currentUser = null;
        currentGroup = null;
    }
}
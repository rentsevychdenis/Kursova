package com.gradebook.model;

public class User {
    private int id;
    private String username;
    private String role;
    private String subject; // поле для викладача
    private String studentGroup; // НОВЕ ПОЛЕ: група для студента

    // Новий універсальний конструктор з усіма полями
    public User(int id, String username, String role, String subject, String studentGroup) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.subject = subject;
        this.studentGroup = studentGroup;
    }

    // Старий конструктор (для викладачів/адмінів, у яких немає групи)
    public User(int id, String username, String role, String subject) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.subject = subject;
        this.studentGroup = null;
    }

    // Найстаріший конструктор (щоб нічого не зламалося)
    public User(int id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.subject = null;
        this.studentGroup = null;
    }

    // --- ГЕТТЕРИ ---
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getSubject() { return subject; }
    public String getStudentGroup() { return studentGroup; } // Новий геттер

    // --- СЕТТЕРИ ---
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setRole(String role) { this.role = role; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setStudentGroup(String studentGroup) { this.studentGroup = studentGroup; } // Новий сеттер
}
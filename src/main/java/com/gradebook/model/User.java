package com.gradebook.model;

public class User {
    private int id;
    private String username;
    private String role;
    private String subject;
    private String studentGroup;

    public User(int id, String username, String role, String subject, String studentGroup) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.subject = subject;
        this.studentGroup = studentGroup;
    }

    public User(int id, String username, String role, String subject) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.subject = subject;
        this.studentGroup = null;
    }

    public User(int id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.subject = null;
        this.studentGroup = null;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getSubject() { return subject; }
    public String getStudentGroup() { return studentGroup; }

    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setRole(String role) { this.role = role; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setStudentGroup(String studentGroup) { this.studentGroup = studentGroup; }
}
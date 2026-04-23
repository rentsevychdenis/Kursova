package com.gradebook.model;

public class Grade {
    private int id;
    private String studentUsername;
    private String studentGroup; // НОВЕ ПОЛЕ: Група студента
    private String subject;
    private double gradeValue;
    private String controlType;
    private String teacherUsername;
    private String date;

    // Оновлений конструктор (додано studentGroup)
    public Grade(int id, String studentUsername, String studentGroup, String subject, double gradeValue, String controlType, String teacherUsername, String date) {
        this.id = id;
        this.studentUsername = studentUsername;
        this.studentGroup = studentGroup;
        this.subject = subject;
        this.gradeValue = gradeValue;
        this.controlType = controlType;
        this.teacherUsername = teacherUsername;
        this.date = date;
    }

    // --- ГЕТТЕРИ ---
    public int getId() { return id; }
    public String getStudentUsername() { return studentUsername; }
    public String getStudentGroup() { return studentGroup; } // Новий геттер для групи
    public String getSubject() { return subject; }
    public double getGradeValue() { return gradeValue; }
    public String getControlType() { return controlType; }
    public String getTeacherUsername() { return teacherUsername; }
    public String getDate() { return date; }
}
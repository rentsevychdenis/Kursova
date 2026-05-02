package com.gradebook.model;

public class Grade {
    private int id;
    private String studentUsername;
    private String studentGroup;
    private String subject;
    private double gradeValue;
    private String controlType;
    private String teacherUsername;
    private String date;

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

    public int getId() { return id; }
    public String getStudentUsername() { return studentUsername; }
    public String getStudentGroup() { return studentGroup; }
    public String getSubject() { return subject; }
    public double getGradeValue() { return gradeValue; }
    public String getControlType() { return controlType; }
    public String getTeacherUsername() { return teacherUsername; }
    public String getDate() { return date; }
}
package com.codeandcoffee.attendance_simple.model;

public class Student {

    private int studentId;
    private String name;
    private String email;
    private String department;
    private String batch;

    // Empty constructor
    public Student() {
    }

    // Constructor
    public Student(int studentId, String name, String email, String department, String batch) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.department = department;
        this.batch = batch;
    }

    // Getters and Setters

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
    }
}
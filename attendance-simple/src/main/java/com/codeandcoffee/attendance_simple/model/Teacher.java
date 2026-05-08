package com.codeandcoffee.attendance_simple.model;

public class Teacher {

    private int teacherId;
    private String name;
    private String department;
    private String subject;
    private String designation;

    public Teacher() {}

    public Teacher(int teacherId, String name, String department,
                   String subject, String designation) {
        this.teacherId = teacherId;
        this.name = name;
        this.department = department;
        this.subject = subject;
        this.designation = designation;
    }

    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
}
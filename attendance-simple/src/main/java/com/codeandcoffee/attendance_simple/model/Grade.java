package com.codeandcoffee.attendance_simple.model;

public class Grade {

    private int studentId;
    private String studentName;
    private String department;
    private String courseCode;
    private String subject;
    private double credits;
    private int marks;
    private String letterGrade;
    private double gpa;
    private String semester;

    public Grade() {}

    public Grade(int studentId, String studentName, String department,
                 String courseCode, String subject, double credits,
                 int marks, String semester) {
        this.studentId   = studentId;
        this.studentName = studentName;
        this.department  = department;
        this.courseCode  = courseCode;
        this.subject     = subject;
        this.credits     = credits;
        this.marks       = marks;
        this.semester    = semester;
        this.letterGrade = calculateLetterGrade(marks);
        this.gpa         = calculateGpa(marks);
    }

    public static String calculateLetterGrade(int marks) {
        if (marks >= 80) return "A+";
        else if (marks >= 75) return "A";
        else if (marks >= 70) return "A-";
        else if (marks >= 65) return "B+";
        else if (marks >= 60) return "B";
        else if (marks >= 55) return "B-";
        else if (marks >= 50) return "C+";
        else if (marks >= 45) return "C";
        else if (marks >= 40) return "D";
        else return "F";
    }

    public static double calculateGpa(int marks) {
        if (marks >= 80) return 4.00;
        else if (marks >= 75) return 3.75;
        else if (marks >= 70) return 3.50;
        else if (marks >= 65) return 3.25;
        else if (marks >= 60) return 3.00;
        else if (marks >= 55) return 2.75;
        else if (marks >= 50) return 2.50;
        else if (marks >= 45) return 2.25;
        else if (marks >= 40) return 2.00;
        else return 0.00;
    }

    // Getters & Setters
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public double getCredits() { return credits; }
    public void setCredits(double credits) { this.credits = credits; }

    public int getMarks() { return marks; }
    public void setMarks(int marks) {
        this.marks       = marks;
        this.letterGrade = calculateLetterGrade(marks);
        this.gpa         = calculateGpa(marks);
    }

    public String getLetterGrade() { return letterGrade; }
    public void setLetterGrade(String letterGrade) { this.letterGrade = letterGrade; }

    public double getGpa() { return gpa; }
    public void setGpa(double gpa) { this.gpa = gpa; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
}
package com.codeandcoffee.attendance_simple.model;

public class Grade {

    private int studentId;
    private String studentName;
    private String subject;
    private int marks;          // out of 100
    private String letterGrade; // A+, A, A-, B+, B, B-, C+, C, D, F
    private double gpa;         // 4.00, 3.75, 3.50 etc.

    public Grade() {}

    public Grade(int studentId, String studentName,
                 String subject, int marks) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.subject = subject;
        this.marks = marks;
        this.letterGrade = calculateLetterGrade(marks);
        this.gpa = calculateGpa(marks);
    }

    // Auto-calculate letter grade from marks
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

    // Auto-calculate GPA from marks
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

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getMarks() { return marks; }
    public void setMarks(int marks) {
        this.marks = marks;
        this.letterGrade = calculateLetterGrade(marks);
        this.gpa = calculateGpa(marks);
    }

    public String getLetterGrade() { return letterGrade; }
    public void setLetterGrade(String letterGrade) { this.letterGrade = letterGrade; }

    public double getGpa() { return gpa; }
    public void setGpa(double gpa) { this.gpa = gpa; }
}
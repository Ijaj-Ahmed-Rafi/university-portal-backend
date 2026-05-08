package com.codeandcoffee.attendance_simple.model;

public class LeaveRequest {

    private int leaveId;
    private int studentId;
    private String studentName;
    private String department;
    private String fromDate;
    private String toDate;
    private String reason;
    private String status;   // PENDING, APPROVED, REJECTED

    public LeaveRequest() {}

    public LeaveRequest(int leaveId, int studentId, String studentName,
                        String department, String fromDate, String toDate,
                        String reason, String status) {
        this.leaveId = leaveId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
        this.status = status;
    }

    public int getLeaveId() { return leaveId; }
    public void setLeaveId(int leaveId) { this.leaveId = leaveId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getFromDate() { return fromDate; }
    public void setFromDate(String fromDate) { this.fromDate = fromDate; }

    public String getToDate() { return toDate; }
    public void setToDate(String toDate) { this.toDate = toDate; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
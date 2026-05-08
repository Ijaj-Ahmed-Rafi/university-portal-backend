package com.codeandcoffee.attendance_simple.Controller;

import com.codeandcoffee.attendance_simple.model.Attendance;
import com.codeandcoffee.attendance_simple.model.Student;
import com.codeandcoffee.attendance_simple.service.AttendanceService;
import com.codeandcoffee.attendance_simple.service.LeaveService;
import com.codeandcoffee.attendance_simple.service.StudentService;
import com.codeandcoffee.attendance_simple.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@Controller
public class AttendanceController {

    @Autowired private StudentService studentService;
    @Autowired private TeacherService teacherService;
    @Autowired private AttendanceService attendanceService;
    @Autowired private LeaveService leaveService;

    @GetMapping("/attendance")
    public String attendance(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Integer teacherId,
            Model model) {

        // Default to today
        if (date == null || date.isEmpty()) {
            date = LocalDate.now().toString();
        }

        List<Student> students = studentService.getAllStudents();
        List<Attendance> existing = attendanceService.getAttendanceByDate(date);

        // Build map of existing attendance for this date
        Map<Integer, Attendance> existingMap = new HashMap<>();
        for (Attendance a : existing) {
            existingMap.put(a.getStudentId(), a);
        }

        // Build enriched list
        List<Map<String, Object>> rows = new ArrayList<>();
        int counter = 1;
        for (Student s : students) {
            Map<String, Object> row = new HashMap<>();
            row.put("studentId", s.getStudentId());
            row.put("name", s.getName());
            row.put("department", s.getDepartment());
            row.put("initials", getInitials(s.getName()));

            Attendance existing1 = existingMap.get(s.getStudentId());
            row.put("status",  existing1 != null ? existing1.getStatus() : "P");
            row.put("remark",  existing1 != null ? existing1.getRemark() : "");
            row.put("counter", counter++);
            rows.add(row);
        }

        model.addAttribute("rows", rows);
        model.addAttribute("teachers", teacherService.getAllTeachers());
        model.addAttribute("selectedDate", date);
        model.addAttribute("selectedTeacherId", teacherId);
        model.addAttribute("pendingLeaveCount", leaveService.getPendingCount());

        return "attendance";
    }

    @PostMapping("/attendance/save")
    public String saveAttendance(
            @RequestParam String date,
            @RequestParam Map<String, String> allParams) {

        List<Student> students = studentService.getAllStudents();
        List<Attendance> records = new ArrayList<>();

        for (Student s : students) {
            String statusKey = "status_" + s.getStudentId();
            String remarkKey = "remark_" + s.getStudentId();
            String status = allParams.getOrDefault(statusKey, "P");
            String remark = allParams.getOrDefault(remarkKey, "");
            records.add(new Attendance(s.getStudentId(), date, status, remark));
        }

        attendanceService.saveAttendanceForDate(records, date);
        return "redirect:/attendance?date=" + date + "&saved=true";
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2)
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }
}
package com.codeandcoffee.attendance_simple.Controller;

import com.codeandcoffee.attendance_simple.model.Grade;
import com.codeandcoffee.attendance_simple.model.Student;
import com.codeandcoffee.attendance_simple.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private LeaveService leaveService;

    @Autowired
    private GradeService gradeService;

    @GetMapping("/")
    public String dashboard(Model model) {

        String today = LocalDate.now().toString(); // e.g. 2026-05-08

        // --- Stats Cards ---
        model.addAttribute("totalStudents", studentService.getTotalStudents());
        model.addAttribute("totalTeachers", teacherService.getTotalTeachers());
        model.addAttribute("presentToday", attendanceService.countPresentToday(today));
        model.addAttribute("absentToday", attendanceService.countAbsentToday(today));
        model.addAttribute("lateToday", attendanceService.countLateToday(today));

        // --- Attendance Rate (overall average) ---
        List<Student> allStudents = studentService.getAllStudents();
        double avgAttendance = allStudents.stream()
                .mapToDouble(s -> attendanceService.getAttendancePercentage(s.getStudentId()))
                .average()
                .orElse(0.0);
        model.addAttribute("attendanceRate", (int) Math.round(avgAttendance));

        // --- Class Average Score ---
        model.addAttribute("classAverage", gradeService.getClassAverage());

        // --- Top Performer ---
        Grade topGrade = gradeService.getTopPerformer();
        model.addAttribute("topGrade", topGrade);
        // --- At-Risk Students (below 75% attendance) ---
        List<java.util.Map<String, Object>> atRiskList = new ArrayList<>();
        for (Student s : allStudents) {
            if (s == null) continue;  // skip null students
            double pct = attendanceService.getAttendancePercentage(s.getStudentId());
            if (pct < 75) {
                java.util.Map<String, Object> entry = new java.util.HashMap<>();
                entry.put("name", s.getName() != null ? s.getName() : "Unknown");
                entry.put("percentage", pct);
                atRiskList.add(entry);
            }
        }
        model.addAttribute("atRiskStudents", atRiskList);

        // --- Pending Leave Count (for badge) ---
        model.addAttribute("pendingLeaveCount", leaveService.getPendingCount());

        // --- Today's date for display ---
        model.addAttribute("today", today);

        return "dashboard";
    }
}
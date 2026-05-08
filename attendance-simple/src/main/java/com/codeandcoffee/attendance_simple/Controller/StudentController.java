package com.codeandcoffee.attendance_simple.Controller;

import com.codeandcoffee.attendance_simple.model.Student;
import com.codeandcoffee.attendance_simple.service.AttendanceService;
import com.codeandcoffee.attendance_simple.service.LeaveService;
import com.codeandcoffee.attendance_simple.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private LeaveService leaveService;

    @GetMapping("/students")
    public String students(@RequestParam(required = false) String search,
                           @RequestParam(required = false) String filter,
                           Model model) {

        List<Student> all = studentService.getAllStudents();

        // Build enriched student list with attendance %
        List<Map<String, Object>> enriched = new ArrayList<>();
        for (Student s : all) {
            double pct = attendanceService.getAttendancePercentage(s.getStudentId());

            // Search filter
            if (search != null && !search.isEmpty()) {
                String q = search.toLowerCase();
                if (!s.getName().toLowerCase().contains(q) &&
                        !s.getEmail().toLowerCase().contains(q) &&
                        !s.getDepartment().toLowerCase().contains(q)) {
                    continue;
                }
            }

            // Status filter
            String status = getStatus(pct);
            if (filter != null && !filter.isEmpty() && !filter.equals("all")) {
                if (!status.toLowerCase().equals(filter.toLowerCase())) continue;
            }

            Map<String, Object> entry = new HashMap<>();
            entry.put("studentId", s.getStudentId());
            entry.put("name", s.getName());
            entry.put("email", s.getEmail());
            entry.put("department", s.getDepartment());
            entry.put("batch", s.getBatch());
            entry.put("attendance", pct);
            entry.put("status", status);
            entry.put("initials", getInitials(s.getName()));
            enriched.add(entry);
        }

        // Count by status
        List<Map<String, Object>> allEnriched = new ArrayList<>();
        int critical = 0, warning = 0, good = 0;
        for (Student s : studentService.getAllStudents()) {
            double pct = attendanceService.getAttendancePercentage(s.getStudentId());
            String st = getStatus(pct);
            if (st.equals("Critical")) critical++;
            else if (st.equals("Warning")) warning++;
            else good++;
        }

        model.addAttribute("students", enriched);
        model.addAttribute("totalStudents", studentService.getTotalStudents());
        model.addAttribute("criticalCount", critical);
        model.addAttribute("warningCount", warning);
        model.addAttribute("goodCount", good);
        model.addAttribute("pendingLeaveCount", leaveService.getPendingCount());
        model.addAttribute("search", search);
        model.addAttribute("filter", filter);

        return "students";
    }

    @PostMapping("/students/add")
    public String addStudent(@RequestParam String name,
                             @RequestParam String email,
                             @RequestParam String department,
                             @RequestParam String batch) {
        Student s = new Student();
        s.setName(name);
        s.setEmail(email);
        s.setDepartment(department);
        s.setBatch(batch);
        studentService.addStudent(s);
        return "redirect:/students";
    }

    @PostMapping("/students/remove/{id}")
    public String removeStudent(@PathVariable int id) {
        studentService.removeStudent(id);
        return "redirect:/students";
    }

    private String getStatus(double pct) {
        if (pct < 60) return "Critical";
        else if (pct < 75) return "Warning";
        else return "Good";
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2)
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }
}
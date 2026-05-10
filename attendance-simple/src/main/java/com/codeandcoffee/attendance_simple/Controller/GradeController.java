package com.codeandcoffee.attendance_simple.Controller;

import com.codeandcoffee.attendance_simple.model.Grade;
import com.codeandcoffee.attendance_simple.model.Student;
import com.codeandcoffee.attendance_simple.service.GradeService;
import com.codeandcoffee.attendance_simple.service.LeaveService;
import com.codeandcoffee.attendance_simple.service.StudentService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

@Controller
public class GradeController {

    @Autowired private GradeService gradeService;
    @Autowired private StudentService studentService;
    @Autowired private LeaveService leaveService;

    @GetMapping("/grades")
    public String grades(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String filter,
            Model model) {

        List<Map<String, Object>> summaries = gradeService.getStudentSummaries();

        // Apply search
        if (search != null && !search.isEmpty()) {
            String q = search.toLowerCase();
            summaries = summaries.stream()
                    .filter(s -> s.get("name").toString().toLowerCase().contains(q) ||
                            s.get("department").toString().toLowerCase().contains(q))
                    .collect(java.util.stream.Collectors.toList());
        }

        // Apply grade filter
        if (filter != null && !filter.isEmpty() && !filter.equals("all")) {
            summaries = summaries.stream()
                    .filter(s -> s.get("letterGrade").toString().equals(filter))
                    .collect(java.util.stream.Collectors.toList());
        }

        // Stats
        Grade topPerformer  = gradeService.getTopPerformer();
        double classAverage = gradeService.getClassAverage();
        long passCount = gradeService.getAllGrades().stream().filter(g -> g.getMarks() >= 40).count();
        long failCount = gradeService.getAllGrades().stream().filter(g -> g.getMarks() < 40).count();
        double avgGpa  = gradeService.getAllGrades().stream()
                .mapToDouble(Grade::getGpa).average().orElse(0.0);

        model.addAttribute("summaries",     summaries);
        model.addAttribute("totalStudents", gradeService.getStudentSummaries().size());
        model.addAttribute("avgGpa",        Math.round(avgGpa * 100.0) / 100.0);
        model.addAttribute("avgMarks",      classAverage);
        model.addAttribute("topPerformer",  topPerformer);
        model.addAttribute("passCount",     passCount);
        model.addAttribute("failCount",     failCount);
        model.addAttribute("pendingLeaveCount", leaveService.getPendingCount());
        model.addAttribute("search",        search);
        model.addAttribute("filter",        filter);

        return "grades";
    }

    // AJAX endpoint — returns student result as JSON
    @GetMapping("/grades/student/{id}")
    @ResponseBody
    public Map<String, Object> getStudentResult(@PathVariable int id) {
        Map<String, Object> result = new LinkedHashMap<>();
        Student s = studentService.getStudentById(id);
        if (s == null) return result;

        Map<String, List<Grade>> bySemester = gradeService.getGradesBySemester(id);

        // Build semester data
        List<Map<String, Object>> semesterList = new ArrayList<>();
        double totalEarnedGP = 0;
        double totalCredits  = 0;

        for (Map.Entry<String, List<Grade>> entry : bySemester.entrySet()) {
            List<Grade> courses = entry.getValue();
            double semGP      = 0;
            double semCredits = 0;

            List<Map<String, Object>> courseList = new ArrayList<>();
            for (Grade g : courses) {
                Map<String, Object> course = new LinkedHashMap<>();
                course.put("courseCode",  g.getCourseCode());
                course.put("subject",     g.getSubject());
                course.put("enrollType",  "Regular");
                course.put("credits",     g.getCredits());
                course.put("gradePoint",  g.getGpa());
                course.put("letterGrade", g.getLetterGrade());
                courseList.add(course);

                semGP      += g.getGpa() * g.getCredits();
                semCredits += g.getCredits();
            }

            double tgpa = semCredits > 0 ? Math.round((semGP / semCredits) * 100.0) / 100.0 : 0;
            totalEarnedGP += semGP;
            totalCredits  += semCredits;

            Map<String, Object> semMap = new LinkedHashMap<>();
            semMap.put("semester",       entry.getKey());
            semMap.put("courses",        courseList);
            semMap.put("tgpa",           tgpa);
            semMap.put("enrollCredits",  semCredits);
            semMap.put("earnedCredits",  semCredits);
            semesterList.add(semMap);
        }

        double cgpa = totalCredits > 0 ?
                Math.round((totalEarnedGP / totalCredits) * 100.0) / 100.0 : 0;

        result.put("studentId",   s.getStudentId());
        result.put("name",        s.getName());
        result.put("department",  s.getDepartment());
        result.put("batch",       s.getBatch());
        result.put("semesters",   semesterList);
        result.put("cgpa",        cgpa);
        result.put("totalCredits",totalCredits);

        return result;
    }

    @PostMapping("/grades/add")
    public String addGrade(@RequestParam int studentId,
                           @RequestParam String courseCode,
                           @RequestParam String subject,
                           @RequestParam double credits,
                           @RequestParam int marks,
                           @RequestParam String semester) {
        Student s = studentService.getStudentById(studentId);
        if (s != null) {
            Grade g = new Grade(studentId, s.getName(), s.getDepartment(),
                    courseCode, subject, credits, marks, semester);
            gradeService.saveGrade(g);
        }
        return "redirect:/grades";
    }

    @GetMapping("/grades/export")
    public void exportCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=grades_report.csv");
        PrintWriter writer = response.getWriter();
        writer.println("Student ID,Name,Department,Course Code,Subject,Credits,Marks,Letter Grade,GPA,Semester");
        for (Grade g : gradeService.getAllGrades()) {
            writer.println(g.getStudentId()+","+g.getStudentName()+","+g.getDepartment()+","+
                    g.getCourseCode()+","+g.getSubject()+","+g.getCredits()+","+
                    g.getMarks()+","+g.getLetterGrade()+","+g.getGpa()+","+g.getSemester());
        }
        writer.flush();
    }
}
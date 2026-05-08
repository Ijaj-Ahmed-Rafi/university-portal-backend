package com.codeandcoffee.attendance_simple.Controller;

import com.codeandcoffee.attendance_simple.model.Teacher;
import com.codeandcoffee.attendance_simple.service.LeaveService;
import com.codeandcoffee.attendance_simple.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private LeaveService leaveService;

    @GetMapping("/teachers")
    public String teachers(Model model) {
        model.addAttribute("teachers", teacherService.getAllTeachers());
        model.addAttribute("totalTeachers", teacherService.getTotalTeachers());
        model.addAttribute("pendingLeaveCount", leaveService.getPendingCount());
        return "teachers";
    }

    @PostMapping("/teachers/add")
    public String addTeacher(@RequestParam String name,
                             @RequestParam String department,
                             @RequestParam String subject,
                             @RequestParam String designation) {
        Teacher t = new Teacher();
        t.setName(name);
        t.setDepartment(department);
        t.setSubject(subject);
        t.setDesignation(designation);
        teacherService.addTeacher(t);
        return "redirect:/teachers";
    }

    @PostMapping("/teachers/remove/{id}")
    public String removeTeacher(@PathVariable int id) {
        teacherService.removeTeacher(id);
        return "redirect:/teachers";
    }

    @PostMapping("/teachers/edit")
    public String editTeacher(@RequestParam int teacherId,
                              @RequestParam String name,
                              @RequestParam String department,
                              @RequestParam String subject,
                              @RequestParam String designation) {
        Teacher t = new Teacher();
        t.setTeacherId(teacherId);
        t.setName(name);
        t.setDepartment(department);
        t.setSubject(subject);
        t.setDesignation(designation);
        teacherService.updateTeacher(t);
        return "redirect:/teachers";
    }
}
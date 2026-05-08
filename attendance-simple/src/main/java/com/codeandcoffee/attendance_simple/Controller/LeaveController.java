package com.codeandcoffee.attendance_simple.Controller;

import com.codeandcoffee.attendance_simple.model.LeaveRequest;
import com.codeandcoffee.attendance_simple.service.LeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    @GetMapping("/leave")
    public String leave(
            @RequestParam(required = false, defaultValue = "pending") String tab,
            Model model) {

        List<LeaveRequest> pending = leaveService.getPendingRequests();
        List<LeaveRequest> all     = leaveService.getAllLeaveRequests();

        model.addAttribute("pendingRequests", pending);
        model.addAttribute("allRequests",     all);
        model.addAttribute("pendingLeaveCount", pending.size());
        model.addAttribute("tab", tab);

        return "leave";
    }

    @PostMapping("/leave/approve/{id}")
    public String approve(@PathVariable int id) {
        leaveService.updateStatus(id, "APPROVED");
        return "redirect:/leave";
    }

    @PostMapping("/leave/reject/{id}")
    public String reject(@PathVariable int id) {
        leaveService.updateStatus(id, "REJECTED");
        return "redirect:/leave";
    }
}
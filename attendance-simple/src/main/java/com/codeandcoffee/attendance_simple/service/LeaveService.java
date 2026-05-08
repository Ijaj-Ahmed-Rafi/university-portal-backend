package com.codeandcoffee.attendance_simple.service;

import com.codeandcoffee.attendance_simple.model.LeaveRequest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveService {

    private String getWritePath(String filename) {
        try {
            ClassPathResource resource = new ClassPathResource("data/" + filename);
            return resource.getFile().getAbsolutePath();
        } catch (IOException e) {
            return "src/main/resources/data/" + filename;
        }
    }

    public List<LeaveRequest> getAllLeaveRequests() {
        List<LeaveRequest> list = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource("data/leave.txt");
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                list.add(new LeaveRequest(
                        Integer.parseInt(parts[0].trim()),
                        Integer.parseInt(parts[1].trim()),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim(),
                        parts[5].trim(),
                        parts[6].trim(),
                        parts[7].trim()
                ));
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading leave.txt: " + e.getMessage());
        }
        return list;
    }

    public List<LeaveRequest> getPendingRequests() {
        return getAllLeaveRequests().stream()
                .filter(l -> l.getStatus().equals("PENDING"))
                .collect(Collectors.toList());
    }

    public int getPendingCount() {
        return getPendingRequests().size();
    }

    public void updateStatus(int leaveId, String status) {
        List<LeaveRequest> list = getAllLeaveRequests();
        for (LeaveRequest l : list) {
            if (l.getLeaveId() == leaveId) {
                l.setStatus(status);
                break;
            }
        }
        saveAllLeaveRequests(list);
    }

    private void saveAllLeaveRequests(List<LeaveRequest> list) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(getWritePath("leave.txt"), false))) {
            for (LeaveRequest l : list) {
                writer.write(l.getLeaveId() + "|" +
                        l.getStudentId() + "|" +
                        l.getStudentName() + "|" +
                        l.getDepartment() + "|" +
                        l.getFromDate() + "|" +
                        l.getToDate() + "|" +
                        l.getReason() + "|" +
                        l.getStatus());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving leave.txt: " + e.getMessage());
        }
    }
}
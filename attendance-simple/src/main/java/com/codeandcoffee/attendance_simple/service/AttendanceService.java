package com.codeandcoffee.attendance_simple.service;

import com.codeandcoffee.attendance_simple.model.Attendance;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private String getWritePath(String filename) {
        try {
            ClassPathResource resource = new ClassPathResource("data/" + filename);
            return resource.getFile().getAbsolutePath();
        } catch (IOException e) {
            return "src/main/resources/data/" + filename;
        }
    }

    public List<Attendance> getAllAttendance() {
        List<Attendance> list = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource("data/attendance.txt");
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                list.add(new Attendance(
                        Integer.parseInt(parts[0].trim()),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts.length > 3 ? parts[3].trim() : ""
                ));
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading attendance.txt: " + e.getMessage());
        }
        return list;
    }

    public List<Attendance> getAttendanceByStudentId(int studentId) {
        return getAllAttendance().stream()
                .filter(a -> a.getStudentId() == studentId)
                .collect(Collectors.toList());
    }

    public List<Attendance> getAttendanceByDate(String date) {
        return getAllAttendance().stream()
                .filter(a -> a.getDate().equals(date))
                .collect(Collectors.toList());
    }

    public void saveAttendanceForDate(List<Attendance> newRecords, String date) {
        List<Attendance> all = getAllAttendance();
        all.removeIf(a -> a.getDate().equals(date));
        all.addAll(newRecords);
        saveAllAttendance(all);
    }

    public double getAttendancePercentage(int studentId) {
        List<Attendance> records = getAttendanceByStudentId(studentId);
        if (records.isEmpty()) return 0.0;
        long present = records.stream()
                .filter(a -> a.getStatus().equals("P") || a.getStatus().equals("L"))
                .count();
        return Math.round((present * 100.0 / records.size()) * 10.0) / 10.0;
    }

    public long countPresentToday(String today) {
        return getAttendanceByDate(today).stream()
                .filter(a -> a.getStatus().equals("P"))
                .count();
    }

    public long countAbsentToday(String today) {
        return getAttendanceByDate(today).stream()
                .filter(a -> a.getStatus().equals("A"))
                .count();
    }

    public long countLateToday(String today) {
        return getAttendanceByDate(today).stream()
                .filter(a -> a.getStatus().equals("L"))
                .count();
    }

    private void saveAllAttendance(List<Attendance> list) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(getWritePath("attendance.txt"), false))) {
            for (Attendance a : list) {
                writer.write(a.getStudentId() + "|" +
                        a.getDate() + "|" +
                        a.getStatus() + "|" +
                        (a.getRemark() != null ? a.getRemark() : ""));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving attendance.txt: " + e.getMessage());
        }
    }
}
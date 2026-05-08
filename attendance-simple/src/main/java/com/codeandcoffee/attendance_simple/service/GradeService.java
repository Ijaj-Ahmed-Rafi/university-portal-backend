package com.codeandcoffee.attendance_simple.service;

import com.codeandcoffee.attendance_simple.model.Grade;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class GradeService {

    private String getWritePath(String filename) {
        try {
            ClassPathResource resource = new ClassPathResource("data/" + filename);
            return resource.getFile().getAbsolutePath();
        } catch (IOException e) {
            return "src/main/resources/data/" + filename;
        }
    }

    public List<Grade> getAllGrades() {
        List<Grade> list = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource("data/grades.txt");
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                list.add(new Grade(
                        Integer.parseInt(parts[0].trim()),
                        parts[1].trim(),
                        parts[2].trim(),
                        Integer.parseInt(parts[3].trim())
                ));
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading grades.txt: " + e.getMessage());
        }
        return list;
    }

    public List<Grade> getGradesByStudentId(int studentId) {
        return getAllGrades().stream()
                .filter(g -> g.getStudentId() == studentId)
                .toList();
    }

    public double getClassAverage() {
        List<Grade> grades = getAllGrades();
        if (grades.isEmpty()) return 0.0;
        double avg = grades.stream()
                .mapToInt(Grade::getMarks)
                .average()
                .orElse(0.0);
        return Math.round(avg * 10.0) / 10.0;
    }

    public Grade getTopPerformer() {
        return getAllGrades().stream()
                .max(Comparator.comparingInt(Grade::getMarks))
                .orElse(null);
    }

    public void saveGrade(Grade grade) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(getWritePath("grades.txt"), true))) {
            writer.newLine();
            writer.write(grade.getStudentId() + "|" +
                    grade.getStudentName() + "|" +
                    grade.getSubject() + "|" +
                    grade.getMarks());
        } catch (IOException e) {
            System.out.println("Error writing grades.txt: " + e.getMessage());
        }
    }
}
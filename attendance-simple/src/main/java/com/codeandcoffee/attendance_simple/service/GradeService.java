package com.codeandcoffee.attendance_simple.service;

import com.codeandcoffee.attendance_simple.model.Grade;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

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
                String[] p = line.split("\\|");
                if (p.length < 10) continue;
                try {
                    Grade g = new Grade(
                            Integer.parseInt(p[0].trim()),  // studentId
                            p[1].trim(),                    // studentName
                            p[2].trim(),                    // department
                            p[3].trim(),                    // courseCode
                            p[4].trim(),                    // subject
                            Double.parseDouble(p[5].trim()),// credits
                            Integer.parseInt(p[6].trim()),  // marks
                            p[9].trim()                     // semester
                    );
                    // Override auto-calculated with stored values
                    g.setLetterGrade(p[7].trim());
                    g.setGpa(Double.parseDouble(p[8].trim()));
                    list.add(g);
                } catch (Exception e) {
                    System.out.println("Skipping bad grade line: " + line);
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading grades.txt: " + e.getMessage());
        }
        return list;
    }

    // Get all grades for one student
    public List<Grade> getGradesByStudentId(int studentId) {
        return getAllGrades().stream()
                .filter(g -> g.getStudentId() == studentId)
                .collect(Collectors.toList());
    }

    // Get grades grouped by semester for one student
    public Map<String, List<Grade>> getGradesBySemester(int studentId) {
        List<Grade> grades = getGradesByStudentId(studentId);
        Map<String, List<Grade>> grouped = new LinkedHashMap<>();
        for (Grade g : grades) {
            grouped.computeIfAbsent(g.getSemester(), k -> new ArrayList<>()).add(g);
        }
        return grouped;
    }

    // Get unique students with their summary
    public List<Map<String, Object>> getStudentSummaries() {
        List<Grade> all = getAllGrades();
        Map<Integer, Map<String, Object>> summaryMap = new LinkedHashMap<>();

        for (Grade g : all) {
            summaryMap.computeIfAbsent(g.getStudentId(), id -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("studentId",   g.getStudentId());
                m.put("name",        g.getStudentName());
                m.put("department",  g.getDepartment());
                m.put("initials",    getInitials(g.getStudentName()));
                m.put("totalMarks",  0);
                m.put("count",       0);
                return m;
            });

            Map<String, Object> entry = summaryMap.get(g.getStudentId());
            entry.put("totalMarks", (int) entry.get("totalMarks") + g.getMarks());
            entry.put("count",      (int) entry.get("count") + 1);
        }

        // Calculate averages
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> entry : summaryMap.values()) {
            int total = (int) entry.get("totalMarks");
            int count = (int) entry.get("count");
            double avg = count > 0 ? Math.round((total * 10.0 / count)) / 10.0 : 0;
            double avgGpa = Grade.calculateGpa((int) avg);
            entry.put("avgMarks",    avg);
            entry.put("avgGpa",      avgGpa);
            entry.put("letterGrade", Grade.calculateLetterGrade((int) avg));
            entry.put("courseCount", count);
            result.add(entry);
        }

        // Sort by avgMarks desc
        result.sort((a, b) -> Double.compare(
                (double) b.get("avgMarks"), (double) a.get("avgMarks")));
        return result;
    }

    public double getClassAverage() {
        List<Grade> grades = getAllGrades();
        if (grades.isEmpty()) return 0.0;
        double avg = grades.stream().mapToInt(Grade::getMarks).average().orElse(0.0);
        return Math.round(avg * 10.0) / 10.0;
    }

    public Grade getTopPerformer() {
        // Get student with highest average
        return getStudentSummaries().stream().findFirst().map(s -> {
            Grade g = new Grade();
            g.setStudentId((int) s.get("studentId"));
            g.setStudentName((String) s.get("name"));
            g.setMarks((int) Math.round((double) s.get("avgMarks")));
            g.setLetterGrade((String) s.get("letterGrade"));
            g.setGpa((double) s.get("avgGpa"));
            return g;
        }).orElse(null);
    }

    public void saveGrade(Grade grade) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(getWritePath("grades.txt"), true))) {
            writer.newLine();
            writer.write(grade.getStudentId() + "|" +
                    grade.getStudentName() + "|" +
                    grade.getDepartment() + "|" +
                    grade.getCourseCode() + "|" +
                    grade.getSubject() + "|" +
                    grade.getCredits() + "|" +
                    grade.getMarks() + "|" +
                    grade.getLetterGrade() + "|" +
                    grade.getGpa() + "|" +
                    grade.getSemester());
        } catch (IOException e) {
            System.out.println("Error writing grades.txt: " + e.getMessage());
        }
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2)
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }
}
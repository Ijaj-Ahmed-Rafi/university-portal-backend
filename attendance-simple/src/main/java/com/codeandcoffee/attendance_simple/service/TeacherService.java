package com.codeandcoffee.attendance_simple.service;

import com.codeandcoffee.attendance_simple.model.Teacher;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class TeacherService {

    private String getWritePath(String filename) {
        try {
            ClassPathResource resource = new ClassPathResource("data/" + filename);
            return resource.getFile().getAbsolutePath();
        } catch (IOException e) {
            return "src/main/resources/data/" + filename;
        }
    }

    public List<Teacher> getAllTeachers() {
        List<Teacher> teachers = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource("data/teacher.txt");
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                teachers.add(new Teacher(
                        Integer.parseInt(parts[0].trim()),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim()
                ));
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading teacher.txt: " + e.getMessage());
        }
        return teachers;
    }

    public Teacher getTeacherById(int id) {
        return getAllTeachers().stream()
                .filter(t -> t.getTeacherId() == id)
                .findFirst()
                .orElse(null);
    }

    public void addTeacher(Teacher teacher) {
        List<Teacher> teachers = getAllTeachers();
        int nextId = teachers.stream()
                .mapToInt(Teacher::getTeacherId)
                .max().orElse(0) + 1;
        teacher.setTeacherId(nextId);

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(getWritePath("teacher.txt"), true))) {
            writer.newLine();
            writer.write(teacher.getTeacherId() + "|" +
                    teacher.getName() + "|" +
                    teacher.getDepartment() + "|" +
                    teacher.getSubject() + "|" +
                    teacher.getDesignation());
        } catch (IOException e) {
            System.out.println("Error writing teacher.txt: " + e.getMessage());
        }
    }

    public void updateTeacher(Teacher updated) {
        List<Teacher> teachers = getAllTeachers();
        for (int i = 0; i < teachers.size(); i++) {
            if (teachers.get(i).getTeacherId() == updated.getTeacherId()) {
                teachers.set(i, updated);
                break;
            }
        }
        saveAllTeachers(teachers);
    }

    public void removeTeacher(int id) {
        List<Teacher> teachers = getAllTeachers();
        teachers.removeIf(t -> t.getTeacherId() == id);
        saveAllTeachers(teachers);
    }

    private void saveAllTeachers(List<Teacher> teachers) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(getWritePath("teacher.txt"), false))) {
            for (Teacher t : teachers) {
                writer.write(t.getTeacherId() + "|" +
                        t.getName() + "|" +
                        t.getDepartment() + "|" +
                        t.getSubject() + "|" +
                        t.getDesignation());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving teacher.txt: " + e.getMessage());
        }
    }

    public int getTotalTeachers() {
        return getAllTeachers().size();
    }
}
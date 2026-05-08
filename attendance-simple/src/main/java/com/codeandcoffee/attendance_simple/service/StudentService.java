package com.codeandcoffee.attendance_simple.service;

import com.codeandcoffee.attendance_simple.model.Student;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class StudentService {

    private String getWritePath(String filename) {
        try {
            ClassPathResource resource = new ClassPathResource("data/" + filename);
            return resource.getFile().getAbsolutePath();
        } catch (IOException e) {
            return "src/main/resources/data/" + filename;
        }
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource("data/student.txt");
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 5) continue;  // skip malformed lines
                try {
                    students.add(new Student(
                            Integer.parseInt(parts[0].trim()),
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim()
                    ));
                } catch (NumberFormatException e) {
                    System.out.println("Skipping bad line: " + line);
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading student.txt: " + e.getMessage());
        }
        return students;
    }

    public Student getStudentById(int id) {
        return getAllStudents().stream()
                .filter(s -> s.getStudentId() == id)
                .findFirst()
                .orElse(null);
    }

    public void addStudent(Student student) {
        List<Student> students = getAllStudents();
        int nextId = students.stream()
                .mapToInt(Student::getStudentId)
                .max().orElse(0) + 1;
        student.setStudentId(nextId);

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(getWritePath("student.txt"), true))) {
            writer.newLine();
            writer.write(student.getStudentId() + "|" +
                    student.getName() + "|" +
                    student.getEmail() + "|" +
                    student.getDepartment() + "|" +
                    student.getBatch());
        } catch (IOException e) {
            System.out.println("Error writing student.txt: " + e.getMessage());
        }
    }

    public void removeStudent(int id) {
        List<Student> students = getAllStudents();
        students.removeIf(s -> s.getStudentId() == id);
        saveAllStudents(students);
    }

    private void saveAllStudents(List<Student> students) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(getWritePath("student.txt"), false))) {
            for (Student s : students) {
                writer.write(s.getStudentId() + "|" +
                        s.getName() + "|" +
                        s.getEmail() + "|" +
                        s.getDepartment() + "|" +
                        s.getBatch());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving student.txt: " + e.getMessage());
        }
    }

    public int getTotalStudents() {
        return getAllStudents().size();
    }
}
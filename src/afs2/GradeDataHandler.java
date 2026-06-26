/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class GradeDataHandler {
    private static final String GRADES_FILE = "grades.txt";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private List<Grade> grades;
    private static GradeDataHandler instance;
    
    private GradeDataHandler() {
        grades = new ArrayList<>();
    }
    
    public static synchronized GradeDataHandler getInstance() {
        if (instance == null) {
            instance = new GradeDataHandler();
        }
        return instance;
    }
    
    public List<Grade> loadGrades() {
        grades.clear();
        try {
            List<String> lines = Files.readAllLines(Paths.get(GRADES_FILE));
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",", -1);
                if (parts.length >= 8) {
                    Grade grade = new Grade(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        Double.parseDouble(parts[3].trim()),
                        parts[4].trim(),
                        parts[5].trim(),
                        LocalDate.parse(parts[6].trim(), DATE_FORMATTER),
                        LocalDate.parse(parts[7].trim(), DATE_FORMATTER)
                    );
                    grades.add(grade);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading grades from " + GRADES_FILE + ": " + e.getMessage());
        }
        return grades;
    }
    
    public List<Grade> getGradesByStudent(String studentID) {
        loadGrades();
        List<Grade> result = new ArrayList<>();
        for (Grade grade : grades) {
            if (grade.getStudentID().equals(studentID)) {
                result.add(grade);
            }
        }
        return result;
    }
    
    public List<Grade> getGradesByAssessment(String assessmentID) {
        loadGrades();
        List<Grade> result = new ArrayList<>();
        for (Grade grade : grades) {
            if (grade.getAssessmentID().equals(assessmentID)) {
                result.add(grade);
            }
        }
        return result;
    }
    
    public Grade getStudentGradeForAssessment(String studentID, String assessmentID) {
        loadGrades();
        for (Grade grade : grades) {
            if (grade.getStudentID().equals(studentID) && grade.getAssessmentID().equals(assessmentID)) {
                return grade;
            }
        }
        return null;
    }
    
    public List<Grade> getAllGrades() {
        loadGrades();
        return new ArrayList<>(grades);
    }
}
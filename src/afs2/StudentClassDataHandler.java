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

public class StudentClassDataHandler {
    private static final String STUDENT_CLASSES_FILE = "student_classes.txt";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private List<StudentClass> studentClasses;
    private static StudentClassDataHandler instance;
    
    private StudentClassDataHandler() {
        studentClasses = new ArrayList<>();
    }
    
    public static synchronized StudentClassDataHandler getInstance() {
        if (instance == null) {
            instance = new StudentClassDataHandler();
        }
        return instance;
    }
    
    public List<StudentClass> loadStudentClasses() {
        studentClasses.clear();
        try {
            List<String> lines = Files.readAllLines(Paths.get(STUDENT_CLASSES_FILE));
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",", -1);
                if (parts.length >= 4) {
                    StudentClass studentClass = new StudentClass(
                        parts[0].trim(),
                        parts[1].trim(),
                        LocalDate.parse(parts[2].trim(), DATE_FORMATTER),
                        StudentClass.EnrollmentStatus.valueOf(parts[3].trim())
                    );
                    studentClasses.add(studentClass);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading student classes from " + STUDENT_CLASSES_FILE + ": " + e.getMessage());
        }
        return studentClasses;
    }
    
    public List<StudentClass> getStudentClasses(String studentID) {
        loadStudentClasses();
        List<StudentClass> result = new ArrayList<>();
        for (StudentClass sc : studentClasses) {
            if (sc.getStudentID().equals(studentID)) {
                result.add(sc);
            }
        }
        return result;
    }
    
    public List<String> getStudentsInClass(String classID) {
        loadStudentClasses();
        List<String> result = new ArrayList<>();
        for (StudentClass sc : studentClasses) {
            if (sc.getClassID().equals(classID)) {
                result.add(sc.getStudentID());
            }
        }
        return result;
    }
    
    public List<StudentClass> getAllStudentClasses() {
        loadStudentClasses();
        return new ArrayList<>(studentClasses);
        }
    
    public boolean isStudentEnrolled(String studentID, String classID) {
        for (StudentClass sc : studentClasses) {
            if (sc.getStudentID().equals(studentID) && 
                sc.getClassID().equals(classID) && 
                sc.getStatus() == StudentClass.EnrollmentStatus.ENROLLED) {
                return true;
            }
        }
        return false;
    }

    public int getEnrolledStudentCount(String classID) {
        int count = 0;
        for (StudentClass sc : studentClasses) {
            if (sc.getClassID().equals(classID) && 
                sc.getStatus() == StudentClass.EnrollmentStatus.ENROLLED) {
                count++;
            }
        }
        return count;
    }

    public List<String> getEnrolledStudents(String classID) {
        List<String> enrolledStudents = new ArrayList<>();
        for (StudentClass sc : studentClasses) {
            if (sc.getClassID().equals(classID) && 
                sc.getStatus() == StudentClass.EnrollmentStatus.ENROLLED) {
                enrolledStudents.add(sc.getStudentID());
            }
        }
        return enrolledStudents;
    }

    public List<String> getClassesForStudent(String studentID) {
        List<String> classes = new ArrayList<>();
        for (StudentClass sc : studentClasses) {
            if (sc.getStudentID().equals(studentID) && 
                sc.getStatus() == StudentClass.EnrollmentStatus.ENROLLED) {
                classes.add(sc.getClassID());
            }
        }
        return classes;
    }

    public boolean enrollStudent(String studentID, String classID) {
        // Check if already enrolled
        for (StudentClass sc : studentClasses) {
            if (sc.getStudentID().equals(studentID) && sc.getClassID().equals(classID)) {
                // Update status to ENROLLED if not already
                if (sc.getStatus() != StudentClass.EnrollmentStatus.ENROLLED) {
                    sc.setStatus(StudentClass.EnrollmentStatus.ENROLLED);
                    return saveToFile();
                }
                return false; // Already enrolled
            }
        }

        // Create new enrollment
        StudentClass newEnrollment = new StudentClass(
            studentID, classID, LocalDate.now(), StudentClass.EnrollmentStatus.ENROLLED
        );
        studentClasses.add(newEnrollment);
        return saveToFile();
    }

    public boolean withdrawStudent(String studentID, String classID) {
        for (StudentClass sc : studentClasses) {
            if (sc.getStudentID().equals(studentID) && sc.getClassID().equals(classID)) {
                sc.setStatus(StudentClass.EnrollmentStatus.WITHDRAWN);
                return saveToFile();
            }
        }
        return false;
    }

    private boolean saveToFile() {
        try {
            List<String> lines = new ArrayList<>();
            lines.add("studentID,classID,enrollmentDate,status");

            for (StudentClass sc : studentClasses) {
                lines.add(sc.toString());
            }

            Files.write(Paths.get(STUDENT_CLASSES_FILE), lines);
            return true;

        } catch (IOException e) {
            System.err.println("Error saving student classes: " + e.getMessage());
            return false;
        }
    }
}

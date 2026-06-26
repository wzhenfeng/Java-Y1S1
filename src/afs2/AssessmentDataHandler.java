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

public class AssessmentDataHandler {
    private static final String ASSESSMENTS_FILE = "assessments.txt";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private List<Assessment> assessments;
    private static AssessmentDataHandler instance;
    
    AssessmentDataHandler() {
        assessments = new ArrayList<>();
    }
    
    public static synchronized AssessmentDataHandler getInstance() {
        if (instance == null) {
            instance = new AssessmentDataHandler();
        }
        return instance;
    }
    
    public List<Assessment> loadAssessments() {
        assessments.clear();
        try {
            List<String> lines = Files.readAllLines(Paths.get(ASSESSMENTS_FILE));
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                
                String[] parts = lines.get(i).split(",", -1);
                if (parts.length >= 8) {
                    try {
                    String assessmentID = parts[0].trim();
                    String classID = parts[1].trim();
                    String typeStr = parts[2].trim();
                    String title = parts[3].trim();
                    double totalMarks = Double.parseDouble(parts[4].trim());
                    double weightage = Double.parseDouble(parts[5].trim());
                    LocalDate dueDate = LocalDate.parse(parts[6].trim(), DATE_FORMATTER);
                    String statusStr = parts[7].trim();
                    
                    // Convert string to enum (handle case properly)
                    Assessment.AssessmentType assessmentType;
                    try {
                            assessmentType = Assessment.AssessmentType.valueOf(typeStr);
                        } catch (IllegalArgumentException e) {
                            System.err.println("Invalid assessment type: " + typeStr + ", defaulting to ASSIGNMENT");
                            assessmentType = Assessment.AssessmentType.ASSIGNMENT;
                        }

                        Assessment.AssessmentStatus status;
                        try {
                            status = Assessment.AssessmentStatus.valueOf(statusStr);
                        } catch (IllegalArgumentException e) {
                            System.err.println("Invalid status: " + statusStr + ", defaulting to ACTIVE");
                            status = Assessment.AssessmentStatus.ACTIVE;
                        }

                        Assessment assessment = new Assessment(
                            assessmentID,
                            classID,
                            assessmentType,
                            title,
                            totalMarks,
                            weightage,
                            dueDate,
                            status
                        );

                        assessments.add(assessment);
                        System.out.println("Loaded assessment: " + assessmentID + " - " + title + 
                                         " (Type: " + assessmentType + ", Weightage: " + weightage + "%)");

                    } catch (Exception e) {
                        System.err.println("Error parsing line " + (i + 1) + ": " + line);
                        System.err.println("Error: " + e.getMessage());
                    }
                } else {
                    System.err.println("Invalid data on line " + (i + 1) + ": " + line);
                    System.err.println("Expected 8 fields, found " + parts.length);
                }
            }

            System.out.println("Successfully loaded " + assessments.size() + " assessments.");

        } catch (IOException e) {
            System.err.println("Error loading assessments from " + ASSESSMENTS_FILE + ": " + e.getMessage());
        }
        return assessments;
    }
    
    public List<Assessment> getAssessmentsByClass(String classID) {
        loadAssessments();
        List<Assessment> result = new ArrayList<>();
        for (Assessment assessment : assessments) {
            if (assessment.getClassID().equals(classID)) {
                result.add(assessment);
            }
        }
        return result;
    }
    
    public Assessment getAssessmentByID(String assessmentID) {
        loadAssessments();
        for (Assessment assessment : assessments) {
            if (assessment.getAssessmentID().equals(assessmentID)) {
                return assessment;
            }
        }
        return null;
    }
    
    public List<Assessment> getAllAssessments() {
        loadAssessments();
        return new ArrayList<>(assessments);
    }
    
    public List<Assessment> getAssessmentsByModule(String moduleCode, ClassDataHandler classHandler) {
        loadAssessments();
        List<Assessment> result = new ArrayList<>();

        try {
            // Get all classes for this module
            List<ClassEntity> allClasses = classHandler.getAllClasses();
            List<String> moduleClassIDs = new ArrayList<>();

            for (ClassEntity cls : allClasses) {
                if (cls.getModuleCode().equals(moduleCode)) {
                    moduleClassIDs.add(cls.getClassID());
                }
            }

            // Get assessments for each class in this module
            for (String classID : moduleClassIDs) {
                for (Assessment assessment : assessments) {
                    if (assessment.getClassID().equals(classID)) {
                        result.add(assessment);
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error getting assessments by module: " + e.getMessage());
        }

        return result;
    }
}

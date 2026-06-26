/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class GradingSystemDataHandler {
    private static final String GRADING_SYSTEM_FILE = "grading_system.txt";
    private List<GradingSystem> gradingSystems;
    private static GradingSystemDataHandler instance;
    
    private GradingSystemDataHandler() {
        gradingSystems = new ArrayList<>();
    }
    
    public static synchronized GradingSystemDataHandler getInstance() {
        if (instance == null) {
            instance = new GradingSystemDataHandler();
        }
        return instance;
    }
    
    public List<GradingSystem> loadGradingSystem() {
        gradingSystems.clear();
        try {
            List<String> lines = Files.readAllLines(Paths.get(GRADING_SYSTEM_FILE));
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",", -1);
                if (parts.length >= 5) {
                    GradingSystem gs = new GradingSystem(
                        parts[0].trim(),
                        Integer.parseInt(parts[1].trim()),
                        Integer.parseInt(parts[2].trim()),
                        Double.parseDouble(parts[3].trim()),
                        parts[4].trim()
                    );
                    gradingSystems.add(gs);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading grading system from " + GRADING_SYSTEM_FILE + ": " + e.getMessage());
        }
        return gradingSystems;
    }
    
    public String calculateGrade(double marks) {
        loadGradingSystem();
        for (GradingSystem gs : gradingSystems) {
            if (marks >= gs.getMinMarks() && marks <= gs.getMaxMarks()) {
                return gs.getGrade();
            }
        }
        return "F";
    }
    
    public double calculateGradePoints(String grade) {
        loadGradingSystem();
        for (GradingSystem gs : gradingSystems) {
            if (gs.getGrade().equals(grade)) {
                return gs.getGradePoints();
            }
        }
        return 0.0;
    }
    
    public List<GradingSystem> getAllGradingSystems() {
        loadGradingSystem();
        return new ArrayList<>(gradingSystems);
    }
    
    public boolean addGradingEntry(GradingSystem newEntry) {
    gradingSystems.add(newEntry);
    saveToFile();
    return true;
}

public boolean updateGradingEntry(String grade, GradingSystem updatedEntry) {
    for (int i = 0; i < gradingSystems.size(); i++) {
        if (gradingSystems.get(i).getGrade().equals(grade)) {
            gradingSystems.set(i, updatedEntry);
            saveToFile();
            return true;
        }
    }
    return false;
}

public boolean deleteGradingEntry(String grade) {
    for (int i = 0; i < gradingSystems.size(); i++) {
        if (gradingSystems.get(i).getGrade().equals(grade)) {
            gradingSystems.remove(i);
            saveToFile();
            return true;
        }
    }
    return false;
}

private void saveToFile() {
    try (PrintWriter writer = new PrintWriter(new FileWriter(GRADING_SYSTEM_FILE))) {
        writer.println("grade,minMarks,maxMarks,gradePoints,description");
        for (GradingSystem gs : gradingSystems) {
            writer.println(gs.getGrade() + "," + 
                          gs.getMinMarks() + "," + 
                          gs.getMaxMarks() + "," + 
                          gs.getGradePoints() + "," + 
                          gs.getDescription());
        }
    } catch (IOException e) {
        System.err.println("Error saving grading system: " + e.getMessage());
    }
}
}
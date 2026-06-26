/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ClassDataHandler {
    private static final String CLASSES_FILE = "classes.txt";
    private List<ClassEntity> classes;
    private static ClassDataHandler instance;
    
    private ClassDataHandler() {
        classes = new ArrayList<>();
    }
    
    public static synchronized ClassDataHandler getInstance() {
        if (instance == null) {
            instance = new ClassDataHandler();
        }
        return instance;
    }
    
    public List<ClassEntity> loadClasses() {
        classes.clear();
        try {
            List<String> lines = Files.readAllLines(Paths.get(CLASSES_FILE));
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",", -1);
                if (parts.length >= 8) {
                    ClassEntity classEntity = new ClassEntity(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim(),
                        Integer.parseInt(parts[5].trim()),
                        Integer.parseInt(parts[6].trim()),
                        Boolean.parseBoolean(parts[7].trim())
                    );
                    classes.add(classEntity);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading classes from " + CLASSES_FILE + ": " + e.getMessage());
        }
        return classes;
    }
    
    public void saveClassesToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CLASSES_FILE))) {
            writer.println("classID,moduleCode,lecturerID,schedule,room,maxStudents,currentEnrollment,isActive");
            for (ClassEntity classEntity : classes) {
                writer.println(classEntity.toString());
            }
            System.out.println("Classes saved to file successfully!");
        } catch (IOException e) {
            System.err.println("Error saving classes to file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public boolean addClass(ClassEntity newClass) {
        loadClasses();
        // Check if class ID already exists
        for (ClassEntity classEntity : classes) {
            if (classEntity.getClassID().equals(newClass.getClassID())) {
                return false; // Class ID already exists
            }
        }
        
        classes.add(newClass);
        saveClassesToFile();
        return true;
    }
    
    public boolean updateClass(ClassEntity updatedClass) {
        for (int i = 0; i < classes.size(); i++) {
            if (classes.get(i).getClassID().equals(updatedClass.getClassID())) {
                classes.set(i, updatedClass);
                saveClassesToFile();
                return true;
            }
        }
        return false; // Class not found
    }
    
    public boolean deleteClass(String classID) {
        for (int i = 0; i < classes.size(); i++) {
            if (classes.get(i).getClassID().equals(classID)) {
                classes.remove(i);
                saveClassesToFile();
                return true;
            }
        }
        return false; // Class not found
    }
    
    public ClassEntity getClassByID(String classID) {
        loadClasses();
        for (ClassEntity classEntity : classes) {
            if (classEntity.getClassID().equals(classID)) {
                return classEntity;
            }
        }
        return null;
    }
    
    public List<ClassEntity> getClassesByModule(String moduleCode) {
        loadClasses();
        List<ClassEntity> result = new ArrayList<>();
        for (ClassEntity classEntity : classes) {
            if (classEntity.getModuleCode().equals(moduleCode)) {
                result.add(classEntity);
            }
        }
        return result;
    }
    
    public List<ClassEntity> getClassesByLecturer(String lecturerID) {
        loadClasses();
        List<ClassEntity> result = new ArrayList<>();
        for (ClassEntity classEntity : classes) {
            if (classEntity.getLecturerID().equals(lecturerID)) {
                result.add(classEntity);
            }
        }
        return result;
    }
    
    public List<ClassEntity> getAllClasses() {
        loadClasses();
        return new ArrayList<>(classes);
    }
}

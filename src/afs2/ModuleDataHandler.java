/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ModuleDataHandler {
    private static final String MODULES_FILE = "modules.txt";
    private List<Module> modules;
    private static ModuleDataHandler instance;
    
    private ModuleDataHandler() {
        modules = new ArrayList<>();
    }
    
    public static synchronized ModuleDataHandler getInstance() {
        if (instance == null) {
            instance = new ModuleDataHandler();
        }
        return instance;
    }
    
    public List<Module> loadModules() {
        modules.clear();
        try {
            // Check if file exists
            File file = new File(MODULES_FILE);
            if (!file.exists()) {
                System.out.println("Creating new modules file: " + MODULES_FILE);
                try (PrintWriter writer = new PrintWriter(new FileWriter(MODULES_FILE))) {
                    writer.println("moduleCode,moduleName,credits,semester,academicYear,academicLeaderID,assignedLecturerID,isActive");
                }
                return modules;
            }
            
            // Read all lines
            List<String> lines = Files.readAllLines(Paths.get(MODULES_FILE));
            System.out.println("Loading modules from " + MODULES_FILE + ". Found " + lines.size() + " lines.");
            
            // Skip header (i = 1 to start from second line)
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",", -1); // -1 to keep empty strings
                
                if (parts.length >= 8) {
                    try {
                        // Parse the data
                        String moduleCode = parts[0].trim();
                        String moduleName = parts[1].trim();
                        int credits = Integer.parseInt(parts[2].trim());
                        int semester = Integer.parseInt(parts[3].trim());
                        int academicYear = Integer.parseInt(parts[4].trim());
                        String academicLeaderID = parts[5].trim();
                        String assignedLecturerID = parts[6].trim();
                        boolean isActive = Boolean.parseBoolean(parts[7].trim());
                        
                        // Create module
                        Module module = new Module(
                            moduleCode,
                            moduleName,
                            credits,
                            semester,
                            academicYear,
                            academicLeaderID,
                            isActive
                        );
                        
                        // Set lecturer if available
                        if (!assignedLecturerID.isEmpty()) {
                            module.setAssignedLecturerID(assignedLecturerID);
                        }
                        
                        modules.add(module);
                        System.out.println("Loaded module: " + moduleCode + " - " + moduleName + 
                                         " (Leader: " + academicLeaderID + ")");
                        
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing line " + (i + 1) + ": " + lines.get(i));
                        System.err.println("Error: " + e.getMessage());
                    }
                } else {
                    System.err.println("Invalid data on line " + (i + 1) + ": " + lines.get(i));
                    System.err.println("Expected 8 fields, found " + parts.length);
                }
            }
            
            System.out.println("Successfully loaded " + modules.size() + " modules.");
            
        } catch (IOException e) {
            System.err.println("Error loading modules from " + MODULES_FILE + ": " + e.getMessage());
        }
        return modules;
    }
    
    // Public method to reload modules if needed
    public void reloadModules() {
        loadModules();
    }
    
    private synchronized boolean saveModulesToFile() {
        try {
            Path filePath = Paths.get(MODULES_FILE);
            
            List<String> lines = new ArrayList<>();
            // Header
            lines.add("moduleCode,moduleName,credits,semester,academicYear,academicLeaderID,assignedLecturerID,isActive");
            
            // Data
            for (Module module : modules) {
                String line = String.format("%s,%s,%d,%d,%d,%s,%s,%s",
                    module.getModuleCode(),
                    module.getModuleName(),
                    module.getCredits(),
                    module.getSemester(),
                    module.getAcademicYear(),
                    module.getAcademicLeaderID(),
                    module.getAssignedLecturerID() != null ? module.getAssignedLecturerID() : "",
                    module.isActive()
                );
                lines.add(line);
            }
            
            // Write to file (overwrites existing file)
            Files.write(filePath, lines);
            System.out.println("Saved " + modules.size() + " modules to " + MODULES_FILE);
            
            // Debug: Print what was saved
            for (Module m : modules) {
                System.out.println("   - " + m.getModuleCode() + ": " + m.getModuleName() + 
                                 " (Leader: " + m.getAcademicLeaderID() + ")");
            }
            
            return true;
            
        } catch (IOException e) {
            System.err.println("Error saving modules to " + MODULES_FILE + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // PUBLIC METHODS 
    
    public boolean addModule(Module module) {
        // Check if module already exists
        if (getModuleByCode(module.getModuleCode()) != null) {
            System.err.println("Module " + module.getModuleCode() + " already exists!");
            return false;
        }
        
        modules.add(module);
        boolean saved = saveModulesToFile();
        if (saved) {
            System.out.println("✅ Module saved to file successfully");
        } else {
            System.err.println("❌ Failed to save module to file");
        }
        
        return saved;
    }
    
    public boolean updateModule(Module updatedModule) {
        for (int i = 0; i < modules.size(); i++) {
            if (modules.get(i).getModuleCode().equals(updatedModule.getModuleCode())) {
                modules.set(i, updatedModule);
                return saveModulesToFile();
            }
        }
        System.err.println("Module " + updatedModule.getModuleCode() + " not found for update!");
        return false;
    }
    
    public boolean deleteModule(String moduleCode) {
        Iterator<Module> iterator = modules.iterator();
        while (iterator.hasNext()) {
            Module module = iterator.next();
            if (module.getModuleCode().equals(moduleCode)) {
                iterator.remove();
                return saveModulesToFile();
            }
        }
        System.err.println("Module " + moduleCode + " not found for deletion!");
        return false;
    }
    
    public boolean assignLecturerToModule(String moduleCode, String lecturerID) {
        Module module = getModuleByCode(moduleCode);
        if (module != null) {
            module.setAssignedLecturerID(lecturerID);
            return saveModulesToFile();
        }
        System.err.println("Module " + moduleCode + " not found for lecturer assignment!");
        return false;
    }
    
    public boolean removeLecturerFromModule(String moduleCode) {
        Module module = getModuleByCode(moduleCode);
        if (module != null) {
            module.setAssignedLecturerID("");
            return saveModulesToFile();
        }
        System.err.println("Module " + moduleCode + " not found for lecturer removal!");
        return false;
    }
    
    public Module getModuleByCode(String moduleCode) {
        for (Module module : modules) {
            if (module.getModuleCode().equals(moduleCode)) {
                return module;
            }
        }
        return null;
    }
    
    public List<Module> getModulesByLeader(String academicLeaderID) {
        List<Module> result = new ArrayList<>();
        for (Module module : modules) {
            if (module.getAcademicLeaderID().equals(academicLeaderID)) {
                result.add(module);
            }
        }
        return result;
    }
    
    public List<Module> getAssignedModules(String lecturerID) {
        List<Module> result = new ArrayList<>();
        for (Module module : modules) {
            if (lecturerID.equals(module.getAssignedLecturerID())) {
                result.add(module);
            }
        }
        return result;
    }
    
    public List<Module> getAllModules() {
        return new ArrayList<>(modules);
    }
    
    // COUNT METHODS 
    
    public int getTotalModulesCount(String academicLeaderID) {
        List<Module> leaderModules = getModulesByLeader(academicLeaderID);
        return leaderModules.size();
    }
    
    public int getAssignedModulesCount(String academicLeaderID) {
        List<Module> leaderModules = getModulesByLeader(academicLeaderID);
        int count = 0;
        for (Module module : leaderModules) {
            if (module.getAssignedLecturerID() != null && 
                !module.getAssignedLecturerID().trim().isEmpty()) {
                count++;
            }
        }
        return count;
    }
    
    public int getUnassignedModulesCount(String academicLeaderID) {
        return getTotalModulesCount(academicLeaderID) - getAssignedModulesCount(academicLeaderID);
    }
    
    // ADDITIONAL HELPER METHODS 
    
    public List<User> getAvailableLecturersForModule(String moduleCode) {
        List<User> allLecturers = UserDataHandler.getInstance().getAllUsers().stream()
            .filter(u -> "LECTURER".equals(u.getRole()))
            .toList();
        
        // In a real system, you might want to check if lecturer is already assigned to too many modules
        return allLecturers;
    }
    
    public boolean isModuleCodeExists(String moduleCode) {
        return getModuleByCode(moduleCode) != null;
    }
    
    //ADDITIONAL STATISTICS METHODS
    
    public int getTotalModulesCountAll() {
        return modules.size();
    }
    
    public int getAssignedModulesCountAll() {
        int count = 0;
        for (Module module : modules) {
            if (module.getAssignedLecturerID() != null && 
                !module.getAssignedLecturerID().trim().isEmpty()) {
                count++;
            }
        }
        return count;
    }
    
    public int getUnassignedModulesCountAll() {
        return getTotalModulesCountAll() - getAssignedModulesCountAll();
    }
    
    public Map<String, Integer> getModulesBySemester(String academicLeaderID) {
        Map<String, Integer> semesterCount = new HashMap<>();
        List<Module> leaderModules = getModulesByLeader(academicLeaderID);
        
        for (Module module : leaderModules) {
            String semesterKey = "Semester " + module.getSemester() + " - Year " + module.getAcademicYear();
            semesterCount.put(semesterKey, semesterCount.getOrDefault(semesterKey, 0) + 1);
        }
        
        return semesterCount;
    }
    
    public List<Module> getActiveModules(String academicLeaderID) {
        List<Module> result = new ArrayList<>();
        List<Module> leaderModules = getModulesByLeader(academicLeaderID);
        
        for (Module module : leaderModules) {
            if (module.isActive()) {
                result.add(module);
            }
        }
        
        return result;
    }
    
    public List<Module> getInactiveModules(String academicLeaderID) {
        List<Module> result = new ArrayList<>();
        List<Module> leaderModules = getModulesByLeader(academicLeaderID);
        
        for (Module module : leaderModules) {
            if (!module.isActive()) {
                result.add(module);
            }
        }
        
        return result;
    }
}
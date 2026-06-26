/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.DefaultTableCellRenderer;

public class AcademicLeaderController {
    private String currentUserID;
    private UserDataHandler userHandler;
    private ModuleDataHandler moduleHandler;
    private AssessmentDataHandler assessmentHandler;
    private DefaultTableModel modulesTableModel;
    
    public AcademicLeaderController(String userID) {
        this.currentUserID = userID;
        this.userHandler = UserDataHandler.getInstance();
        this.moduleHandler = ModuleDataHandler.getInstance();
        
        moduleHandler.loadModules();
    }
    
    public void setModulesTableModel(DefaultTableModel model) {
        this.modulesTableModel = model;
    }
    
    //  MODULE MANAGEMENT METHODS 
    
    public void refreshModulesTable() {
        if (modulesTableModel == null) return;
        
        modulesTableModel.setRowCount(0);
        
        moduleHandler.loadModules();
        
        List<Module> myModules = moduleHandler.getModulesByLeader(currentUserID);
        
        for (Module module : myModules) {
            // Get lecturer name if assigned
            String lecturerName = "Not Assigned";
            if (module.getAssignedLecturerID() != null && !module.getAssignedLecturerID().isEmpty()) {
                User lecturer = userHandler.getUserByID(module.getAssignedLecturerID());
                if (lecturer != null) {
                    lecturerName = lecturer.getName() + " (" + lecturer.getUserID() + ")";
                }
            }
            
            modulesTableModel.addRow(new Object[]{
                module.getModuleCode(),
                module.getModuleName(),
                module.getCredits(),
                module.getSemester(),
                module.getAcademicYear(),
                module.isActive() ? "Active" : "Inactive",
                lecturerName
            });
        }
    }
    
    public List<Module> getModulesForAssignment() {
        return moduleHandler.getModulesByLeader(currentUserID);
    }
    
    public void createModule(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Create New Module", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JLabel header = new JLabel("Create New Module");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));
        
        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Module Code
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Module Code*:"), gbc);
        JTextField codeField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(codeField, gbc);
        
        // Module Name
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Module Name*:"), gbc);
        JTextField nameField = new JTextField(30);
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(nameField, gbc);
        
        // Credits
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Credits*:"), gbc);
        JTextField creditsField = new JTextField(10);
        creditsField.setText("3");
        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(creditsField, gbc);
        
        // Semester
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Semester*:"), gbc);
        String[] semesters = {"1", "2", "3"};
        JComboBox<String> semesterCombo = new JComboBox<>(semesters);
        gbc.gridx = 1; gbc.gridy = 3;
        formPanel.add(semesterCombo, gbc);
        
        // Academic Year
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Academic Year*:"), gbc);
        JTextField yearField = new JTextField(10);
        yearField.setText(String.valueOf(LocalDate.now().getYear()));
        gbc.gridx = 1; gbc.gridy = 4;
        formPanel.add(yearField, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Status:"), gbc);
        JCheckBox activeCheckbox = new JCheckBox("Active", true);
        gbc.gridx = 1; gbc.gridy = 5;
        formPanel.add(activeCheckbox, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton("Create Module");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            try {
                String moduleCode = codeField.getText().trim();
                String moduleName = nameField.getText().trim();
                int credits = Integer.parseInt(creditsField.getText().trim());
                int semester = Integer.parseInt((String) semesterCombo.getSelectedItem());
                int academicYear = Integer.parseInt(yearField.getText().trim());
                boolean isActive = activeCheckbox.isSelected();
                
                if (moduleCode.isEmpty() || moduleName.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all required fields!");
                    return;
                }
                
                if (credits <= 0 || credits > 10) {
                    JOptionPane.showMessageDialog(dialog, "Credits must be between 1 and 10!");
                    return;
                }
                
                // Check if module already exists
                if (moduleHandler.getModuleByCode(moduleCode) != null) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Module with code " + moduleCode + " already exists!");
                    return;
                }
                
                // Create module
                Module newModule = new Module(
                    moduleCode,
                    moduleName,
                    credits,
                    semester,
                    academicYear,
                    currentUserID, // Assigned to this academic leader
                    isActive
                );
                
                // Save to file
                if (moduleHandler.addModule(newModule)) {
                    JOptionPane.showMessageDialog(dialog,
                        "Module created successfully!\n" +
                        "Module Code: " + moduleCode + "\n" +
                        "Module Name: " + moduleName,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    dialog.dispose();
                    
                    moduleHandler.loadModules();
                    refreshModulesTable();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "Failed to save module!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers!");
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    public void editModule(JFrame parent, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent, "Please select a module to edit!");
            return;
        }
        
        String moduleCode = (String) table.getValueAt(selectedRow, 0);
        Module module = moduleHandler.getModuleByCode(moduleCode);
        
        if (module == null) {
            JOptionPane.showMessageDialog(parent, "Module not found!");
            return;
        }
        
        JDialog dialog = new JDialog(parent, "Edit Module", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JLabel header = new JLabel("Edit Module: " + moduleCode);
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));
        
        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Module Code (read-only)
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Module Code:"), gbc);
        JTextField codeField = new JTextField(module.getModuleCode(), 20);
        codeField.setEditable(false);
        codeField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(codeField, gbc);
        
        // Module Name
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Module Name*:"), gbc);
        JTextField nameField = new JTextField(module.getModuleName(), 30);
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(nameField, gbc);
        
        // Credits
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Credits*:"), gbc);
        JTextField creditsField = new JTextField(String.valueOf(module.getCredits()), 10);
        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(creditsField, gbc);
        
        // Semester
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Semester*:"), gbc);
        String[] semesters = {"1", "2", "3"};
        JComboBox<String> semesterCombo = new JComboBox<>(semesters);
        semesterCombo.setSelectedItem(String.valueOf(module.getSemester()));
        gbc.gridx = 1; gbc.gridy = 3;
        formPanel.add(semesterCombo, gbc);
        
        // Academic Year
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Academic Year*:"), gbc);
        JTextField yearField = new JTextField(String.valueOf(module.getAcademicYear()), 10);
        gbc.gridx = 1; gbc.gridy = 4;
        formPanel.add(yearField, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Status:"), gbc);
        JCheckBox activeCheckbox = new JCheckBox("Active");
        activeCheckbox.setSelected(module.isActive());
        gbc.gridx = 1; gbc.gridy = 5;
        formPanel.add(activeCheckbox, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton("Save Changes");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            try {
                String newModuleName = nameField.getText().trim();
                int newCredits = Integer.parseInt(creditsField.getText().trim());
                int newSemester = Integer.parseInt((String) semesterCombo.getSelectedItem());
                int newAcademicYear = Integer.parseInt(yearField.getText().trim());
                boolean newIsActive = activeCheckbox.isSelected();
                
                if (newModuleName.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all required fields!");
                    return;
                }
                
                if (newCredits <= 0 || newCredits > 10) {
                    JOptionPane.showMessageDialog(dialog, "Credits must be between 1 and 10!");
                    return;
                }
                
                // Update module
                module.setModuleName(newModuleName);
                module.setCredits(newCredits);
                module.setSemester(newSemester);
                module.setAcademicYear(newAcademicYear);
                module.setActive(newIsActive);
                
                // Save to file
                if (moduleHandler.updateModule(module)) {
                    JOptionPane.showMessageDialog(dialog,
                        "Module updated successfully!\n" +
                        "Module Code: " + moduleCode,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    dialog.dispose();
                    
                    moduleHandler.loadModules();
                    refreshModulesTable();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "Failed to update module!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers!");
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    public void deleteModule(JFrame parent, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent, "Please select a module to delete!");
            return;
        }
        
        String moduleCode = (String) table.getValueAt(selectedRow, 0);
        String moduleName = (String) table.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(parent,
            "Are you sure you want to delete this module?\n\n" +
            "Module Code: " + moduleCode + "\n" +
            "Module Name: " + moduleName + "\n\n" +
            "This action cannot be undone!",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (moduleHandler.deleteModule(moduleCode)) {
                JOptionPane.showMessageDialog(parent,
                    "Module deleted successfully!\n" +
                    "Module Code: " + moduleCode,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                moduleHandler.loadModules();
                refreshModulesTable();
            } else {
                JOptionPane.showMessageDialog(parent,
                    "Failed to delete module!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // LECTURER ASSIGNMENT METHODS 
    
    public void showAssignLecturerDialog(JFrame parent) {
        moduleHandler.loadModules();
        
        // Get all unassigned modules
        List<Module> unassignedModules = new ArrayList<>();
        List<Module> allModules = moduleHandler.getModulesByLeader(currentUserID);
        
        for (Module module : allModules) {
            if (module.getAssignedLecturerID() == null || module.getAssignedLecturerID().isEmpty()) {
                unassignedModules.add(module);
            }
        }
        
        if (unassignedModules.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                "All modules already have assigned lecturers!",
                "No Modules Available",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Get all lecturers
        List<User> lecturers = userHandler.getAllUsers().stream()
            .filter(u -> "LECTURER".equals(u.getRole()))
            .toList();
        
        if (lecturers.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                "No lecturers found in the system!",
                "No Lecturers",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog(parent, "Assign Lecturer to Module", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JLabel header = new JLabel("Assign Lecturer to Module");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Module selection
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Select Module:"), gbc);
        
        String[] moduleOptions = new String[unassignedModules.size()];
        Map<String, Module> moduleMap = new HashMap<>();
        for (int i = 0; i < unassignedModules.size(); i++) {
            Module module = unassignedModules.get(i);
            moduleOptions[i] = module.getModuleCode() + " - " + module.getModuleName() + 
                " (Sem " + module.getSemester() + ", " + module.getAcademicYear() + ")";
            moduleMap.put(moduleOptions[i], module);
        }
        
        JComboBox<String> moduleCombo = new JComboBox<>(moduleOptions);
        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(moduleCombo, gbc);
        
        // Lecturer selection
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Select Lecturer:"), gbc);
        
        String[] lecturerOptions = new String[lecturers.size()];
        Map<String, String> lecturerMap = new HashMap<>();
        for (int i = 0; i < lecturers.size(); i++) {
            User lecturer = lecturers.get(i);
            lecturerOptions[i] = lecturer.getUserID() + " - " + lecturer.getName() + 
                " (" + lecturer.getEmail() + ")";
            lecturerMap.put(lecturerOptions[i], lecturer.getUserID());
        }
        
        JComboBox<String> lecturerCombo = new JComboBox<>(lecturerOptions);
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(lecturerCombo, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton assignBtn = new JButton("Assign Lecturer");
        JButton cancelBtn = new JButton("Cancel");
        
        assignBtn.addActionListener(e -> {
            String selectedModuleOption = (String) moduleCombo.getSelectedItem();
            String selectedLecturerOption = (String) lecturerCombo.getSelectedItem();
            
            if (selectedModuleOption != null && selectedLecturerOption != null) {
                Module selectedModule = moduleMap.get(selectedModuleOption);
                String lecturerID = lecturerMap.get(selectedLecturerOption);
                
                if (moduleHandler.assignLecturerToModule(selectedModule.getModuleCode(), lecturerID)) {
                    JOptionPane.showMessageDialog(dialog,
                        "Lecturer assigned successfully to module " + selectedModule.getModuleCode() + "!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    dialog.dispose();
                    
                    moduleHandler.loadModules();
                    refreshModulesTable();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "Failed to assign lecturer!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(assignBtn);
        buttonPanel.add(cancelBtn);
        
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    public void removeLecturerAssignment(JFrame parent) {
        moduleHandler.loadModules();
        
        // Get modules with assigned lecturers
        List<Module> assignedModules = new ArrayList<>();
        List<Module> allModules = moduleHandler.getModulesByLeader(currentUserID);
        
        for (Module module : allModules) {
            if (module.getAssignedLecturerID() != null && !module.getAssignedLecturerID().isEmpty()) {
                assignedModules.add(module);
            }
        }
        
        if (assignedModules.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                "No modules have assigned lecturers!",
                "No Assignments",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Create selection dialog
        String[] moduleOptions = new String[assignedModules.size()];
        Map<String, Module> moduleMap = new HashMap<>();
        
        for (int i = 0; i < assignedModules.size(); i++) {
            Module module = assignedModules.get(i);
            User lecturer = userHandler.getUserByID(module.getAssignedLecturerID());
            String lecturerName = lecturer != null ? lecturer.getName() : "Unknown";
            
            moduleOptions[i] = module.getModuleCode() + " - " + module.getModuleName() + 
                " (Lecturer: " + lecturerName + ")";
            moduleMap.put(moduleOptions[i], module);
        }
        
        String selected = (String) JOptionPane.showInputDialog(parent,
            "Select a module to remove lecturer assignment:",
            "Remove Lecturer Assignment",
            JOptionPane.QUESTION_MESSAGE,
            null,
            moduleOptions,
            moduleOptions[0]);
        
        if (selected == null) return;
        
        Module selectedModule = moduleMap.get(selected);
        
        int confirm = JOptionPane.showConfirmDialog(parent,
            "Are you sure you want to remove the lecturer assignment from module " + 
            selectedModule.getModuleCode() + "?",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (moduleHandler.removeLecturerFromModule(selectedModule.getModuleCode())) {
                JOptionPane.showMessageDialog(parent,
                    "Lecturer assignment removed successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                moduleHandler.loadModules();
                refreshModulesTable();
            } else {
                JOptionPane.showMessageDialog(parent,
                    "Failed to remove lecturer assignment!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public void refreshLecturerAssignment() {
        moduleHandler.loadModules();
        refreshModulesTable();
        JOptionPane.showMessageDialog(null,
            "Lecturer assignments refreshed successfully!",
            "Refresh Complete",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    // ========== REPORT METHODS ==========
    
    public void generateEnrollmentReport(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Enrollment Report", true);
        dialog.setSize(650, 500);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Module Enrollment Statistics");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));
        header.setHorizontalAlignment(SwingConstants.CENTER);

        // Get modules for this academic leader
        List<Module> myModules = moduleHandler.getModulesByLeader(currentUserID);
        System.out.println("DEBUG: Found " + myModules.size() + " modules for leader " + currentUserID);

        // Create report table
        String[] columns = {"Module Code", "Module Name", "Semester", "Year", 
                           "Students Enrolled", "Capacity"};
        DefaultTableModel reportModel = new DefaultTableModel(columns, 0);

        // Initialize data handlers
        ClassDataHandler classHandler = ClassDataHandler.getInstance();

        // Add data from real files
        int totalEnrollment = 0;
        int totalCapacity = 0;

        for (Module module : myModules) {
            System.out.println("\n=== Processing module: " + module.getModuleCode() + " - " + module.getModuleName() + " ===");

            // Get ALL classes from classes.txt
            List<ClassEntity> allClasses = classHandler.getAllClasses();
            System.out.println("DEBUG: Total classes in system: " + allClasses.size());

            // Find classes for this specific module
            List<ClassEntity> moduleClasses = new ArrayList<>();
            for (ClassEntity cls : allClasses) {
                if (cls.getModuleCode().equalsIgnoreCase(module.getModuleCode())) {
                    moduleClasses.add(cls);
                    System.out.println("  Found class: " + cls.getClassID() + 
                                     " for module " + module.getModuleCode() + 
                                     " (Enrollment: " + cls.getCurrentEnrollment() + 
                                     ", Capacity: " + cls.getMaxStudents() + ")");
                }
            }

            System.out.println("DEBUG: Found " + moduleClasses.size() + " classes for this module");

            int totalStudentsEnrolled = 0;
            int totalModuleCapacity = 0;

            for (ClassEntity cls : moduleClasses) {
                System.out.println("  Processing class: " + cls.getClassID());

                // Get enrollment directly from the class entity
                int enrolled = cls.getCurrentEnrollment();
                int capacity = cls.getMaxStudents();

                System.out.println("    Enrolled: " + enrolled + ", Capacity: " + capacity);

                totalStudentsEnrolled += enrolled;
                totalModuleCapacity += capacity;
            }

            System.out.println("Module total - Enrolled: " + totalStudentsEnrolled + 
                             ", Capacity: " + totalModuleCapacity);

            reportModel.addRow(new Object[]{
                module.getModuleCode(),
                module.getModuleName(),
                module.getSemester(),
                module.getAcademicYear(),
                totalStudentsEnrolled,
                totalModuleCapacity
            });

            totalEnrollment += totalStudentsEnrolled;
            totalCapacity += totalModuleCapacity;
        }

        System.out.println("\n=== REPORT TOTALS ===");
        System.out.println("Total Enrollment across all modules: " + totalEnrollment);
        System.out.println("Total Capacity across all modules: " + totalCapacity);
        System.out.println("Modules with data: " + myModules.size());

        // If no modules found, show message
        if (myModules.isEmpty()) {
            reportModel.addRow(new Object[]{
                "No modules", "found for", "this academic", "leader", 0, 0
            });
        }

        JTable reportTable = new JTable(reportModel);
        reportTable.setFont(new Font("Arial", Font.PLAIN, 12));
        reportTable.setRowHeight(25);

        // Set column widths
        reportTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        reportTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        reportTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        reportTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        reportTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        reportTable.getColumnModel().getColumn(5).setPreferredWidth(80);

        // Right-align numeric columns
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        reportTable.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        reportTable.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        JScrollPane scrollPane = new JScrollPane(reportTable);

        // Summary panel
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        summaryPanel.add(createSummaryCard("Total Modules", String.valueOf(myModules.size()), 
            new Color(52, 152, 219)));
        summaryPanel.add(createSummaryCard("Total Enrollment", String.valueOf(totalEnrollment), 
            new Color(46, 204, 113)));
        summaryPanel.add(createSummaryCard("Total Capacity", String.valueOf(totalCapacity), 
            new Color(241, 196, 15)));

        // Export button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton exportBtn = new JButton("Export to CSV");
        exportBtn.setForeground(Color.BLACK);
        exportBtn.addActionListener(e -> exportReportToCSV(reportModel, "enrollment_report.csv"));

        JButton closeBtn = new JButton("Close");
        closeBtn.setForeground(Color.BLACK);
        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(exportBtn);
        buttonPanel.add(closeBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(summaryPanel, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    public void generateGradeReport(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Grade Distribution Report", true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Grade Distribution Analysis");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));
        header.setHorizontalAlignment(SwingConstants.CENTER);

        // Create grade distribution table
        String[] columns = {"Module", "A (≥85)", "B (70-84)", "C (60-69)", "D (50-59)", "F (<50)", "Avg Score", "Pass Rate"};
        DefaultTableModel gradeModel = new DefaultTableModel(columns, 0);

        List<Module> myModules = moduleHandler.getModulesByLeader(currentUserID);
        GradeDataHandler gradeHandler = GradeDataHandler.getInstance();

        for (Module module : myModules) {
            // Get real grades for this module
            List<Grade> moduleGrades = getGradesForModule(module.getModuleCode());

            if (!moduleGrades.isEmpty()) {
                // Calculate grade distribution
                Map<String, Integer> distribution = calculateGradeDistribution(moduleGrades);

                // Calculate average score
                double totalScore = 0;
                for (Grade grade : moduleGrades) {
                    totalScore += grade.getMarks();
                }
                double avgScore = totalScore / moduleGrades.size();

                // Calculate pass rate (A, B, C, D are passing grades)
                int passingStudents = distribution.get("A") + distribution.get("B") + 
                                     distribution.get("C") + distribution.get("D");
                double passRate = moduleGrades.size() > 0 ? 
                    (double) passingStudents / moduleGrades.size() * 100 : 0;

                gradeModel.addRow(new Object[]{
                    module.getModuleCode() + " - " + module.getModuleName(),
                    distribution.get("A"),
                    distribution.get("B"),
                    distribution.get("C"),
                    distribution.get("D"),
                    distribution.get("F"),
                    String.format("%.1f", avgScore),
                    String.format("%.1f%%", passRate)
                });
            } else {
                // No grades available
                gradeModel.addRow(new Object[]{
                    module.getModuleCode() + " - " + module.getModuleName(),
                    0, 0, 0, 0, 0,
                    "N/A",
                    "N/A"
                });
            }
        }

        JTable gradeTable = new JTable(gradeModel);
        gradeTable.setFont(new Font("Arial", Font.PLAIN, 12));
        gradeTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(gradeTable);

        // Summary
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        int modulesWithGrades = 0;
        for (Module module : myModules) {
            List<Grade> moduleGrades = getGradesForModule(module.getModuleCode());
            if (!moduleGrades.isEmpty()) {
                modulesWithGrades++;
            }
        }
        summaryPanel.add(new JLabel("Grade data available for " + modulesWithGrades + 
                                   " out of " + myModules.size() + " modules"));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton exportBtn = new JButton("Export to CSV");
        exportBtn.setForeground(Color.BLACK);
        exportBtn.addActionListener(e -> exportReportToCSV(gradeModel, "grade_report.csv"));

        JButton closeBtn = new JButton("Close");
        closeBtn.setForeground(Color.BLACK);
        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(exportBtn);
        buttonPanel.add(closeBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(summaryPanel, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    public void generatePerformanceReport(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Performance Analysis Report", true);
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Student Performance Analysis");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));
        header.setHorizontalAlignment(SwingConstants.CENTER);

        // Get modules for this academic leader
        List<Module> myModules = moduleHandler.getModulesByLeader(currentUserID);

        // Create performance table
        String[] columns = {"Module", "Semester", "Year", "Avg Score", "Top 10% Avg", 
                           "Bottom 10% Avg", "Std Deviation", "Performance Trend"};
        DefaultTableModel performanceModel = new DefaultTableModel(columns, 0);

        for (Module module : myModules) {
            // Get real grades for this module
            List<Grade> moduleGrades = getGradesForModule(module.getModuleCode());

            if (!moduleGrades.isEmpty()) {
                // Calculate statistics from real data
                double avgScore = calculateAverageScore(moduleGrades);
                double top10Avg = calculateTopPercentileAverage(moduleGrades, 10);
                double bottom10Avg = calculateBottomPercentileAverage(moduleGrades, 10);
                double stdDev = calculateStandardDeviation(moduleGrades);
                String trend = determinePerformanceTrend(moduleGrades);

                performanceModel.addRow(new Object[]{
                    module.getModuleCode(),
                    module.getSemester(),
                    module.getAcademicYear(),
                    String.format("%.1f", avgScore),
                    String.format("%.1f", top10Avg),
                    String.format("%.1f", bottom10Avg),
                    String.format("%.1f", stdDev),
                    trend
                });
            } else {
                // No grades available
                performanceModel.addRow(new Object[]{
                    module.getModuleCode(),
                    module.getSemester(),
                    module.getAcademicYear(),
                    "N/A",
                    "N/A",
                    "N/A",
                    "N/A",
                    "No Data"
                });
            }
        }

        JTable performanceTable = new JTable(performanceModel);
        performanceTable.setFont(new Font("Arial", Font.PLAIN, 12));
        performanceTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(performanceTable);

        // Analysis summary based on real data
        JTextArea analysisArea = new JTextArea(5, 50);
        analysisArea.setEditable(false);
        analysisArea.setFont(new Font("Arial", Font.PLAIN, 12));
        analysisArea.setText(generateRealPerformanceAnalysis(myModules));
        analysisArea.setBorder(BorderFactory.createTitledBorder("Performance Analysis Summary"));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton exportBtn = new JButton("Export to CSV");
        exportBtn.setForeground(Color.BLACK);
        exportBtn.addActionListener(e -> exportReportToCSV(performanceModel, "performance_report.csv"));

        JButton closeBtn = new JButton("Close");
        closeBtn.setForeground(Color.BLACK);
        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(exportBtn);
        buttonPanel.add(closeBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(new JScrollPane(analysisArea), BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    // Helper methods for performance analysis
    private double calculateAverageScore(List<Grade> grades) {
        double total = 0;
        for (Grade grade : grades) {
            total += grade.getMarks();
        }
        return grades.isEmpty() ? 0 : total / grades.size();
    }

    private double calculateTopPercentileAverage(List<Grade> grades, int percentile) {
        if (grades.isEmpty()) return 0;

        // Sort grades in descending order
        List<Grade> sorted = new ArrayList<>(grades);
        sorted.sort((g1, g2) -> Double.compare(g2.getMarks(), g1.getMarks()));

        int topCount = Math.max(1, (int) Math.ceil(grades.size() * percentile / 100.0));
        double total = 0;
        for (int i = 0; i < topCount && i < sorted.size(); i++) {
            total += sorted.get(i).getMarks();
        }
        return total / topCount;
    }

    private double calculateBottomPercentileAverage(List<Grade> grades, int percentile) {
        if (grades.isEmpty()) return 0;

        // Sort grades in ascending order
        List<Grade> sorted = new ArrayList<>(grades);
        sorted.sort((g1, g2) -> Double.compare(g1.getMarks(), g2.getMarks()));

        int bottomCount = Math.max(1, (int) Math.ceil(grades.size() * percentile / 100.0));
        double total = 0;
        for (int i = 0; i < bottomCount && i < sorted.size(); i++) {
            total += sorted.get(i).getMarks();
        }
        return total / bottomCount;
    }

    private double calculateStandardDeviation(List<Grade> grades) {
        if (grades.isEmpty()) return 0;

        double mean = calculateAverageScore(grades);
        double sumSquaredDiff = 0;

        for (Grade grade : grades) {
            double diff = grade.getMarks() - mean;
            sumSquaredDiff += diff * diff;
        }

        return Math.sqrt(sumSquaredDiff / grades.size());
    }

    private String determinePerformanceTrend(List<Grade> grades) {
        if (grades.size() < 5) return "→ Insufficient Data";

        // For simplicity, we'll use random trend based on average score
        double avgScore = calculateAverageScore(grades);

        if (avgScore >= 75) return "↗ Excellent";
        else if (avgScore >= 65) return "↗ Good";
        else if (avgScore >= 55) return "→ Average";
        else if (avgScore >= 45) return "↘ Needs Improvement";
        else return "↘ Poor";
    }

    private String generateRealPerformanceAnalysis(List<Module> modules) {
        StringBuilder analysis = new StringBuilder();
        analysis.append("Performance Analysis for ").append(modules.size()).append(" modules:\n\n");

        if (modules.isEmpty()) {
            analysis.append("No modules available for analysis.");
            return analysis.toString();
        }

        // Count modules with performance data
        int modulesWithData = 0;
        int excellentModules = 0;
        int goodModules = 0;
        int averageModules = 0;
        int poorModules = 0;

        for (Module module : modules) {
            List<Grade> moduleGrades = getGradesForModule(module.getModuleCode());
            if (!moduleGrades.isEmpty()) {
                modulesWithData++;
                double avgScore = calculateAverageScore(moduleGrades);

                if (avgScore >= 75) excellentModules++;
                else if (avgScore >= 65) goodModules++;
                else if (avgScore >= 50) averageModules++;
                else poorModules++;
            }
        }

        analysis.append("• ").append(modulesWithData).append(" modules have performance data\n");
        analysis.append("• ").append(excellentModules).append(" modules with excellent performance (≥75)\n");
        analysis.append("• ").append(goodModules).append(" modules with good performance (65-74)\n");
        analysis.append("• ").append(averageModules).append(" modules with average performance (50-64)\n");
        analysis.append("• ").append(poorModules).append(" modules needing attention (<50)\n\n");

        analysis.append("Recommendations:\n");
        if (poorModules > 0) {
            analysis.append("1. Review ").append(poorModules).append(" module(s) with poor performance\n");
        }
        if (excellentModules > 0) {
            analysis.append("2. Share best practices from ").append(excellentModules).append(" excellent module(s)\n");
        }
        if (modules.size() > modulesWithData) {
            analysis.append("3. Collect data for ").append(modules.size() - modulesWithData).append(" module(s) without grades\n");
        }
        analysis.append("4. Schedule performance reviews for concerning modules");

        return analysis.toString();
    }
    
    // HELPER METHODS 
    
    private JPanel createSummaryCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        titleLabel.setForeground(Color.DARK_GRAY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 18));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void exportReportToCSV(DefaultTableModel model, String filename) {
        try (PrintWriter writer = new PrintWriter(new File(filename))) {
            // Write header
            for (int i = 0; i < model.getColumnCount(); i++) {
                writer.print(model.getColumnName(i));
                if (i < model.getColumnCount() - 1) {
                    writer.print(",");
                }
            }
            writer.println();
            
            // Write data
            for (int row = 0; row < model.getRowCount(); row++) {
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Object value = model.getValueAt(row, col);
                    writer.print(value != null ? value.toString() : "");
                    if (col < model.getColumnCount() - 1) {
                        writer.print(",");
                    }
                }
                writer.println();
            }
            
            JOptionPane.showMessageDialog(null,
                "Report exported successfully to " + filename,
                "Export Complete",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Failed to export report: " + e.getMessage(),
                "Export Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // DASHBOARD STATISTICS 
    
    public int getTotalModulesCount() {
        moduleHandler.loadModules();
        return moduleHandler.getTotalModulesCount(currentUserID);
    }
    
    public int getAssignedModulesCount() {
        moduleHandler.loadModules();
        return moduleHandler.getAssignedModulesCount(currentUserID);
    }
    
    public int getUnassignedModulesCount() {
        moduleHandler.loadModules();
        return moduleHandler.getUnassignedModulesCount(currentUserID);
    }
    
    private ClassEntity getClassById(String classID) {
        try {
            ClassDataHandler classHandler = ClassDataHandler.getInstance();
            List<ClassEntity> allClasses = classHandler.getAllClasses();
            for (ClassEntity cls : allClasses) {
                if (cls.getClassID().equals(classID)) {
                    return cls;
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting class by ID: " + e.getMessage());
        }
        return null;
    }

    // Helper method to get all classes for a module
    private List<ClassEntity> getClassesByModule(String moduleCode) {
        List<ClassEntity> result = new ArrayList<>();
        try {
            ClassDataHandler classHandler = ClassDataHandler.getInstance();
            List<ClassEntity> allClasses = classHandler.getAllClasses();

            System.out.println("DEBUG: Searching for classes with module code: " + moduleCode);
            System.out.println("DEBUG: Total classes in system: " + allClasses.size());

            for (ClassEntity cls : allClasses) {
                System.out.println("  Checking class " + cls.getClassID() + " -> Module: " + cls.getModuleCode());
                if (cls.getModuleCode().equalsIgnoreCase(moduleCode)) {
                    result.add(cls);
                    System.out.println("    ✓ MATCH FOUND!");
                }
            }

            System.out.println("DEBUG: Found " + result.size() + " classes for module " + moduleCode);

        } catch (Exception e) {
            System.err.println("Error getting classes by module: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    // Helper method to calculate grade distribution
    private Map<String, Integer> calculateGradeDistribution(List<Grade> grades) {
        Map<String, Integer> distribution = new HashMap<>();
        distribution.put("A", 0);
        distribution.put("B", 0);
        distribution.put("C", 0);
        distribution.put("D", 0);
        distribution.put("F", 0);

        for (Grade grade : grades) {
            String gradeLetter = grade.getGrade();
            if (distribution.containsKey(gradeLetter)) {
                distribution.put(gradeLetter, distribution.get(gradeLetter) + 1);
            }
        }

        return distribution;
    }

    // Helper method to get grades for a module
    private List<Grade> getGradesForModule(String moduleCode) {
        List<Grade> moduleGrades = new ArrayList<>();
        try {
            System.out.println("Getting grades for module: " + moduleCode);

            // Get all classes for this module
            List<ClassEntity> moduleClasses = getClassesByModule(moduleCode);
            System.out.println("Found " + moduleClasses.size() + " classes for module " + moduleCode);

            // Get all assessments
            assessmentHandler = AssessmentDataHandler.getInstance();
            List<Assessment> allAssessments = assessmentHandler.getAllAssessments();
            System.out.println("Total assessments in system: " + allAssessments.size());

            // Get all grades
            GradeDataHandler gradeHandler = GradeDataHandler.getInstance();
            List<Grade> allGrades = gradeHandler.getAllGrades();
            System.out.println("Total grades in system: " + allGrades.size());

            // For each class in this module
            for (ClassEntity cls : moduleClasses) {
                System.out.println("Processing class: " + cls.getClassID());

                // Find assessments for this class
                List<Assessment> classAssessments = assessmentHandler.getAssessmentsByClass(cls.getClassID());
                System.out.println("  Found " + classAssessments.size() + " assessments for this class");

                // Find grades for each assessment
                for (Assessment assessment : classAssessments) {
                    System.out.println("    Processing assessment: " + assessment.getAssessmentID());

                    // Get grades for this assessment
                    List<Grade> assessmentGrades = gradeHandler.getGradesByAssessment(assessment.getAssessmentID());
                    System.out.println("      Found " + assessmentGrades.size() + " grades for this assessment");

                    moduleGrades.addAll(assessmentGrades);
                }
            }

            System.out.println("Total grades found for module " + moduleCode + ": " + moduleGrades.size());

        } catch (Exception e) {
            System.err.println("Error getting grades for module " + moduleCode + ": " + e.getMessage());
            e.printStackTrace();
        }
        return moduleGrades;
    }
}
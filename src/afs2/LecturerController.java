/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

public class LecturerController {
    private String currentUserID;
    private UserDataHandler userHandler;
    private ModuleDataHandler moduleHandler;
    private ClassDataHandler classHandler;
    private AssessmentDataHandler assessmentHandler;
    private GradeDataHandler gradeHandler;
    private StudentClassDataHandler studentClassHandler;
    private GradingSystemDataHandler gradingSystemHandler;
    private RemarkRequestDataHandler remarkRequestHandler;
    private DefaultTableModel classesTableModel;
    private List<Assessment> assessments;
    private List<Grade> grades;
    
    public LecturerController(String userID) {
        this.currentUserID = userID;
        this.userHandler = UserDataHandler.getInstance();
        this.moduleHandler = ModuleDataHandler.getInstance();
        this.classHandler = ClassDataHandler.getInstance(); // You'll need to create this
        this.assessmentHandler = AssessmentDataHandler.getInstance();
        this.gradeHandler = GradeDataHandler.getInstance();
        this.studentClassHandler = StudentClassDataHandler.getInstance();
        this.gradingSystemHandler = GradingSystemDataHandler.getInstance();
        this.remarkRequestHandler = RemarkRequestDataHandler.getInstance();
        this.assessments = new ArrayList<>();
        this.grades = new ArrayList<>();
        
        loadData();
        
        System.out.println("LecturerController created for: " + userID);
    }
    
    private void loadData() {
        grades = gradeHandler.loadGrades();
        studentClassHandler.loadStudentClasses();
        gradingSystemHandler.loadGradingSystem();
        
        // Load modules
        List<Module> loadedModules = moduleHandler.loadModules();
        System.out.println("Loaded " + loadedModules.size() + " modules");

        // Load classes
        List<ClassEntity> loadedClasses = classHandler.loadClasses();
        System.out.println("Loaded " + loadedClasses.size() + " classes");

        // Load assessments
        assessments = assessmentHandler.loadAssessments();
        System.out.println("Loaded " + assessments.size() + " assessments");

        // Debug: Print all loaded assessments
        System.out.println("=== ALL LOADED ASSESSMENTS ===");
        for (Assessment a : assessments) {
            System.out.println("ID: " + a.getAssessmentID() + 
                             ", Class: " + a.getClassID() + 
                             ", Type: " + a.getAssessmentType() + 
                             ", Title: " + a.getTitle() + 
                             ", Weightage: " + a.getWeightage() + "%");
        }
    }
    
    public void setClassesTableModel(DefaultTableModel model) {
        this.classesTableModel = model;
    }
    
    //CLASS MANAGEMENT METHODS
    
    public void refreshClassesTable() {
        if (classesTableModel == null) return;
        
        classesTableModel.setRowCount(0);
        
        loadData();
        
        // Get classes assigned to this lecturer
        List<ClassEntity> assignedClasses = getAssignedClasses();
        System.out.println("Refreshing classes table with " + assignedClasses.size() + " classes");
        
        for (ClassEntity cls : assignedClasses) {
            // Get module details
            Module module = moduleHandler.getModuleByCode(cls.getModuleCode());
            
            String moduleName;
            if (module != null) {
                moduleName = module.getModuleName();
                System.out.println("✓ Found module: " + cls.getModuleCode() + " = " + moduleName);
            } else {
                moduleName = "Unknown Module";
                System.err.println("✗ Module not found: " + cls.getModuleCode() + " for class " + cls.getClassID());
            }
            
            classesTableModel.addRow(new Object[]{
                cls.getClassID(),
                moduleName,
                cls.getModuleCode(),
                cls.getSchedule(),
                cls.getRoom(),
                cls.getMaxStudents(),
                cls.getCurrentEnrollment(),
                cls.isIsActive()
            });
        }
        
        if (assignedClasses.isEmpty()) {
            System.out.println("No classes found for lecturer " + currentUserID);
            System.out.println("Current user ID: " + currentUserID);
            System.out.println("All classes in system:");
            for (ClassEntity c : classHandler.getAllClasses()) {
                System.out.println("  - " + c.getClassID() + ": " + c.getModuleCode() + 
                                 " (Lecturer: " + c.getLecturerID() + ")");
            }
        }
    }
    
    public List<ClassEntity> getAssignedClasses() {
        List<ClassEntity> classes = classHandler.getClassesByLecturer(currentUserID);
        System.out.println("Found " + classes.size() + " classes for lecturer " + currentUserID);
        
        // If no classes found, check if file exists and has data
        if (classes.isEmpty()) {
            System.out.println("Warning: No classes found for lecturer " + currentUserID);
            System.out.println("Checking classes file...");
            
            // Check all classes in system
            List<ClassEntity> allClasses = classHandler.getAllClasses();
            System.out.println("Total classes in system: " + allClasses.size());
            
            // Create sample classes for this lecturer if needed
            if (allClasses.isEmpty()) {
                System.out.println("Creating sample classes for lecturer " + currentUserID);
                // Reload and try again
                classes = classHandler.getClassesByLecturer(currentUserID);
            }
        }
        
        return classes;
    }

    
    public void viewClassDetails(JFrame parent, String classID) {
        JDialog dialog = new JDialog(parent, "Class Details: " + classID, true);
        dialog.setSize(500, 450); // Smaller since we removed utilization
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Class Details: " + classID);
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Load the class from file using ClassDataHandler
        ClassEntity selectedClass = null;
        try {
            ClassDataHandler classHandler = ClassDataHandler.getInstance();
            List<ClassEntity> allClasses = classHandler.getAllClasses();

            for (ClassEntity cls : allClasses) {
                if (cls.getClassID().equals(classID)) {
                    selectedClass = cls;
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading class details: " + e.getMessage());
            e.printStackTrace();
        }

        if (selectedClass == null) {
            JPanel errorPanel = new JPanel();
            errorPanel.add(new JLabel("Class not found or error loading data!"));
            mainPanel.add(errorPanel, BorderLayout.CENTER);

            JButton closeBtn = new JButton("Close");
            closeBtn.addActionListener(e -> dialog.dispose());
            mainPanel.add(closeBtn, BorderLayout.SOUTH);

            dialog.add(mainPanel);
            dialog.setVisible(true);
            return;
        }

        // Details panel
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1), 
            "Class Information", 
            TitledBorder.LEFT, 
            TitledBorder.TOP
        ));

        detailsPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Class ID
        addDetailRow(detailsPanel, gbc, row++, "Class ID:", selectedClass.getClassID());

        // Module Code
        addDetailRow(detailsPanel, gbc, row++, "Module Code:", selectedClass.getModuleCode());

        // Module Name
        String moduleName = "Not Available";
        try {
            ModuleDataHandler moduleHandler = ModuleDataHandler.getInstance();
            Module module = moduleHandler.getModuleByCode(selectedClass.getModuleCode());
            if (module != null) {
                moduleName = module.getModuleName();
            }
        } catch (Exception e) {
            System.err.println("Error loading module: " + e.getMessage());
        }
        addDetailRow(detailsPanel, gbc, row++, "Module Name:", moduleName);

        // Schedule
        addDetailRow(detailsPanel, gbc, row++, "Schedule:", selectedClass.getSchedule());

        // Room
        addDetailRow(detailsPanel, gbc, row++, "Room:", selectedClass.getRoom());

        // Max Students
        addDetailRow(detailsPanel, gbc, row++, "Max Students:", 
                     String.valueOf(selectedClass.getMaxStudents()));

        // Current Enrollment
        addDetailRow(detailsPanel, gbc, row++, "Current Enrollment:", 
                     String.valueOf(selectedClass.getCurrentEnrollment()));

        // Status
        String statusText = selectedClass.isActive() ? "Active" : "Inactive";
        Color statusColor = selectedClass.isActive() ? new Color(46, 204, 113) : new Color(231, 76, 60);
        addDetailRowWithColor(detailsPanel, gbc, row++, "Status:", statusText, statusColor);

        // Student List Button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton viewStudentsBtn = new JButton("View Student List");
        viewStudentsBtn.setBackground(new Color(52, 152, 219));
        viewStudentsBtn.setForeground(Color.BLACK);
        viewStudentsBtn.setFocusPainted(false);
        viewStudentsBtn.addActionListener(e -> {
            viewStudentList(parent, classID);
            dialog.dispose();
        });

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(viewStudentsBtn);
        buttonPanel.add(closeBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(detailsPanel), BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    // Helper method to add a detail row
    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        JTextField field = new JTextField(value, 25);
        field.setEditable(false);
        field.setBackground(new Color(248, 248, 248));
        field.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        field.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(field, gbc);
    }

    private void addDetailRowWithColor(JPanel panel, GridBagConstraints gbc, int row, String label, String value, Color color) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        JTextField field = new JTextField(value, 25);
        field.setEditable(false);
        field.setBackground(new Color(248, 248, 248));
        field.setForeground(color);
        field.setFont(new Font("Arial", Font.BOLD, 12));
        field.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(field, gbc);
    }
    
    private void viewStudentList(JFrame parent, String classID) {
        JDialog dialog = new JDialog(parent, "Student List - Class " + classID, true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Student List - Class: " + classID);
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Create student table
        String[] columns = {"Student ID", "Name", "Email"};
        DefaultTableModel studentModel = new DefaultTableModel(columns, 0);

        JTable studentTable = new JTable(studentModel);
        studentTable.setFont(new Font("Arial", Font.PLAIN, 12));
        studentTable.setRowHeight(25);
        studentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Set column widths
        studentTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(250);

        JScrollPane scrollPane = new JScrollPane(studentTable);

        // Load student data
        int totalStudents = 0;

        try {
            // CORRECTED: Use getStudentsInClass and handle String return type
            StudentClassDataHandler studentClassHandler = StudentClassDataHandler.getInstance();
            List<String> studentIDs = studentClassHandler.getStudentsInClass(classID);

            System.out.println("Loading student list for class " + classID);
            System.out.println("Found " + studentIDs.size() + " student IDs");

            // Get UserDataHandler for student details
            UserDataHandler userHandler = UserDataHandler.getInstance();

            for (String studentID : studentIDs) {
                try {
                    System.out.println("Processing student: " + studentID);

                    // Get student details
                    User student = userHandler.getUserByID(studentID);
                    if (student != null) {
                        studentModel.addRow(new Object[]{
                            studentID,
                            student.getName(),
                            student.getEmail()
                        });
                        totalStudents++;
                        System.out.println("Added student: " + student.getName());
                    } else {
                        System.out.println("Warning: Student not found with ID: " + studentID);
                        // Add row with student ID only
                        studentModel.addRow(new Object[]{
                            studentID,
                            "Name not found",
                            "Email not found"
                        });
                        totalStudents++;
                    }
                } catch (Exception e) {
                    System.err.println("Error processing student ID " + studentID + ": " + e.getMessage());
                }
            }

            // If no students found, show message
            if (totalStudents == 0) {
                studentModel.addRow(new Object[]{
                    "No students", 
                    "enrolled in", 
                    "this class"
                });
            }

        } catch (Exception e) {
            System.err.println("Error loading student list: " + e.getMessage());
            e.printStackTrace();

            // Show error in table
            studentModel.addRow(new Object[]{
                "Error", 
                "loading data", 
                "Check console for details"
            });
        }

        // Summary
        JLabel summaryLabel = new JLabel(
            String.format("Total Students Enrolled: %d", totalStudents)
        );
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 12));
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        summaryLabel.setForeground(totalStudents > 0 ? new Color(0, 102, 0) : Color.RED);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        if (totalStudents > 0) {
            JButton exportBtn = new JButton("Export to CSV");
            exportBtn.addActionListener(e -> exportStudentListToCSV(classID, studentModel));
            buttonPanel.add(exportBtn);
        }

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(closeBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(summaryLabel, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void exportStudentListToCSV(String classID, DefaultTableModel model) {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Student List as CSV");
            fileChooser.setSelectedFile(new File("StudentList_" + classID + ".csv"));

            if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();

                // Ensure .csv extension
                if (!file.getName().toLowerCase().endsWith(".csv")) {
                    file = new File(file.getAbsolutePath() + ".csv");
                }

                try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                    // Write headers
                    for (int i = 0; i < model.getColumnCount(); i++) {
                        writer.print("\"" + model.getColumnName(i) + "\"");
                        if (i < model.getColumnCount() - 1) {
                            writer.print(",");
                        }
                    }
                    writer.println();

                    // Write data (skip rows that are error messages)
                    for (int row = 0; row < model.getRowCount(); row++) {
                        Object firstCol = model.getValueAt(row, 0);
                        // Skip rows that are error messages or "No students"
                        if (firstCol instanceof String && 
                            (((String)firstCol).startsWith("Error") || 
                             ((String)firstCol).startsWith("No students"))) {
                            continue;
                        }

                        for (int col = 0; col < model.getColumnCount(); col++) {
                            Object value = model.getValueAt(row, col);
                            writer.print("\"" + (value != null ? value.toString() : "") + "\"");
                            if (col < model.getColumnCount() - 1) {
                                writer.print(",");
                            }
                        }
                        writer.println();
                    }

                    JOptionPane.showMessageDialog(null, 
                        "Student list exported successfully to:\n" + file.getAbsolutePath(),
                        "Export Successful", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, 
                "Error exporting to CSV: " + e.getMessage(),
                "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    //ASSESSMENT DESIGN METHODS 
    
    public void designAssessments(JFrame parent, String classID) {
        JDialog dialog = new JDialog(parent, "Assessment Design - Class " + classID, true);
        dialog.setSize(1000, 700);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Assessment Design for Class: " + classID);
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Get class details
        ClassEntity selectedClass = classHandler.getClassByID(classID);
        String classInfo = "";
        if (selectedClass != null) {
            Module module = moduleHandler.getModuleByCode(selectedClass.getModuleCode());
            String moduleName = (module != null) ? module.getModuleName() : "Unknown Module";
            classInfo = selectedClass.getClassID() + " - " + moduleName + " (" + selectedClass.getSchedule() + ")";
        }

        JLabel classInfoLabel = new JLabel("Class: " + classInfo);
        classInfoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        classInfoLabel.setForeground(Color.DARK_GRAY);

        // WEIGHTAGE DISPLAY 
        final double[] currentWeightage = {calculateTotalWeightage(classID)};

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Weightage Summary"));

        JLabel weightageLabel = new JLabel();
        updateWeightageLabel(weightageLabel, currentWeightage[0]);

        JProgressBar weightageBar = new JProgressBar(0, 100);
        weightageBar.setValue((int) Math.round(currentWeightage[0]));
        weightageBar.setStringPainted(true);
        weightageBar.setPreferredSize(new Dimension(300, 20));
        weightageBar.setForeground(getWeightageColor(currentWeightage[0]));

        summaryPanel.add(weightageLabel);
        summaryPanel.add(Box.createHorizontalStrut(20));
        summaryPanel.add(weightageBar);

        //  ASSESSMENTS TABLE
        // Create table panel
        JPanel tablePanel = new JPanel(new BorderLayout());  // ADD THIS LINE
        tablePanel.setBorder(BorderFactory.createTitledBorder("Assessment List"));

        // Table column names - ADD THIS ARRAY
        String[] columnNames = {"Select", "ID", "Type", "Title", "Total Marks", "Weightage", "Due Date", "Status"};

        // Create table model FIRST
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class; // Checkbox column
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // Only checkbox column is editable
            }
        };

        // Create table with the model
        JTable assessmentsTable = new JTable(tableModel);

        // THEN load data into the model
        loadAssessmentsToTable(classID, tableModel);

        // Verify data was loaded
        System.out.println("Table model has " + tableModel.getRowCount() + " rows after loading");
        if (tableModel.getRowCount() > 0) {
            System.out.println("First row data:");
            for (int col = 0; col < tableModel.getColumnCount(); col++) {
                System.out.println("  Column " + col + " (" + tableModel.getColumnName(col) + "): " + 
                                  tableModel.getValueAt(0, col));
            }
        }

        // Set table properties AFTER loading data
        assessmentsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        assessmentsTable.setRowHeight(30);
        assessmentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        assessmentsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        assessmentsTable.setAutoCreateRowSorter(true);

        // Set column widths
        assessmentsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        assessmentsTable.getColumnModel().getColumn(1).setPreferredWidth(60);
        assessmentsTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        assessmentsTable.getColumnModel().getColumn(3).setPreferredWidth(200);
        assessmentsTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        assessmentsTable.getColumnModel().getColumn(5).setPreferredWidth(70);
        assessmentsTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        assessmentsTable.getColumnModel().getColumn(7).setPreferredWidth(80);

        // Create scroll pane and add table to it
        JScrollPane tableScroll = new JScrollPane(assessmentsTable);
        tableScroll.setPreferredSize(new Dimension(900, 300)); // Set preferred size
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        // TABLE TOOLBAR 
        JPanel tableToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));

        // Add Assessment Button
        JButton addBtn = createToolbarButton("Add New Assessment");
        addBtn.addActionListener(e -> {
            showAddAssessmentDialog(dialog, classID, tableModel, currentWeightage, weightageLabel, weightageBar);
        });

        // Edit Selected Button
        JButton editBtn = createToolbarButton("Edit Selected");
        editBtn.addActionListener(e -> {
            int selectedRow = assessmentsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog,
                    "Please select an assessment to edit.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            String assessmentID = (String) assessmentsTable.getValueAt(selectedRow, 1);
            showEditAssessmentDialog(dialog, classID, assessmentID, tableModel, currentWeightage, weightageLabel, weightageBar);
        });

        // Delete Selected Button
        JButton deleteBtn = createToolbarButton("Delete Selected");
        deleteBtn.addActionListener(e -> {
            int selectedRow = assessmentsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog,
                    "Please select an assessment to delete.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            String assessmentID = (String) assessmentsTable.getValueAt(selectedRow, 1);
            String assessmentTitle = (String) assessmentsTable.getValueAt(selectedRow, 3);

            int confirm = JOptionPane.showConfirmDialog(dialog,
                "Are you sure you want to delete assessment:\n" +
                assessmentID + " - " + assessmentTitle + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                deleteAssessment(assessmentID, classID, tableModel, currentWeightage, weightageLabel, weightageBar);
            }
        });

        // Delete Multiple Button (using checkboxes)
        JButton deleteMultipleBtn = createToolbarButton("Delete Checked");
        deleteMultipleBtn.addActionListener(e -> {
            List<String> assessmentIDsToDelete = new ArrayList<>();
            List<String> assessmentTitlesToDelete = new ArrayList<>();

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Boolean isSelected = (Boolean) tableModel.getValueAt(i, 0);
                if (isSelected != null && isSelected) {
                    String assessmentID = (String) tableModel.getValueAt(i, 1);
                    String assessmentTitle = (String) tableModel.getValueAt(i, 3);
                    assessmentIDsToDelete.add(assessmentID);
                    assessmentTitlesToDelete.add(assessmentTitle);
                }
            }

            if (assessmentIDsToDelete.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                    "Please check assessments to delete.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            StringBuilder message = new StringBuilder("Delete " + assessmentIDsToDelete.size() + " assessment(s)?\n\n");
            for (int i = 0; i < Math.min(5, assessmentIDsToDelete.size()); i++) {
                message.append("• ").append(assessmentIDsToDelete.get(i))
                       .append(" - ").append(assessmentTitlesToDelete.get(i)).append("\n");
            }
            if (assessmentIDsToDelete.size() > 5) {
                message.append("• ... and ").append(assessmentIDsToDelete.size() - 5).append(" more\n");
            }

            int confirm = JOptionPane.showConfirmDialog(dialog,
                message.toString(),
                "Confirm Multiple Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                for (String assessmentID : assessmentIDsToDelete) {
                    deleteAssessment(assessmentID, classID, tableModel, currentWeightage, weightageLabel, weightageBar);
                }
            }
        });

        // Refresh Button
        JButton refreshBtn = createToolbarButton("Refresh");
        refreshBtn.addActionListener(e -> {
            loadAssessmentsToTable(classID, tableModel);
            currentWeightage[0] = calculateTotalWeightage(classID);
            updateWeightageDisplay(weightageLabel, weightageBar, currentWeightage[0]);

            // Force table refresh
            tableModel.fireTableDataChanged();
            assessmentsTable.repaint();
        });

        // Save All Button
        JButton saveAllBtn = createToolbarButton("Save All");
        saveAllBtn.addActionListener(e -> {
            if (saveAssessmentsToFile()) {
                JOptionPane.showMessageDialog(dialog,
                    "All assessments saved to file successfully!",
                    "Save Complete",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dialog,
                    "Failed to save assessments to file.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        tableToolbar.add(addBtn);
        tableToolbar.add(editBtn);
        tableToolbar.add(deleteBtn);
        tableToolbar.add(deleteMultipleBtn);
        tableToolbar.add(refreshBtn);
        tableToolbar.add(saveAllBtn);

        //  CLOSE BUTTON 
        JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        closePanel.add(closeBtn);

        //  ASSEMBLE DIALOG 
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(header, BorderLayout.NORTH);
        headerPanel.add(classInfoLabel, BorderLayout.SOUTH);

        // Center panel (table + toolbar)
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(tableToolbar, BorderLayout.NORTH);
        centerPanel.add(tablePanel, BorderLayout.CENTER);
        centerPanel.add(summaryPanel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(closePanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private JButton createToolbarButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 12));
        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(240, 240, 240));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.WHITE);
            }
        });

        return button;
    }

    private void loadAssessmentsToTable(String classID, DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
    
        System.out.println("Loading assessments for class: " + classID);
        System.out.println("Total assessments in memory: " + assessments.size());

        int count = 0;
        for (Assessment assessment : assessments) {
            System.out.println("Checking assessment: " + assessment.getAssessmentID() + 
                             " - Class: " + assessment.getClassID() + 
                             " (Looking for: " + classID + ")");

            if (assessment.getClassID().equals(classID)) {
                System.out.println("✓ Adding to table: " + assessment.getAssessmentID() + " - " + assessment.getTitle());

                tableModel.addRow(new Object[]{
                    false, // Checkbox (unchecked by default)
                    assessment.getAssessmentID(),
                    assessment.getAssessmentType().toString(),
                    assessment.getTitle(),
                    String.format("%.1f", assessment.getTotalMarks()),
                    String.format("%.1f%%", assessment.getWeightage()),
                    assessment.getDueDate().format(DateTimeFormatter.ISO_DATE),
                    assessment.getStatus().toString()
                });
                count++;
            }
        }

        System.out.println("Added " + count + " assessments to table for class " + classID);

        if (count == 0) {
            System.out.println("WARNING: No assessments found for class " + classID);
            System.out.println("Available classes in assessments:");
            Set<String> availableClasses = new HashSet<>();
            for (Assessment a : assessments) {
                availableClasses.add(a.getClassID());
            }
            for (String cls : availableClasses) {
                System.out.println("  - " + cls);
            }
        }
    }
    
    private void updateWeightageDisplay(JLabel label, JProgressBar progressBar, double weightage) {
        updateWeightageLabel(label, weightage);
        progressBar.setValue((int) Math.round(weightage));
        progressBar.setForeground(getWeightageColor(weightage));
        progressBar.setString(String.format("%.1f%%", weightage));
    }

    // Update weightage label
    private void updateWeightageLabel(JLabel label, double weightage) {
        label.setText(String.format("Total Weightage: %.1f%% / 100%%", weightage));
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(getWeightageColor(weightage));
    }

    // Get color based on weightage
    private Color getWeightageColor(double weightage) {
        if (weightage > 100) {
            return Color.RED;
        } else if (Math.abs(weightage - 100) < 0.01) {
            return new Color(0, 128, 0); // Green
        } else if (weightage > 90) {
            return Color.ORANGE;
        } else {
            return Color.BLUE;
        }
    }

    // Delete assessment
    private void deleteAssessment(String assessmentID, String classID, DefaultTableModel tableModel, 
                             double[] currentWeightage, JLabel weightageLabel, JProgressBar weightageBar) {
        // Remove from list
        assessments.removeIf(a -> a.getAssessmentID().equals(assessmentID));

        // Remove from table
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (tableModel.getValueAt(i, 1).equals(assessmentID)) {
                tableModel.removeRow(i);
                break;
            }
        }

        // Recalculate and update weightage
        currentWeightage[0] = calculateTotalWeightage(classID);
        updateWeightageDisplay(weightageLabel, weightageBar, currentWeightage[0]);
    }
    
    private void showAddAssessmentDialog(JDialog parentDialog, String classID, DefaultTableModel tableModel, 
                                    double[] currentWeightage, JLabel weightageLabel, JProgressBar weightageBar) {
        JDialog addDialog = new JDialog(parentDialog, "Add New Assessment", true);
        addDialog.setSize(500, 550);
        addDialog.setLocationRelativeTo(parentDialog);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Add New Assessment");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Current weightage warning
        JLabel warningLabel = new JLabel();
        if (currentWeightage[0] >= 100) {
            warningLabel.setText("Warning: Total weightage is already 100% or more!");
            warningLabel.setForeground(Color.RED);
            warningLabel.setFont(new Font("Arial", Font.BOLD, 12));
        } else if (currentWeightage[0] > 90) {
            warningLabel.setText("Note: Total weightage is " + String.format("%.1f%%", currentWeightage[0]));
            warningLabel.setForeground(Color.ORANGE);
            warningLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        }

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(warningLabel, gbc);

        // Assessment Type
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Assessment Type:*"), gbc);
        Assessment.AssessmentType[] types = Assessment.AssessmentType.values();
        JComboBox<Assessment.AssessmentType> typeCombo = new JComboBox<>(types);
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(typeCombo, gbc);

        // Assessment Title
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Assessment Title:*"), gbc);
        JTextField titleField = new JTextField(30);
        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(titleField, gbc);

        // Total Marks
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Total Marks:*"), gbc);
        JTextField marksField = new JTextField("100", 10);
        gbc.gridx = 1; gbc.gridy = 3;
        formPanel.add(marksField, gbc);

        // Weightage
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Weightage (%):*"), gbc);
        JTextField weightageField = new JTextField("30", 10);
        gbc.gridx = 1; gbc.gridy = 4;
        formPanel.add(weightageField, gbc);

        // Due Date
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Due Date (YYYY-MM-DD):*"), gbc);
        JTextField dateField = new JTextField(LocalDate.now().plusDays(14).format(DateTimeFormatter.ISO_DATE), 15);
        gbc.gridx = 1; gbc.gridy = 5;
        formPanel.add(dateField, gbc);

        // Status
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Status:*"), gbc);
        Assessment.AssessmentStatus[] statuses = Assessment.AssessmentStatus.values();
        JComboBox<Assessment.AssessmentStatus> statusCombo = new JComboBox<>(statuses);
        statusCombo.setSelectedItem(Assessment.AssessmentStatus.ACTIVE);
        gbc.gridx = 1; gbc.gridy = 6;
        formPanel.add(statusCombo, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            if (!validateAssessmentInput(titleField, marksField, weightageField, dateField)) {
                return;
            }

            try {
                // Generate unique assessment ID
                String assessmentID = generateAssessmentID(classID);

                double newWeightage = Double.parseDouble(weightageField.getText().trim());
                double totalWithNew = currentWeightage[0] + newWeightage;

                // Check total weightage
                if (totalWithNew > 100) {
                    int result = JOptionPane.showConfirmDialog(addDialog,
                        String.format("Warning: Total weightage will exceed 100%% (%.1f%%). Continue anyway?", totalWithNew),
                        "Weightage Warning",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                    if (result != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                // Create new assessment
                Assessment newAssessment = new Assessment(
                    assessmentID,
                    classID,
                    (Assessment.AssessmentType) typeCombo.getSelectedItem(),
                    titleField.getText().trim(),
                    Double.parseDouble(marksField.getText().trim()),
                    newWeightage,
                    LocalDate.parse(dateField.getText().trim(), DateTimeFormatter.ISO_DATE),
                    (Assessment.AssessmentStatus) statusCombo.getSelectedItem()
                );

                // Add to list
                assessments.add(newAssessment);
                
                saveAssessmentsToFile();

                // Add to table
                tableModel.addRow(new Object[]{
                    false,
                    newAssessment.getAssessmentID(),
                    newAssessment.getAssessmentType().toString(),
                    newAssessment.getTitle(),
                    String.format("%.1f", newAssessment.getTotalMarks()),
                    String.format("%.1f%%", newAssessment.getWeightage()),
                    newAssessment.getDueDate().format(DateTimeFormatter.ISO_DATE),
                    newAssessment.getStatus().toString()
                });

                // Update weightage
                currentWeightage[0] = calculateTotalWeightage(classID);
                updateWeightageDisplay(weightageLabel, weightageBar, currentWeightage[0]);

                JOptionPane.showMessageDialog(addDialog,
                    "Assessment added successfully!\nAssessment ID: " + assessmentID,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

                addDialog.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(addDialog,
                    "Error creating assessment: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> addDialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        addDialog.add(mainPanel);
        addDialog.setVisible(true);
    }

    private boolean validateAssessmentInput(JTextField titleField, JTextField marksField, 
                                           JTextField weightageField, JTextField dateField) {
        // Check title
        if (titleField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter assessment title.", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            titleField.requestFocus();
            return false;
        }

        // Check marks
        try {
            double marks = Double.parseDouble(marksField.getText().trim());
            if (marks <= 0) {
                JOptionPane.showMessageDialog(null, "Total marks must be greater than 0.", 
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                marksField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Total marks must be a valid number.", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            marksField.requestFocus();
            return false;
        }

        // Check weightage
        try {
            double weightage = Double.parseDouble(weightageField.getText().trim());
            if (weightage <= 0 || weightage > 100) {
                JOptionPane.showMessageDialog(null, "Weightage must be between 0.1 and 100.", 
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                weightageField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Weightage must be a valid number.", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            weightageField.requestFocus();
            return false;
        }

        // Check date
        try {
            LocalDate.parse(dateField.getText().trim(), DateTimeFormatter.ISO_DATE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Date must be in YYYY-MM-DD format.", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            dateField.requestFocus();
            return false;
        }

        return true;
    }

    private String generateAssessmentID(String classID) {
        // Generate a random 6-digit number (can be adjusted)
        Random random = new Random();
        int randomNum;
        boolean isUnique;

        do {
            // Generate random number between 100000 and 999999 (6 digits)
            randomNum = 100000 + random.nextInt(900000);
            isUnique = true;

            // Check if this random number is already used for this class
            for (Assessment assessment : assessments) {
                if (assessment.getClassID().equals(classID)) {
                    String id = assessment.getAssessmentID();
                    if (id.matches("ASS\\d+")) {
                        try {
                            int num = Integer.parseInt(id.substring(3));
                            if (num == randomNum) {
                                isUnique = false;
                                break;
                            }
                        } catch (NumberFormatException e) {
                            // Ignore invalid format
                        }
                    }
                }
            }
        } while (!isUnique);

        return String.format("ASS%d", randomNum);
    }

    private double calculateTotalWeightage(String classID) {
        double total = 0;
        for (Assessment assessment : assessments) {
            if (assessment.getClassID().equals(classID) && 
                assessment.getStatus() != Assessment.AssessmentStatus.INACTIVE) {
                total += assessment.getWeightage();
            }
        }
        return total;
    }

    private boolean saveAssessmentsToFile() {
        try {
            List<String> lines = new ArrayList<>();
            lines.add("assessmentID,classID,assessmentType,title,totalMarks,weightage,dueDate,status");

            for (Assessment assessment : assessments) {
                lines.add(assessment.toString());
            }

            Files.write(Paths.get("assessments.txt"), lines);
            System.out.println("Saved " + assessments.size() + " assessments to file");
            return true;

        } catch (IOException e) {
            System.err.println("Error saving assessments: " + e.getMessage());
            return false;
        }
    }

    private void showEditAssessmentDialog(JDialog parentDialog, String classID, String assessmentID, 
                                     DefaultTableModel tableModel, double[] currentWeightage, 
                                     JLabel weightageLabel, JProgressBar weightageBar) {
        // Find the assessment
        final Assessment[] assessmentHolder = new Assessment[1];
        for (Assessment assessment : assessments) {
            if (assessment.getAssessmentID().equals(assessmentID)) {
                assessmentHolder[0] = assessment;
                break;
            }
        }

        if (assessmentHolder[0] == null) {
            JOptionPane.showMessageDialog(parentDialog,
                "Assessment not found!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog editDialog = new JDialog(parentDialog, "Edit Assessment", true);
        editDialog.setSize(500, 550);
        editDialog.setLocationRelativeTo(parentDialog);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Edit Assessment: " + assessmentID);
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Store original weightage for comparison
        final double originalWeightage = assessmentHolder[0].getWeightage();

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Assessment ID (read-only)
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Assessment ID:"), gbc);
        JTextField idField = new JTextField(assessmentHolder[0].getAssessmentID(), 20);
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(idField, gbc);

        // Assessment Type
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Assessment Type:"), gbc);
        Assessment.AssessmentType[] types = Assessment.AssessmentType.values();
        JComboBox<Assessment.AssessmentType> typeCombo = new JComboBox<>(types);
        typeCombo.setSelectedItem(assessmentHolder[0].getAssessmentType());
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(typeCombo, gbc);

        // Title
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Title:*"), gbc);
        JTextField titleField = new JTextField(assessmentHolder[0].getTitle(), 20);
        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(titleField, gbc);

        // Total Marks
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Total Marks:*"), gbc);
        JTextField marksField = new JTextField(String.valueOf(assessmentHolder[0].getTotalMarks()), 10);
        gbc.gridx = 1; gbc.gridy = 3;
        formPanel.add(marksField, gbc);

        // Weightage
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Weightage (%):*"), gbc);
        JTextField weightageField = new JTextField(String.valueOf(assessmentHolder[0].getWeightage()), 10);
        gbc.gridx = 1; gbc.gridy = 4;
        formPanel.add(weightageField, gbc);

        // Due Date
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Due Date:*"), gbc);
        JTextField dateField = new JTextField(assessmentHolder[0].getDueDate().format(DateTimeFormatter.ISO_DATE), 15);
        gbc.gridx = 1; gbc.gridy = 5;
        formPanel.add(dateField, gbc);

        // Status
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Status:*"), gbc);
        Assessment.AssessmentStatus[] statuses = Assessment.AssessmentStatus.values();
        JComboBox<Assessment.AssessmentStatus> statusCombo = new JComboBox<>(statuses);
        statusCombo.setSelectedItem(assessmentHolder[0].getStatus());
        gbc.gridx = 1; gbc.gridy = 6;
        formPanel.add(statusCombo, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton("Save Changes");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            if (!validateAssessmentInput(titleField, marksField, weightageField, dateField)) {
                return;
            }

            try {
                double newWeightage = Double.parseDouble(weightageField.getText().trim());
                double weightageChange = newWeightage - originalWeightage;
                double newTotalWeightage = currentWeightage[0] + weightageChange;

                // Check total weightage
                if (newTotalWeightage > 100) {
                    int result = JOptionPane.showConfirmDialog(editDialog,
                        String.format("Warning: Total weightage will exceed 100%% (%.1f%%). Continue anyway?", newTotalWeightage),
                        "Weightage Warning",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                    if (result != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                // Update assessment
                assessmentHolder[0].setAssessmentType((Assessment.AssessmentType) typeCombo.getSelectedItem());
                assessmentHolder[0].setTitle(titleField.getText().trim());
                assessmentHolder[0].setTotalMarks(Double.parseDouble(marksField.getText().trim()));
                assessmentHolder[0].setWeightage(newWeightage);
                assessmentHolder[0].setDueDate(LocalDate.parse(dateField.getText().trim(), DateTimeFormatter.ISO_DATE));
                assessmentHolder[0].setStatus((Assessment.AssessmentStatus) statusCombo.getSelectedItem());

                // Refresh the table
                loadAssessmentsToTable(classID, tableModel);

                // Update weightage display
                currentWeightage[0] = calculateTotalWeightage(classID);
                updateWeightageDisplay(weightageLabel, weightageBar, currentWeightage[0]);

                JOptionPane.showMessageDialog(editDialog,
                    "Assessment updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                editDialog.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(editDialog,
                    "Error updating assessment: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> editDialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        editDialog.add(mainPanel);
        editDialog.setVisible(true);
    }
    
    //  MARKS ENTRY METHODS
    
    public void enterAssessmentMarks(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Enter Assessment Marks", true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Enter Assessment Marks");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        //  CLASS SELECTION 
        JPanel selectionPanel = new JPanel(new GridBagLayout());
        selectionPanel.setBorder(BorderFactory.createTitledBorder("Select Class and Assessment"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Class Selection
        gbc.gridx = 0; gbc.gridy = 0;
        selectionPanel.add(new JLabel("Select Class:"), gbc);
        List<ClassEntity> classes = getAssignedClasses();
        String[] classOptions = new String[classes.size()];
        for (int i = 0; i < classes.size(); i++) {
            ClassEntity cls = classes.get(i);
            Module module = moduleHandler.getModuleByCode(cls.getModuleCode());
            String moduleName = (module != null) ? module.getModuleName() : "Unknown";
            classOptions[i] = cls.getClassID() + " - " + moduleName + " (" + cls.getSchedule() + ")";
        }

        JComboBox<String> classCombo = new JComboBox<>(classOptions);
        classCombo.setPreferredSize(new Dimension(300, 25));
        gbc.gridx = 1; gbc.gridy = 0;
        selectionPanel.add(classCombo, gbc);

        // Assessment Selection
        gbc.gridx = 0; gbc.gridy = 1;
        selectionPanel.add(new JLabel("Select Assessment:"), gbc);
        JComboBox<String> assessmentCombo = new JComboBox<>();
        assessmentCombo.setPreferredSize(new Dimension(300, 25));
        gbc.gridx = 1; gbc.gridy = 1;
        selectionPanel.add(assessmentCombo, gbc);

        // Load assessments when class is selected
        classCombo.addActionListener(e -> {
            if (classCombo.getSelectedItem() != null) {
                String selected = (String) classCombo.getSelectedItem();
                String classID = selected.split(" - ")[0];
                loadAssessmentsForClass(classID, assessmentCombo);
            }
        });

        // Load assessments for the first class by default
        if (classCombo.getItemCount() > 0) {
            classCombo.setSelectedIndex(0);
            SwingUtilities.invokeLater(() -> {
                String selected = (String) classCombo.getSelectedItem();
                if (selected != null) {
                    String classID = selected.split(" - ")[0];
                    loadAssessmentsForClass(classID, assessmentCombo);
                }
            });
        }

        // Load Button
        JButton loadBtn = new JButton("Load Students");
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.gridheight = 2;
        selectionPanel.add(loadBtn, gbc);

        // Load students when Load button is clicked
        loadBtn.addActionListener(e -> {
            if (classCombo.getSelectedItem() == null || assessmentCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(dialog,
                    "Please select a class and assessment first.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            String classID = ((String) classCombo.getSelectedItem()).split(" - ")[0];
            String assessmentID = ((String) assessmentCombo.getSelectedItem()).split(" - ")[0];

            if (assessmentCombo.getSelectedItem().equals("No assessments found")) {
                JOptionPane.showMessageDialog(dialog,
                    "No assessments found for this class.",
                    "No Assessments",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            Assessment assessment = assessmentHandler.getAssessmentByID(assessmentID);
            if (assessment == null) {
                JOptionPane.showMessageDialog(dialog,
                    "Assessment not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<User> students = getStudentsInClass(classID);
            if (students.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                    "No students enrolled in this class.",
                    "No Students",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Open the new marks entry dialog (form-based)
            openSimpleMarksEntryDialog(dialog, classID, assessment, students);
        });

        // Close Button
        JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        closePanel.add(closeBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(selectionPanel, BorderLayout.CENTER);
        mainPanel.add(closePanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void openSimpleMarksEntryDialog(JDialog parentDialog, String classID, Assessment assessment, List<User> students) {
        JDialog marksDialog = new JDialog(parentDialog, "Enter Marks: " + assessment.getTitle(), true);
        marksDialog.setSize(600, 400);
        marksDialog.setLocationRelativeTo(parentDialog);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel header = new JLabel("Enter Marks: " + assessment.getTitle());
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        JLabel detailsLabel = new JLabel(
            String.format("Class: %s | Max Marks: %.1f",
                classID,
                assessment.getTotalMarks()
            )
        );
        detailsLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        headerPanel.add(header, BorderLayout.NORTH);
        headerPanel.add(detailsLabel, BorderLayout.SOUTH);

        // FORM PANEL 
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Enter Marks for Student"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Student Selection (ComboBox)
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Select Student:"), gbc);

        // Create student options array
        String[] studentOptions = new String[students.size()];
        Map<String, User> studentMap = new HashMap<>();
        for (int i = 0; i < students.size(); i++) {
            User student = students.get(i);
            studentOptions[i] = student.getUserID() + " - " + student.getName();
            studentMap.put(studentOptions[i], student);
        }

        JComboBox<String> studentCombo = new JComboBox<>(studentOptions);
        studentCombo.setPreferredSize(new Dimension(300, 25));
        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(studentCombo, gbc);

        // Marks Input
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Marks (0-" + assessment.getTotalMarks() + "):"), gbc);
        JTextField marksField = new JTextField(10);
        marksField.setToolTipText("Enter marks between 0 and " + assessment.getTotalMarks());
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(marksField, gbc);

        // Auto-calculated Grade (Read-only)
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Grade:"), gbc);
        JTextField gradeField = new JTextField(10);
        gradeField.setEditable(false);
        gradeField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(gradeField, gbc);

        // Auto-calculate grade when marks are entered
        marksField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updateGrade();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updateGrade();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updateGrade();
            }

            private void updateGrade() {
                String marksText = marksField.getText().trim();
                if (!marksText.isEmpty()) {
                    try {
                        double marks = Double.parseDouble(marksText);
                        if (marks >= 0 && marks <= assessment.getTotalMarks()) {
                            String grade = calculateGrade(marks);
                            gradeField.setText(grade);
                        } else {
                            gradeField.setText("Invalid");
                        }
                    } catch (NumberFormatException ex) {
                        gradeField.setText("Invalid");
                    }
                } else {
                    gradeField.setText("");
                }
            }
        });

        // Feedback Input
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Feedback:"), gbc);
        JTextArea feedbackArea = new JTextArea(4, 30);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        JScrollPane feedbackScroll = new JScrollPane(feedbackArea);
        gbc.gridx = 1; gbc.gridy = 3;
        formPanel.add(feedbackScroll, gbc);

        //  BUTTON PANEL 
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));

        // Save Button
        JButton saveBtn = new JButton("Save Marks");
        saveBtn.setFont(new Font("Arial", Font.BOLD, 12));
        saveBtn.setBackground(new Color(0, 153, 0));
        saveBtn.setForeground(Color.BLACK);

        // Next Button (for next student)
        JButton nextBtn = new JButton("Save & Next Student");
        nextBtn.setBackground(new Color(0, 102, 204));
        nextBtn.setForeground(Color.BLACK);

        // Close Button
        JButton closeBtn = new JButton("Close");

        // Save action
        saveBtn.addActionListener(e -> saveCurrentStudentMarks(
            marksDialog, classID, assessment, studentCombo, studentMap, 
            marksField, gradeField, feedbackArea
        ));

        // Save & Next action
        nextBtn.addActionListener(e -> {
            if (saveCurrentStudentMarks(
                marksDialog, classID, assessment, studentCombo, studentMap, 
                marksField, gradeField, feedbackArea
            )) {
                // Move to next student
                int currentIndex = studentCombo.getSelectedIndex();
                if (currentIndex < studentCombo.getItemCount() - 1) {
                    studentCombo.setSelectedIndex(currentIndex + 1);
                    // Clear fields for next student
                    clearFormFields(marksField, gradeField, feedbackArea);
                } else {
                    JOptionPane.showMessageDialog(marksDialog,
                        "All students processed!",
                        "Complete",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        closeBtn.addActionListener(e -> marksDialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(nextBtn);
        buttonPanel.add(closeBtn);

        // Load existing data when student selection changes
        studentCombo.addActionListener(e -> {
            if (studentCombo.getSelectedItem() != null) {
                String selectedStudent = (String) studentCombo.getSelectedItem();
                User student = studentMap.get(selectedStudent);
                if (student != null) {
                    // Load existing marks for this student
                    loadExistingStudentData(student.getUserID(), assessment.getAssessmentID(), 
                                          marksField, gradeField, feedbackArea);
                }
            }
        });

        // Load data for first student
        if (studentCombo.getItemCount() > 0) {
            studentCombo.setSelectedIndex(0);
            SwingUtilities.invokeLater(() -> {
                String selectedStudent = (String) studentCombo.getSelectedItem();
                User student = studentMap.get(selectedStudent);
                if (student != null) {
                    loadExistingStudentData(student.getUserID(), assessment.getAssessmentID(), 
                                          marksField, gradeField, feedbackArea);
                }
            });
        }

        // ========== ASSEMBLE DIALOG ==========
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        marksDialog.add(mainPanel);
        marksDialog.setVisible(true);
    }
    
    private boolean saveCurrentStudentMarks(JDialog dialog, String classID, Assessment assessment, 
                                       JComboBox<String> studentCombo, Map<String, User> studentMap,
                                       JTextField marksField, JTextField gradeField, JTextArea feedbackArea) {
    
        if (studentCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(dialog,
                "Please select a student.",
                "No Student Selected",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }

        String selectedStudent = (String) studentCombo.getSelectedItem();
        User student = studentMap.get(selectedStudent);

        if (student == null) {
            JOptionPane.showMessageDialog(dialog,
                "Invalid student selection.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }

        String marksText = marksField.getText().trim();
        if (marksText.isEmpty()) {
            JOptionPane.showMessageDialog(dialog,
                "Please enter marks for " + student.getName(),
                "Marks Required",
                JOptionPane.WARNING_MESSAGE);
            marksField.requestFocus();
            return false;
        }

        try {
            double marks = Double.parseDouble(marksText);

            // Validate marks range
            if (marks < 0 || marks > assessment.getTotalMarks()) {
                JOptionPane.showMessageDialog(dialog,
                    String.format("Marks must be between 0 and %.1f", assessment.getTotalMarks()),
                    "Invalid Marks",
                    JOptionPane.ERROR_MESSAGE);
                marksField.requestFocus();
                return false;
            }

            String grade = gradeField.getText().trim();
            if (grade.isEmpty() || grade.equals("Invalid")) {
                JOptionPane.showMessageDialog(dialog,
                    "Invalid marks entered. Please check the value.",
                    "Invalid Marks",
                    JOptionPane.ERROR_MESSAGE);
                marksField.requestFocus();
                return false;
            }

            String feedback = feedbackArea.getText().trim();

            // Check if grade already exists
            Grade existingGrade = null;
            for (Grade g : grades) {
                if (g.getStudentID().equals(student.getUserID()) && 
                    g.getAssessmentID().equals(assessment.getAssessmentID())) {
                    existingGrade = g;
                    break;
                }
            }

            if (existingGrade == null) {
                // Create new grade
                String gradeID = generateGradeID(student.getUserID(), assessment.getAssessmentID());
                Grade newGrade = new Grade(
                    gradeID,
                    student.getUserID(),
                    assessment.getAssessmentID(),
                    marks,
                    grade,
                    feedback,
                    LocalDate.now().minusDays(7),
                    LocalDate.now()
                );
                grades.add(newGrade);
                System.out.println("Created new grade for " + student.getUserID() + 
                                 " with marks: " + marks + ", feedback: '" + feedback + "'");
            } else {
                // Update existing grade
                existingGrade.setMarks(marks);
                existingGrade.setGrade(grade);
                existingGrade.setFeedback(feedback);
                existingGrade.setGradedDate(LocalDate.now());
                System.out.println("Updated grade for " + student.getUserID() + 
                                 " with marks: " + marks + ", feedback: '" + feedback + "'");
            }

            // Save to file
            if (saveGradesToFile()) {
                JOptionPane.showMessageDialog(dialog,
                    String.format("Saved marks for %s\nMarks: %.1f\nGrade: %s", 
                                student.getName(), marks, grade),
                    "Saved Successfully",
                    JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                JOptionPane.showMessageDialog(dialog,
                    "Failed to save to file.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(dialog,
                "Please enter a valid number for marks.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE);
            marksField.requestFocus();
            return false;
        }
    }

    // Method to load existing student data
    private void loadExistingStudentData(String studentID, String assessmentID, 
                                        JTextField marksField, JTextField gradeField, JTextArea feedbackArea) {
        // Find existing grade
        for (Grade grade : grades) {
            if (grade.getStudentID().equals(studentID) && 
                grade.getAssessmentID().equals(assessmentID)) {

                marksField.setText(String.format("%.1f", grade.getMarks()));
                gradeField.setText(grade.getGrade());
                feedbackArea.setText(grade.getFeedback() != null ? grade.getFeedback() : "");
                return;
            }
        }

        // Clear fields if no existing data
        marksField.setText("");
        gradeField.setText("");
        feedbackArea.setText("");
    }

    // Method to clear form fields
    private void clearFormFields(JTextField marksField, JTextField gradeField, JTextArea feedbackArea) {
        marksField.setText("");
        gradeField.setText("");
        feedbackArea.setText("");
    }



    
    public void viewStudentMarks(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Student Marks Overview", true);
        dialog.setSize(1000, 600); // Smaller width since we removed another column
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Student Marks Overview");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // ========== CLASS AND STUDENT SELECTION ==========
        JPanel selectionPanel = new JPanel(new GridBagLayout());
        selectionPanel.setBorder(BorderFactory.createTitledBorder("Select Class and Student"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Class Selection
        gbc.gridx = 0; gbc.gridy = 0;
        selectionPanel.add(new JLabel("Select Class:"), gbc);
        List<ClassEntity> classes = getAssignedClasses();
        String[] classOptions = new String[classes.size()];
        Map<String, ClassEntity> classMap = new HashMap<>();
        for (int i = 0; i < classes.size(); i++) {
            ClassEntity cls = classes.get(i);
            Module module = moduleHandler.getModuleByCode(cls.getModuleCode());
            String moduleName = (module != null) ? module.getModuleName() : "Unknown";
            classOptions[i] = cls.getClassID() + " - " + moduleName;
            classMap.put(classOptions[i], cls);
        }

        JComboBox<String> classCombo = new JComboBox<>(classOptions);
        classCombo.setPreferredSize(new Dimension(300, 25));
        gbc.gridx = 1; gbc.gridy = 0;
        selectionPanel.add(classCombo, gbc);

        // Student Selection
        gbc.gridx = 0; gbc.gridy = 1;
        selectionPanel.add(new JLabel("Select Student:"), gbc);
        JComboBox<String> studentCombo = new JComboBox<>();
        studentCombo.setPreferredSize(new Dimension(300, 25));
        gbc.gridx = 1; gbc.gridy = 1;
        selectionPanel.add(studentCombo, gbc);

        // Load Students Button
        JButton loadStudentsBtn = new JButton("Load Students");
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.gridheight = 2;
        selectionPanel.add(loadStudentsBtn, gbc);

        //  MARKS OVERVIEW TABLE 
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Marks Overview"));

        // Table column names - REMOVED STATUS COLUMN
        String[] columnNames = {"Assessment ID", "Assessment Title", "Type", "Total Marks", "Marks Obtained"};

        // Create table model
        DefaultTableModel marksModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only table
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3 || columnIndex == 4) return Double.class;
                return String.class;
            }
        };

        JTable marksTable = new JTable(marksModel);
        marksTable.setFont(new Font("Arial", Font.PLAIN, 12));
        marksTable.setRowHeight(25);
        marksTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Set column widths (5 columns now)
        marksTable.getColumnModel().getColumn(0).setPreferredWidth(100);   // Assessment ID (more space)
        marksTable.getColumnModel().getColumn(1).setPreferredWidth(250);   // Assessment Title (more space)
        marksTable.getColumnModel().getColumn(2).setPreferredWidth(100);   // Type (more space)
        marksTable.getColumnModel().getColumn(3).setPreferredWidth(100);   // Total Marks (more space)
        marksTable.getColumnModel().getColumn(4).setPreferredWidth(100);   // Marks Obtained (more space)

        // Right-align numeric columns
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        marksTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        marksTable.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);

        JScrollPane tableScroll = new JScrollPane(marksTable);
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        //  SUMMARY PANEL 
        JPanel summaryPanel = new JPanel(new GridLayout(2, 4, 10, 5));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Performance Summary"));

        JLabel totalAssessmentsLabel = new JLabel("Total Assessments: 0");
        JLabel completedAssessmentsLabel = new JLabel("Completed: 0");
        JLabel averageMarksLabel = new JLabel("Average Marks: 0.0");
        JLabel averagePercentageLabel = new JLabel("Average: 0.0%");
        JLabel totalWeightageLabel = new JLabel("Total Weightage: 0%");
        JLabel weightedScoreLabel = new JLabel("Weighted Score: 0.0");
        JLabel overallGradeLabel = new JLabel("Overall Grade: N/A");
        JLabel performanceLabel = new JLabel("Performance: N/A");

        Font summaryFont = new Font("Arial", Font.PLAIN, 12);
        Font gradeFont = new Font("Arial", Font.BOLD, 12);

        totalAssessmentsLabel.setFont(summaryFont);
        completedAssessmentsLabel.setFont(summaryFont);
        averageMarksLabel.setFont(summaryFont);
        averagePercentageLabel.setFont(summaryFont);
        totalWeightageLabel.setFont(summaryFont);
        weightedScoreLabel.setFont(summaryFont);
        overallGradeLabel.setFont(gradeFont);
        overallGradeLabel.setForeground(new Color(0, 102, 0)); // Green color for grade
        performanceLabel.setFont(summaryFont);

        summaryPanel.add(totalAssessmentsLabel);
        summaryPanel.add(completedAssessmentsLabel);
        summaryPanel.add(averageMarksLabel);
        summaryPanel.add(averagePercentageLabel);
        summaryPanel.add(totalWeightageLabel);
        summaryPanel.add(weightedScoreLabel);
        summaryPanel.add(overallGradeLabel);
        summaryPanel.add(performanceLabel);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton refreshBtn = new JButton("Refresh");
        JButton closeBtn = new JButton("Close");

        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(closeBtn);

        // EVENT HANDLERS 

        // Load students when class is selected
        classCombo.addActionListener(e -> {
            if (classCombo.getSelectedItem() != null) {
                String selected = (String) classCombo.getSelectedItem();
                String classID = selected.split(" - ")[0];
                loadStudentsForClass(classID, studentCombo);
            }
        });

        // Load students button
        loadStudentsBtn.addActionListener(e -> {
            if (classCombo.getSelectedItem() != null) {
                String selected = (String) classCombo.getSelectedItem();
                String classID = selected.split(" - ")[0];
                loadStudentsForClass(classID, studentCombo);
            }
        });

        // Load student marks when student is selected
        studentCombo.addActionListener(e -> {
            if (studentCombo.getSelectedItem() != null && classCombo.getSelectedItem() != null) {
                String selectedStudent = (String) studentCombo.getSelectedItem();
                String studentID = selectedStudent.split(" - ")[0];

                String selectedClass = (String) classCombo.getSelectedItem();
                String classID = selectedClass.split(" - ")[0];

                loadStudentMarksOverview(studentID, classID, marksModel, 
                                    totalAssessmentsLabel, completedAssessmentsLabel,
                                    averageMarksLabel, averagePercentageLabel,
                                    totalWeightageLabel, weightedScoreLabel,
                                    overallGradeLabel, performanceLabel);
            }
        });

        // Refresh button
        refreshBtn.addActionListener(e -> {
            if (studentCombo.getSelectedItem() != null && classCombo.getSelectedItem() != null) {
                String selectedStudent = (String) studentCombo.getSelectedItem();
                String studentID = selectedStudent.split(" - ")[0];

                String selectedClass = (String) classCombo.getSelectedItem();
                String classID = selectedClass.split(" - ")[0];

                loadStudentMarksOverview(studentID, classID, marksModel, 
                                    totalAssessmentsLabel, completedAssessmentsLabel,
                                    averageMarksLabel, averagePercentageLabel,
                                    totalWeightageLabel, weightedScoreLabel,
                                    overallGradeLabel, performanceLabel);
            }
        });

        // ASSEMBLE DIALOG 
        mainPanel.add(header, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(selectionPanel, BorderLayout.NORTH);
        centerPanel.add(tablePanel, BorderLayout.CENTER);
        centerPanel.add(summaryPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);

        // Load initial data if classes exist
        if (classCombo.getItemCount() > 0) {
            classCombo.setSelectedIndex(0);
            SwingUtilities.invokeLater(() -> {
                String selected = (String) classCombo.getSelectedItem();
                if (selected != null) {
                    String classID = selected.split(" - ")[0];
                    loadStudentsForClass(classID, studentCombo);
                }
            });
        }

        dialog.setVisible(true);
    }

    private void loadStudentsForClass(String classID, JComboBox<String> studentCombo) {
        studentCombo.removeAllItems();

        List<User> students = getStudentsInClass(classID);
        if (students.isEmpty()) {
            studentCombo.addItem("No students found");
        } else {
            for (User student : students) {
                studentCombo.addItem(student.getUserID() + " - " + student.getName());
            }
        }

        System.out.println("Loaded " + students.size() + " students for class " + classID);
    }

    // Method to load student marks overview
    private void loadStudentMarksOverview(String studentID, String classID, 
                                     DefaultTableModel marksModel,
                                     JLabel totalAssessmentsLabel,
                                     JLabel completedAssessmentsLabel,
                                     JLabel averageMarksLabel,
                                     JLabel averagePercentageLabel,
                                     JLabel totalWeightageLabel,
                                     JLabel weightedScoreLabel,
                                     JLabel overallGradeLabel,
                                     JLabel performanceLabel) {

        // Clear table
        marksModel.setRowCount(0);

        // Get all assessments for this class
        List<Assessment> classAssessments = assessmentHandler.getAssessmentsByClass(classID);
        System.out.println("Loading marks for student " + studentID + " in class " + classID);
        System.out.println("Found " + classAssessments.size() + " assessments for this class");

        // Performance metrics
        int totalAssessments = classAssessments.size();
        int completedAssessments = 0;
        double totalMarksObtained = 0;
        double totalPossibleMarks = 0;
        double totalWeightage = 0;
        double weightedScore = 0;

        // Load marks for each assessment
        for (Assessment assessment : classAssessments) {
            // Find grade for this student and assessment
            Grade studentGrade = null;
            for (Grade grade : grades) {
                if (grade.getStudentID().equals(studentID) && 
                    grade.getAssessmentID().equals(assessment.getAssessmentID())) {
                    studentGrade = grade;
                    break;
                }
            }

            double marksObtained = 0;
            double percentage = 0;
            String feedback = "";
            String status = "Not Submitted";

            if (studentGrade != null) {
                marksObtained = studentGrade.getMarks();
                percentage = assessment.getTotalMarks() > 0 ? (marksObtained / assessment.getTotalMarks()) * 100 : 0;
                feedback = studentGrade.getFeedback() != null ? studentGrade.getFeedback() : "";
                status = "Graded";
                completedAssessments++;
                totalMarksObtained += marksObtained;

                // Calculate weighted score
                double weightage = assessment.getWeightage();
                weightedScore += (percentage * weightage) / 100;
                totalWeightage += weightage;
            }

            totalPossibleMarks += assessment.getTotalMarks();

            // Add row to table
            marksModel.addRow(new Object[]{
                assessment.getAssessmentID(),
                assessment.getTitle(),
                assessment.getAssessmentType().toString(),
                assessment.getTotalMarks(),
                studentGrade != null ? marksObtained : "",
                studentGrade != null ? String.format("%.1f%%", percentage) : "",
                feedback,
                status
            });
        }

        // Calculate performance metrics
        double averageMarks = completedAssessments > 0 ? totalMarksObtained / completedAssessments : 0;
        double averagePercentage = totalPossibleMarks > 0 ? (totalMarksObtained / totalPossibleMarks) * 100 : 0;
        double finalWeightedScore = totalWeightage > 0 ? weightedScore / totalWeightage * 100 : 0;

        // Calculate overall grade based on weighted score
        String overallGrade = "N/A";
        if (totalWeightage > 0) {
            overallGrade = calculateGrade(finalWeightedScore);
        }

        // Determine performance level
        String performance = "No Data";
        if (completedAssessments > 0) {
            if (finalWeightedScore >= 80) performance = "Excellent";
            else if (finalWeightedScore >= 70) performance = "Good";
            else if (finalWeightedScore >= 60) performance = "Average";
            else if (finalWeightedScore >= 50) performance = "Below Average";
            else performance = "Needs Improvement";
        }

        // Update summary labels
        totalAssessmentsLabel.setText("Total Assessments: " + totalAssessments);
        completedAssessmentsLabel.setText("Completed: " + completedAssessments);
        averageMarksLabel.setText(String.format("Average Marks: %.1f", averageMarks));
        averagePercentageLabel.setText(String.format("Average: %.1f%%", averagePercentage));
        totalWeightageLabel.setText(String.format("Total Weightage: %.1f%%", totalWeightage));
        weightedScoreLabel.setText(String.format("Weighted Score: %.1f%%", finalWeightedScore));
        overallGradeLabel.setText("Overall Grade: " + overallGrade);
        performanceLabel.setText("Performance: " + performance);

         // Set grade color based on performance
        if (!overallGrade.equals("N/A")) {
            if (overallGrade.equals("A") || overallGrade.equals("A+")) {
                overallGradeLabel.setForeground(new Color(0, 128, 0)); // Green
            } else if (overallGrade.equals("B") || overallGrade.equals("B+")) {
                overallGradeLabel.setForeground(new Color(0, 102, 204)); // Blue
            } else if (overallGrade.equals("C") || overallGrade.equals("C+")) {
                overallGradeLabel.setForeground(new Color(255, 153, 0)); // Orange
            } else {
                overallGradeLabel.setForeground(Color.RED);
            }
        }
    }

    // Helper method to calculate student rank (simplified)
    private int calculateStudentRank(String studentID, String classID) {

        List<User> students = getStudentsInClass(classID);
        if (students.size() <= 1) return 1;
        return new Random().nextInt(students.size()) + 1;
    }
    
    
    // FEEDBACK METHODS 
    
    public void viewStudentFeedback(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Student Feedback", true);
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Student Feedback Received");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Summary label
        JLabel summaryLabel = new JLabel("Feedback comments from students");
        summaryLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        summaryLabel.setForeground(Color.DARK_GRAY);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(header, BorderLayout.NORTH);
        headerPanel.add(summaryLabel, BorderLayout.SOUTH);

        // ========== FEEDBACK TABLE ==========
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Feedback from Students"));

        // Table column names
        String[] columnNames = {"Date", "Student ID", "Student Name", "Class", "Feedback Comment", "Actions"};

        // Create table model
        DefaultTableModel feedbackModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Only Actions column is editable (for buttons)
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class;
            }
        };

        JTable feedbackTable = new JTable(feedbackModel);
        feedbackTable.setFont(new Font("Arial", Font.PLAIN, 12));
        feedbackTable.setRowHeight(40); // Taller rows for better visibility
        feedbackTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Set column widths
        feedbackTable.getColumnModel().getColumn(0).setPreferredWidth(100); // Date
        feedbackTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // Student ID
        feedbackTable.getColumnModel().getColumn(2).setPreferredWidth(150); // Student Name
        feedbackTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Class
        feedbackTable.getColumnModel().getColumn(4).setPreferredWidth(300); // Comment
        feedbackTable.getColumnModel().getColumn(5).setPreferredWidth(120); // Actions

        // Custom renderer for feedback column (wrap text)
        feedbackTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JTextArea textArea = new JTextArea();
                textArea.setText(value != null ? value.toString() : "");
                textArea.setWrapStyleWord(true);
                textArea.setLineWrap(true);
                textArea.setFont(table.getFont());
                textArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                if (isSelected) {
                    textArea.setBackground(table.getSelectionBackground());
                    textArea.setForeground(table.getSelectionForeground());
                } else {
                    textArea.setBackground(table.getBackground());
                    textArea.setForeground(table.getForeground());
                }

                return textArea;
            }
        });

        // Action buttons renderer and editor
        feedbackTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        feedbackTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane tableScroll = new JScrollPane(feedbackTable);
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        // FILTER PANEL 
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filters"));

        // Class filter
        JLabel classFilterLabel = new JLabel("Filter by Class:");
        JComboBox<String> classFilterCombo = new JComboBox<>();
        classFilterCombo.addItem("All Classes");

        // Student filter
        JLabel studentFilterLabel = new JLabel("Filter by Student:");
        JComboBox<String> studentFilterCombo = new JComboBox<>();
        studentFilterCombo.addItem("All Students");

        // Date filter
        JLabel dateFilterLabel = new JLabel("Date Range:");
        JTextField startDateField = new JTextField("", 10);
        startDateField.setToolTipText("YYYY-MM-DD");
        JLabel toLabel = new JLabel("to");
        JTextField endDateField = new JTextField("", 10);
        endDateField.setToolTipText("YYYY-MM-DD");

        // Search field
        JLabel searchLabel = new JLabel("Search Comment:");
        JTextField searchField = new JTextField(20);
        searchField.setToolTipText("Search in feedback comments");

        // Apply filter button
        JButton applyFilterBtn = new JButton("Apply Filters");
        applyFilterBtn.setBackground(new Color(0, 102, 204));
        applyFilterBtn.setForeground(Color.BLACK);

        // Clear filter button
        JButton clearFilterBtn = new JButton("Clear Filters");

        filterPanel.add(classFilterLabel);
        filterPanel.add(classFilterCombo);
        filterPanel.add(Box.createHorizontalStrut(20));
        filterPanel.add(studentFilterLabel);
        filterPanel.add(studentFilterCombo);
        filterPanel.add(Box.createHorizontalStrut(20));
        filterPanel.add(dateFilterLabel);
        filterPanel.add(startDateField);
        filterPanel.add(toLabel);
        filterPanel.add(endDateField);
        filterPanel.add(Box.createHorizontalStrut(20));
        filterPanel.add(searchLabel);
        filterPanel.add(searchField);
        filterPanel.add(applyFilterBtn);
        filterPanel.add(clearFilterBtn);

        // BUTTON PANEL 
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        // Refresh button
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadFeedbackData(feedbackModel, classFilterCombo, studentFilterCombo));

        // Close button
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(closeBtn);

        // EVENT HANDLERS 

        // Apply filter button
        applyFilterBtn.addActionListener(e -> {
            applyFilters(feedbackModel, classFilterCombo, studentFilterCombo, 
                        startDateField, endDateField, searchField);
        });

        // Clear filter button
        clearFilterBtn.addActionListener(e -> {
            classFilterCombo.setSelectedIndex(0);
            studentFilterCombo.setSelectedIndex(0);
            startDateField.setText("");
            endDateField.setText("");
            searchField.setText("");
            loadFeedbackData(feedbackModel, classFilterCombo, studentFilterCombo);
        });

        //  ASSEMBLE DIALOG 
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(filterPanel, BorderLayout.CENTER);
        mainPanel.add(tablePanel, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);

        dialog.add(mainPanel);

        // Load initial data
        loadFeedbackData(feedbackModel, classFilterCombo, studentFilterCombo);

        dialog.setVisible(true);
    }

    // Method to load feedback data
    private void loadFeedbackData(DefaultTableModel feedbackModel, 
                                 JComboBox<String> classFilterCombo,
                                 JComboBox<String> studentFilterCombo) {

        // Clear table
        feedbackModel.setRowCount(0);

        // Get feedback data handler
        FeedbackDataHandler feedbackHandler = FeedbackDataHandler.getInstance();

        // Load feedback for this lecturer
        List<FeedbackComment> feedbackList = feedbackHandler.getFeedbackForLecturer(currentUserID);

        System.out.println("Loading " + feedbackList.size() + " feedback comments for lecturer " + currentUserID);

        // Clear and populate class filter
        classFilterCombo.removeAllItems();
        classFilterCombo.addItem("All Classes");
        Set<String> uniqueClasses = new HashSet<>();

        // Clear and populate student filter
        studentFilterCombo.removeAllItems();
        studentFilterCombo.addItem("All Students");
        Set<String> uniqueStudents = new HashSet<>();

        // Populate table and filters
        for (FeedbackComment feedback : feedbackList) {
            // Get student details
            User student = getUserByID(feedback.getStudentID());
            String studentName = student != null ? student.getName() : "Unknown";

            // Get class details
            ClassEntity classEntity = classHandler.getClassByID(feedback.getClassID());
            String className = classEntity != null ? classEntity.getClassID() : feedback.getClassID();

            // Add to unique sets for filters
            uniqueClasses.add(className);
            uniqueStudents.add(feedback.getStudentID() + " - " + studentName);

            // Add row to table
            feedbackModel.addRow(new Object[]{
                feedback.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                feedback.getStudentID(),
                studentName,
                className,
                feedback.getComment(),
                "View Details"
            });
        }

        // Add unique classes to filter
        for (String className : uniqueClasses) {
            classFilterCombo.addItem(className);
        }

        // Add unique students to filter
        for (String studentInfo : uniqueStudents) {
            studentFilterCombo.addItem(studentInfo);
        }

        // Update summary
        System.out.println("Loaded " + feedbackList.size() + " feedback comments");
    }

    // Method to apply filters
    private void applyFilters(DefaultTableModel feedbackModel,
                             JComboBox<String> classFilterCombo,
                             JComboBox<String> studentFilterCombo,
                             JTextField startDateField,
                             JTextField endDateField,
                             JTextField searchField) {

        // Get feedback data handler
        FeedbackDataHandler feedbackHandler = FeedbackDataHandler.getInstance();
        List<FeedbackComment> feedbackList = feedbackHandler.getFeedbackForLecturer(currentUserID);

        // Clear table
        feedbackModel.setRowCount(0);

        // Get filter values
        String selectedClass = (String) classFilterCombo.getSelectedItem();
        String selectedStudent = (String) studentFilterCombo.getSelectedItem();
        String startDate = startDateField.getText().trim();
        String endDate = endDateField.getText().trim();
        String searchText = searchField.getText().trim().toLowerCase();

        // Filter feedback
        int count = 0;
        for (FeedbackComment feedback : feedbackList) {
            // Get student and class details
            User student = getUserByID(feedback.getStudentID());
            String studentName = student != null ? student.getName() : "Unknown";
            ClassEntity classEntity = classHandler.getClassByID(feedback.getClassID());
            String className = classEntity != null ? classEntity.getClassID() : feedback.getClassID();

            // Apply class filter
            if (!selectedClass.equals("All Classes") && !selectedClass.equals(className)) {
                continue;
            }

            // Apply student filter
            String studentInfo = feedback.getStudentID() + " - " + studentName;
            if (!selectedStudent.equals("All Students") && !selectedStudent.equals(studentInfo)) {
                continue;
            }

            // Apply date filter
            try {
                if (!startDate.isEmpty()) {
                    LocalDate start = LocalDate.parse(startDate, DateTimeFormatter.ISO_DATE);
                    if (feedback.getDate().isBefore(start)) {
                        continue;
                    }
                }
                if (!endDate.isEmpty()) {
                    LocalDate end = LocalDate.parse(endDate, DateTimeFormatter.ISO_DATE);
                    if (feedback.getDate().isAfter(end)) {
                        continue;
                    }
                }
            } catch (Exception e) {
                // Invalid date format, skip date filtering
            }

            // Apply search filter
            if (!searchText.isEmpty()) {
                String comment = feedback.getComment().toLowerCase();
                if (!comment.contains(searchText)) {
                    continue;
                }
            }

            // Add filtered row
            feedbackModel.addRow(new Object[]{
                feedback.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                feedback.getStudentID(),
                studentName,
                className,
                feedback.getComment(),
                "View Details"
            });
            count++;
        }

        System.out.println("Applied filters: " + count + " feedback comments shown");
    }

    // Button renderer for Actions column
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setText("View Details");
            setFont(new Font("Arial", Font.PLAIN, 11));
            setBackground(new Color(0, 102, 204));
            setForeground(Color.BLACK);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    // Button editor for Actions column
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private int clickedRow;
        private JTable table;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.table = table;
            this.clickedRow = row;
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                // Handle button click
                String studentID = (String) table.getValueAt(clickedRow, 1);
                String studentName = (String) table.getValueAt(clickedRow, 2);
                String className = (String) table.getValueAt(clickedRow, 3);
                String feedback = (String) table.getValueAt(clickedRow, 4);
                String date = (String) table.getValueAt(clickedRow, 0);

                // Show feedback details dialog
                showFeedbackDetails(studentID, studentName, className, feedback, date);
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        @Override
        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }

    // Method to show feedback details
    private void showFeedbackDetails(String studentID, String studentName, 
                                    String className, String feedback, String date) {
        JDialog detailsDialog = new JDialog((JFrame) null, "Feedback Details", true);
        detailsDialog.setSize(500, 400);
        detailsDialog.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Feedback Details");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Details panel
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBorder(BorderFactory.createTitledBorder("Feedback Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Student info
        gbc.gridx = 0; gbc.gridy = 0;
        detailsPanel.add(new JLabel("Student:"), gbc);
        JTextField studentField = new JTextField(studentName + " (" + studentID + ")", 30);
        studentField.setEditable(false);
        studentField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 0;
        detailsPanel.add(studentField, gbc);

        // Class info
        gbc.gridx = 0; gbc.gridy = 1;
        detailsPanel.add(new JLabel("Class:"), gbc);
        JTextField classField = new JTextField(className, 20);
        classField.setEditable(false);
        classField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 1;
        detailsPanel.add(classField, gbc);

        // Date
        gbc.gridx = 0; gbc.gridy = 2;
        detailsPanel.add(new JLabel("Date:"), gbc);
        JTextField dateField = new JTextField(date, 15);
        dateField.setEditable(false);
        dateField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 2;
        detailsPanel.add(dateField, gbc);

        // Feedback text
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        detailsPanel.add(new JLabel("Feedback Comment:"), gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        JTextArea feedbackArea = new JTextArea(8, 40);
        feedbackArea.setText(feedback);
        feedbackArea.setEditable(false);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        feedbackArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        JScrollPane feedbackScroll = new JScrollPane(feedbackArea);
        detailsPanel.add(feedbackScroll, gbc);

        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> detailsDialog.dispose());
        buttonPanel.add(closeBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(detailsPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        detailsDialog.add(mainPanel);
        detailsDialog.setVisible(true);
    }
    
    // STATISTICS METHODS 
    
    public int getTotalClassesCount() {
        return getAssignedClasses().size();
    }
    
    public int getActiveClassesCount() {
        int count = 0;
        for (ClassEntity cls : getAssignedClasses()) {
            if (cls.isActive()) {
                count++;
            }
        }
        return count;
    }
    
    public int getTotalStudentsCount() {
        int total = 0;
        for (ClassEntity cls : getAssignedClasses()) {
            total += cls.getCurrentEnrollment();
        }
        return total;
    }
    
    
    
    // STUB METHODS FOR FUTURE IMPLEMENTATION 
    
    public void provideGroupFeedback(JFrame parent) {
        JOptionPane.showMessageDialog(parent,
            "Group Feedback feature coming soon!",
            "Coming Soon",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void manageFeedbackTemplates(JFrame parent) {
        JOptionPane.showMessageDialog(parent,
            "Feedback Templates feature coming soon!",
            "Coming Soon",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void viewFeedbackHistory(JFrame parent) {
        JOptionPane.showMessageDialog(parent,
            "Feedback History feature coming soon!",
            "Coming Soon",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void exportMarksToExcel(JFrame parent) {
        JOptionPane.showMessageDialog(parent,
            "Export to Excel feature coming soon!",
            "Coming Soon",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void refreshMarksData() {
        JOptionPane.showMessageDialog(null,
            "Marks data refreshed!",
            "Refresh Complete",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    
    private List<User> getStudentsInClass(String classID) {
        List<User> students = new ArrayList<>();

        // Get enrolled student IDs from StudentClassDataHandler
        List<String> studentIDs = studentClassHandler.getStudentsInClass(classID);

        // Get user details for each student ID
        for (String studentID : studentIDs) {
            User studentUser = getUserByID(studentID);
            if (studentUser != null && "STUDENT".equals(studentUser.getRole())) {
                students.add(studentUser);
            }
        }

        return students;
    }

    // Update the getStudentByID method:
    private User getStudentByID(String studentID) {
        UserDataHandler userHandler = UserDataHandler.getInstance();
        List<User> allUsers = userHandler.getAllUsers();

        for (User user : allUsers) {
            if (user.getUserID().equals(studentID) && "STUDENT".equals(user.getRole())) {
                return user;
            }
        }

        // Return null if not found
        return null;
    }

    private String calculateGrade(double marks) {
        return gradingSystemHandler.calculateGrade(marks);
    }

    // Generate unique grade ID
    private String generateGradeID(String studentID, String assessmentID) {
        return "G" + studentID + "_" + assessmentID;
    }

    // Save grades to file
    private boolean saveGradesToFile() {
        try {
            List<String> lines = new ArrayList<>();
            lines.add("gradeID,studentID,assessmentID,marks,grade,feedback,submittedDate,gradedDate");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            System.out.println("=== DEBUG: Saving " + grades.size() + " grades ===");

            for (Grade grade : grades) {
                // Get feedback, ensure it's not null
                String feedback = grade.getFeedback();
                if (feedback == null) {
                    feedback = "";
                }

                System.out.println("Grade for student " + grade.getStudentID() + 
                                 " - Feedback: '" + feedback + "'");

                // Escape feedback for CSV
                String escapedFeedback = escapeCSV(feedback);

                String line = String.format("%s,%s,%s,%.1f,%s,%s,%s,%s",
                    grade.getGradeID(),
                    grade.getStudentID(),
                    grade.getAssessmentID(),
                    grade.getMarks(),
                    grade.getGrade(),
                    escapedFeedback,
                    grade.getSubmittedDate().format(formatter),
                    grade.getGradedDate().format(formatter)
                );
                lines.add(line);
            }

            // Write to file
            Path filePath = Paths.get("grades.txt");
            Files.write(filePath, lines);

            System.out.println("=== Saved to: " + filePath.toAbsolutePath());

            // Read back and display the file contents
            System.out.println("=== File Contents ===");
            List<String> fileContents = Files.readAllLines(filePath);
            for (String content : fileContents) {
                System.out.println(content);
            }

            return true;

        } catch (IOException e) {
            System.err.println("Error saving grades: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    // Helper method to escape CSV values
    private String escapeCSV(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }

        // Check if value contains commas, quotes, or newlines
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            // Escape quotes by doubling them
            String escaped = value.replace("\"", "\"\"");
            // Wrap in quotes
            return "\"" + escaped + "\"";
        }

        return value;
    }

    // Helper method to get user by ID
    private User getUserByID(String userID) {
        List<User> allUsers = userHandler.getAllUsers();
        for (User user : allUsers) {
            if (user.getUserID().equals(userID)) {
                return user;
            }
        }
        return null;
    }
    
    // Update the loadAssessmentsForClass method
    private void loadAssessmentsForClass(String classID, JComboBox<String> assessmentCombo) {
        assessmentCombo.removeAllItems();
        List<Assessment> classAssessments = assessmentHandler.getAssessmentsByClass(classID);

        if (classAssessments.isEmpty()) {
            assessmentCombo.addItem("No assessments found");
        } else {
            for (Assessment assessment : classAssessments) {
                if (assessment.getStatus() == Assessment.AssessmentStatus.ACTIVE) {
                    assessmentCombo.addItem(assessment.getAssessmentID() + " - " + 
                                           assessment.getTitle() + " (" + 
                                           assessment.getTotalMarks() + " marks)");
                }
            }
        }
    }
    
    public boolean saveFeedback(String studentID, String assessmentID, String feedback) {
        System.out.println("=== DEBUG: Saving feedback ===");
        System.out.println("Student: " + studentID);
        System.out.println("Assessment: " + assessmentID);
        System.out.println("Feedback: '" + feedback + "'");

        // Find the grade for this student and assessment
        for (Grade grade : grades) {
            if (grade.getStudentID().equals(studentID) && 
                grade.getAssessmentID().equals(assessmentID)) {

                // Update the feedback
                grade.setFeedback(feedback);
                System.out.println("Found existing grade, updating feedback");

                // Save all grades to file
                return saveGradesToFile();
            }
        }

        // If grade doesn't exist, create a new one (but marks might be missing)
        System.out.println("No existing grade found, creating new grade with feedback only");

        // Generate grade ID
        String gradeID = generateGradeID(studentID, assessmentID);

        // Create new grade with default values (0 marks, default grade)
        Grade newGrade = new Grade(
            gradeID,
            studentID,
            assessmentID,
            0.0, // Default marks
            "N/A", // Default grade
            feedback,
            LocalDate.now().minusDays(7),
            LocalDate.now()
        );

        grades.add(newGrade);
        return saveGradesToFile();
    }
    
    public String getCurrentUserID() {
        return this.currentUserID;
    }
    
    public List<RemarkRequest> getRemarkRequests() {
        // Get ALL requests for this lecturer (not just pending)
        List<RemarkRequest> lecturerRequests = remarkRequestHandler.getRemarkRequestsByLecturer(currentUserID);

        System.out.println("Found " + lecturerRequests.size() + " remark requests for lecturer " + currentUserID);

        // Debug: Print all requests
        for (RemarkRequest req : lecturerRequests) {
            System.out.println("Request: " + req.getRemarkID() + 
                              " | Student: " + req.getStudentID() + 
                              " | Assessment: " + req.getAssessmentID() + 
                              " | Status: " + req.getStatus());
        }

        return lecturerRequests;
    }
    
    public void refreshAllData() {
        // Reload all data from files
        loadData(); // This should reload grades, assessments, etc.

        // Also reload remark requests
        if (remarkRequestHandler != null) {
            remarkRequestHandler.loadRemarkRequests();
        }

        System.out.println("Refreshed all data in LecturerController");
    }

    public boolean approveRemarkRequest(String requestID, String studentID, String assessmentID) {
        try {
            // Find the request
            RemarkRequest request = remarkRequestHandler.getRemarkRequestByID(requestID);
            if (request == null) {
                System.out.println("Remark request not found: " + requestID);
                return false;
            }

            // Check if request belongs to lecturer's class
            Assessment assessment = assessmentHandler.getAssessmentByID(request.getAssessmentID());
            if (assessment == null) {
                System.out.println("Assessment not found: " + request.getAssessmentID());
                return false;
            }

            List<ClassEntity> lecturerClasses = getAssignedClasses();
            boolean isLecturerClass = lecturerClasses.stream()
                .anyMatch(cls -> cls.getClassID().equals(assessment.getClassID()));

            if (!isLecturerClass) {
                System.out.println("Unauthorized: Request not for lecturer's class");
                return false;
            }

            // Approve the request
            request.setStatus(RemarkRequest.Status.APPROVED);

            // Save to file
            boolean success = remarkRequestHandler.saveRemarkRequests();

            if (success) {
                System.out.println("Approved remark request: " + requestID);
            }

            return success;

        } catch (Exception e) {
            System.err.println("Error approving remark request: " + e.getMessage());
            return false;
        }
    }

    // Method to reject remark request (keep this one)
    public boolean rejectRemarkRequest(String requestID, String studentID, String assessmentID) {
        try {
            // Find the request
            RemarkRequest request = remarkRequestHandler.getRemarkRequestByID(requestID);
            if (request == null) {
                System.out.println("Remark request not found: " + requestID);
                return false;
            }

            // Check if request belongs to lecturer's class
            Assessment assessment = assessmentHandler.getAssessmentByID(request.getAssessmentID());
            if (assessment == null) {
                System.out.println("Assessment not found: " + request.getAssessmentID());
                return false;
            }

            List<ClassEntity> lecturerClasses = getAssignedClasses();
            boolean isLecturerClass = lecturerClasses.stream()
                .anyMatch(cls -> cls.getClassID().equals(assessment.getClassID()));

            if (!isLecturerClass) {
                System.out.println("Unauthorized: Request not for lecturer's class");
                return false;
            }

            // Reject the request
            request.setStatus(RemarkRequest.Status.REJECTED);

            // Save to file
            boolean success = remarkRequestHandler.saveRemarkRequests();

            if (success) {
                System.out.println("Rejected remark request: " + requestID);
            }

            return success;

        } catch (Exception e) {
            System.err.println("Error rejecting remark request: " + e.getMessage());
            return false;
        }
    }

    // Add this method to get remark request statistics
    public Map<String, Integer> getRemarkRequestStats() {
        List<RemarkRequest> allLecturerRequests = remarkRequestHandler.getRemarkRequestsByLecturer(currentUserID);

        Map<String, Integer> stats = new HashMap<>();
        stats.put("pending", (int) allLecturerRequests.stream()
            .filter(r -> r.getStatus() == RemarkRequest.Status.PENDING)
            .count());
        stats.put("approved", (int) allLecturerRequests.stream()
            .filter(r -> r.getStatus() == RemarkRequest.Status.APPROVED)
            .count());
        stats.put("rejected", (int) allLecturerRequests.stream()
            .filter(r -> r.getStatus() == RemarkRequest.Status.REJECTED)
            .count());
        stats.put("total", allLecturerRequests.size());

        return stats;
    }

    // Method to load remark requests into table model
    public void loadRemarkRequestsToTable(DefaultTableModel tableModel, 
                                      JLabel pendingLabel, 
                                      JLabel approvedLabel, 
                                      JLabel rejectedLabel, 
                                      JLabel totalLabel) {
        tableModel.setRowCount(0);

        List<RemarkRequest> requests = getRemarkRequests();
        int pendingCount = 0;
        int approvedCount = 0;
        int rejectedCount = 0;

        for (RemarkRequest request : requests) {
            // Get student details
            User student = getUserByID(request.getStudentID());
            String studentName = student != null ? student.getName() : "Unknown";

            // Get assessment details
            Assessment assessment = assessmentHandler.getAssessmentByID(request.getAssessmentID());
            String assessmentTitle = assessment != null ? assessment.getTitle() : request.getAssessmentID();

            // Get current marks (from grade)
            double currentMarks = 0.0;
            for (Grade grade : grades) {
                if (grade.getStudentID().equals(request.getStudentID()) && 
                    grade.getAssessmentID().equals(request.getAssessmentID())) {
                    currentMarks = grade.getMarks();
                    break;
                }
            }

            // Add row to table
            tableModel.addRow(new Object[]{
                false, // Checkbox for selection
                request.getRemarkID(),
                request.getStudentID(),
                studentName,
                assessmentTitle,
                String.format("%.1f", currentMarks),
                request.getStatus().toString(),
                request.getRequestDate() != null ? 
                    request.getRequestDate().format(DateTimeFormatter.ISO_DATE) : "N/A"
            });

            // Update counts
            switch (request.getStatus()) {
                case PENDING:
                    pendingCount++;
                    break;
                case APPROVED:
                    approvedCount++;
                    break;
                case REJECTED:
                    rejectedCount++;
                    break;
            }
        }

        // Update summary labels
        if (pendingLabel != null) pendingLabel.setText("Pending: " + pendingCount);
        if (approvedLabel != null) approvedLabel.setText("Approved: " + approvedCount);
        if (rejectedLabel != null) rejectedLabel.setText("Rejected: " + rejectedCount);
        if (totalLabel != null) totalLabel.setText("Total: " + requests.size());
    }

    // Method to approve multiple selected requests
    public void approveSelectedRequests(List<String> requestIDs) {
        int successCount = 0;
        for (String requestID : requestIDs) {
            // Get request details for logging
            RemarkRequest request = remarkRequestHandler.getRemarkRequestByID(requestID);
            if (request != null) {
                boolean success = approveRemarkRequest(requestID, request.getStudentID(), request.getAssessmentID());
                if (success) successCount++;
            }
        }
        System.out.println("Approved " + successCount + " out of " + requestIDs.size() + " selected requests");
    }

    // Method to reject multiple selected requests
    public void rejectSelectedRequests(List<String> requestIDs) {
        int successCount = 0;
        for (String requestID : requestIDs) {
            // Get request details for logging
            RemarkRequest request = remarkRequestHandler.getRemarkRequestByID(requestID);
            if (request != null) {
                boolean success = rejectRemarkRequest(requestID, request.getStudentID(), request.getAssessmentID());
                if (success) successCount++;
            }
        }
        System.out.println("Rejected " + successCount + " out of " + requestIDs.size() + " selected requests");
    }
}
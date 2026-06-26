package afs2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class StudentController {
    private String currentUserID;
    private UserDataHandler userHandler;
    private ModuleDataHandler moduleHandler;
    private ClassDataHandler classHandler;
    private AssessmentDataHandler assessmentHandler;
    private GradeDataHandler gradeHandler;
    private StudentClassDataHandler studentClassHandler;
    private GradingSystemDataHandler gradingSystemHandler;
    private RemarkRequestDataHandler remarkRequestHandler;
    private FeedbackDataHandler feedbackHandler;
    
    public StudentController(String userID) {
        this.currentUserID = userID;
        this.userHandler = UserDataHandler.getInstance();
        this.moduleHandler = ModuleDataHandler.getInstance();
        this.classHandler = ClassDataHandler.getInstance();
        this.assessmentHandler = AssessmentDataHandler.getInstance();
        this.gradeHandler = GradeDataHandler.getInstance();
        this.studentClassHandler = StudentClassDataHandler.getInstance();
        this.gradingSystemHandler = GradingSystemDataHandler.getInstance();
        this.remarkRequestHandler = RemarkRequestDataHandler.getInstance();
        this.feedbackHandler = FeedbackDataHandler.getInstance();
    }
    
    public String getCurrentUserID() {
        return this.currentUserID;
    }
    
    // CLASS REGISTRATION 
    
    public void registerForClasses(JFrame parent) {
        // Create registration dialog
        JDialog dialog = new JDialog(parent, "Register for Classes", true);
        dialog.setSize(900, 600);
        dialog.setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel header = new JLabel("Register for Classes");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));
        
        // Get available classes
        List<ClassEntity> availableClasses = getAvailableClasses();
        
        // Create table for available classes
        String[] columnNames = {"Select", "Class ID", "Module", "Lecturer", "Schedule", "Room", "Capacity", "Enrolled", "Status"};
        DefaultTableModel classModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                return String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };
        
        // Populate table
        for (ClassEntity cls : availableClasses) {
            Module module = moduleHandler.getModuleByCode(cls.getModuleCode());
            String moduleName = module != null ? module.getModuleName() : cls.getModuleCode();
            
            User lecturer = userHandler.getUserByID(cls.getLecturerID());
            String lecturerName = lecturer != null ? lecturer.getName() : cls.getLecturerID();
            
            classModel.addRow(new Object[]{
                false,
                cls.getClassID(),
                moduleName,
                lecturerName,
                cls.getSchedule(),
                cls.getRoom(),
                cls.getMaxStudents(),
                cls.getCurrentEnrollment(),
                cls.isActive() ? "Active" : "Inactive"
            });
        }
        
        JTable classTable = new JTable(classModel);
        classTable.setRowHeight(25);
        
        JScrollPane tableScroll = new JScrollPane(classTable);
        
        // Summary panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel summaryLabel = new JLabel("Available Classes: " + availableClasses.size());
        summaryPanel.add(summaryLabel);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton registerBtn = new JButton("Register Selected");
        JButton closeBtn = new JButton("Close");
        
        registerBtn.addActionListener(e -> {
            List<String> selectedClasses = new ArrayList<>();
            for (int i = 0; i < classModel.getRowCount(); i++) {
                Boolean isSelected = (Boolean) classModel.getValueAt(i, 0);
                if (isSelected != null && isSelected) {
                    String classID = (String) classModel.getValueAt(i, 1);
                    selectedClasses.add(classID);
                }
            }
            
            if (selectedClasses.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                    "Please select classes to register.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int successCount = 0;
            for (String classID : selectedClasses) {
                if (registerForClass(classID)) {
                    successCount++;
                }
            }
            
            JOptionPane.showMessageDialog(dialog,
                "Successfully registered for " + successCount + " out of " + 
                selectedClasses.size() + " selected classes.",
                "Registration Complete",
                JOptionPane.INFORMATION_MESSAGE);
            
            dialog.dispose();
        });
        
        closeBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(registerBtn);
        buttonPanel.add(closeBtn);
        
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tableScroll, BorderLayout.CENTER);
        mainPanel.add(summaryPanel, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private List<ClassEntity> getAvailableClasses() {
        // Make sure data is loaded
        studentClassHandler.loadStudentClasses();
        classHandler.loadClasses();
        
        List<ClassEntity> availableClasses = new ArrayList<>();
        List<ClassEntity> allClasses = classHandler.getAllClasses();
        List<String> registeredClasses = studentClassHandler.getClassesForStudent(currentUserID);
        
        for (ClassEntity cls : allClasses) {
            if (cls.isActive() && 
                cls.getCurrentEnrollment() < cls.getMaxStudents() &&
                !registeredClasses.contains(cls.getClassID())) {
                availableClasses.add(cls);
            }
        }
        
        return availableClasses;
    }
    
    private boolean registerForClass(String classID) {
        try {
            // Ensure data is loaded
            studentClassHandler.loadStudentClasses();
            
            // Check if already enrolled
            if (studentClassHandler.isStudentEnrolled(currentUserID, classID)) {
                System.out.println("Student " + currentUserID + " is already enrolled in class " + classID);
                return false;
            }
            
            // Get the class
            ClassEntity cls = classHandler.getClassByID(classID);
            if (cls == null) {
                System.out.println("Class " + classID + " not found");
                return false;
            }
            
            if (!cls.isActive()) {
                System.out.println("Class " + classID + " is not active");
                return false;
            }
            
            if (cls.getCurrentEnrollment() >= cls.getMaxStudents()) {
                System.out.println("Class " + classID + " is full");
                return false;
            }
            
            // Use the enrollStudent method from StudentClassDataHandler
            boolean enrollmentSuccess = studentClassHandler.enrollStudent(currentUserID, classID);
            
            if (enrollmentSuccess) {
                // Update class enrollment count
                cls.setCurrentEnrollment(cls.getCurrentEnrollment() + 1);
                boolean classUpdateSuccess = classHandler.updateClass(cls);
                
                if (classUpdateSuccess) {
                    System.out.println("Successfully registered student " + currentUserID + 
                                     " for class " + classID);
                    return true;
                } else {
                    System.out.println("Failed to update class enrollment count");
                    return false;
                }
            } else {
                System.out.println("Failed to enroll student in class");
                return false;
            }
            
        } catch (Exception e) {
            System.err.println("Error registering for class: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public void viewRegisteredClasses(JFrame parent) {
        // Ensure data is loaded
        studentClassHandler.loadStudentClasses();
        
        JDialog dialog = new JDialog(parent, "My Registered Classes", true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel header = new JLabel("My Registered Classes");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));
        
        // Get registered classes
        List<String> classIDs = studentClassHandler.getClassesForStudent(currentUserID);
        
        // Create table
        String[] columnNames = {"Class ID", "Module", "Lecturer", "Schedule", "Room", "Status"};
        DefaultTableModel classModel = new DefaultTableModel(columnNames, 0);
        
        for (String classID : classIDs) {
            ClassEntity cls = classHandler.getClassByID(classID);
            if (cls != null) {
                Module module = moduleHandler.getModuleByCode(cls.getModuleCode());
                String moduleName = module != null ? module.getModuleName() : cls.getModuleCode();
                
                User lecturer = userHandler.getUserByID(cls.getLecturerID());
                String lecturerName = lecturer != null ? lecturer.getName() : cls.getLecturerID();
                
                classModel.addRow(new Object[]{
                    cls.getClassID(),
                    moduleName,
                    lecturerName,
                    cls.getSchedule(),
                    cls.getRoom(),
                    cls.isActive() ? "Active" : "Inactive"
                });
            }
        }
        
        JTable classTable = new JTable(classModel);
        classTable.setRowHeight(25);
        
        JScrollPane tableScroll = new JScrollPane(classTable);
        
        // Summary
        JPanel summaryPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        summaryPanel.add(new JLabel("Total Classes: " + classIDs.size()));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(closeBtn);
        
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tableScroll, BorderLayout.CENTER);
        mainPanel.add(summaryPanel, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    // CHECK RESULTS 
    
    public void checkResults(JFrame parent) {
        // Get registered classes
        List<String> classIDs = studentClassHandler.getClassesForStudent(currentUserID);
        
        if (classIDs.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                "You are not registered in any classes yet.",
                "No Classes",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Create selection dialog
        JDialog dialog = new JDialog(parent, "Check Results", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel header = new JLabel("Select Class to View Results");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));
        
        // Create class selection
        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectionPanel.add(new JLabel("Select Class:"));
        
        JComboBox<String> classCombo = new JComboBox<>();
        for (String classID : classIDs) {
            ClassEntity cls = classHandler.getClassByID(classID);
            if (cls != null) {
                Module module = moduleHandler.getModuleByCode(cls.getModuleCode());
                String displayName = cls.getClassID() + " - " + 
                    (module != null ? module.getModuleName() : cls.getModuleCode());
                classCombo.addItem(displayName);
            }
        }
        selectionPanel.add(classCombo);
        
        // Results display area
        JTextArea resultsArea = new JTextArea(15, 50);
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane resultsScroll = new JScrollPane(resultsArea);
        
        // Load results button
        JButton loadBtn = new JButton("Load Results");
        loadBtn.addActionListener(e -> {
            String selected = (String) classCombo.getSelectedItem();
            if (selected != null) {
                String classID = selected.split(" - ")[0];
                String results = getClassResults(classID);
                resultsArea.setText(results);
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(loadBtn);
        
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(selectionPanel, BorderLayout.CENTER);
        mainPanel.add(resultsScroll, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
        
        // Load results for first class
        if (classCombo.getItemCount() > 0) {
            String selected = (String) classCombo.getItemAt(0);
            String classID = selected.split(" - ")[0];
            resultsArea.setText(getClassResults(classID));
        }
    }
    
    private String getClassResults(String classID) {
        StringBuilder results = new StringBuilder();
        results.append("Results for Class: ").append(classID).append("\n");
        results.append("========================================\n\n");
        
        List<Assessment> assessments = assessmentHandler.getAssessmentsByClass(classID);
        
        if (assessments.isEmpty()) {
            results.append("No assessments found for this class.\n");
            return results.toString();
        }
        
        double totalWeightedScore = 0;
        double totalWeightage = 0;
        
        for (Assessment assessment : assessments) {
            Grade grade = gradeHandler.getStudentGradeForAssessment(currentUserID, assessment.getAssessmentID());
            
            if (grade != null) {
                double percentage = (grade.getMarks() / assessment.getTotalMarks()) * 100;
                double weightedScore = (percentage * assessment.getWeightage()) / 100;
                
                totalWeightedScore += weightedScore;
                totalWeightage += assessment.getWeightage();
                
                results.append(String.format("Assessment: %s\n", assessment.getTitle()));
                results.append(String.format("  Type: %s\n", assessment.getAssessmentType()));
                results.append(String.format("  Marks: %.1f/%.1f\n", grade.getMarks(), assessment.getTotalMarks()));
                results.append(String.format("  Percentage: %.1f%%\n", percentage));
                results.append(String.format("  Grade: %s\n", grade.getGrade()));
                results.append(String.format("  Weightage: %.1f%%\n", assessment.getWeightage()));
                results.append(String.format("  Weighted Score: %.1f\n", weightedScore));
                if (grade.getFeedback() != null && !grade.getFeedback().isEmpty()) {
                    results.append(String.format("  Feedback: %s\n", grade.getFeedback()));
                }
                results.append("  ---------------------------------\n");
            }
        }
        
        if (totalWeightage > 0) {
            double overallPercentage = (totalWeightedScore / totalWeightage) * 100;
            results.append("\nOVERALL PERFORMANCE:\n");
            results.append(String.format("Overall Percentage: %.1f%%\n", overallPercentage));
            
            String overallGrade = gradingSystemHandler.calculateGrade(overallPercentage);
            results.append(String.format("Overall Grade: %s\n", overallGrade));
        }
        
        return results.toString();
    }
    
    // PROVIDE FEEDBACK TO LECTURERS 

    public void provideFeedback(JFrame parent) {
        // Ensure data is loaded
        studentClassHandler.loadStudentClasses();

        // Get registered classes
        List<String> registeredClassIDs = studentClassHandler.getClassesForStudent(currentUserID);

        if (registeredClassIDs.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                "You are not registered in any classes yet.",
                "No Classes",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Create a map of lecturers from registered classes
        Map<String, String> lecturerMap = new LinkedHashMap<>(); // lecturerID -> Display name
        Map<String, List<String>> lecturerClassesMap = new HashMap<>(); // lecturerID -> List of classIDs

        for (String classID : registeredClassIDs) {
            ClassEntity cls = classHandler.getClassByID(classID);
            if (cls != null && cls.getLecturerID() != null && !cls.getLecturerID().isEmpty()) {
                String lecturerID = cls.getLecturerID();
                User lecturer = userHandler.getUserByID(lecturerID);
                String lecturerName = lecturer != null ? lecturer.getName() : lecturerID;

                // Create display name
                String displayName = lecturerName + " (" + lecturerID + ")";
                lecturerMap.put(lecturerID, displayName);

                // Add class to lecturer's list
                if (!lecturerClassesMap.containsKey(lecturerID)) {
                    lecturerClassesMap.put(lecturerID, new ArrayList<>());
                }
                lecturerClassesMap.get(lecturerID).add(classID);
            }
        }

        if (lecturerMap.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                "No lecturers found for your registered classes.",
                "No Lecturers",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(parent, "Provide Feedback to Lecturer", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Provide Feedback to Lecturer");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Create form
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Lecturer selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Select Lecturer:*"), gbc);

        JComboBox<String> lecturerCombo = new JComboBox<>();
        lecturerCombo.addItem("-- Please select a lecturer --");
        for (String displayName : lecturerMap.values()) {
            lecturerCombo.addItem(displayName);
        }

        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(lecturerCombo, gbc);

        // Class selection (populated based on selected lecturer)
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Select Class:*"), gbc);

        JComboBox<String> classCombo = new JComboBox<>();
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(classCombo, gbc);

        // Update class combo when lecturer changes
        lecturerCombo.addActionListener(e -> {
            classCombo.removeAllItems();
            String selectedLecturerDisplay = (String) lecturerCombo.getSelectedItem();
            if (selectedLecturerDisplay != null) {
                // Find lecturer ID from display name
                String selectedLecturerID = null;
                for (Map.Entry<String, String> entry : lecturerMap.entrySet()) {
                    if (entry.getValue().equals(selectedLecturerDisplay)) {
                        selectedLecturerID = entry.getKey();
                        break;
                    }
                }

                if (selectedLecturerID != null && lecturerClassesMap.containsKey(selectedLecturerID)) {
                    for (String classID : lecturerClassesMap.get(selectedLecturerID)) {
                        // Just show the class ID, no module name
                        classCombo.addItem(classID);
                    }

                    // Enable class selection if there are classes
                    classCombo.setEnabled(classCombo.getItemCount() > 0);

                    // Select first class by default
                    if (classCombo.getItemCount() > 0) {
                        classCombo.setSelectedIndex(0);
                    }
                }
            }
        });

        // Feedback text area
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        formPanel.add(new JLabel("Your Feedback:*"), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        JTextArea feedbackArea = new JTextArea(8, 40);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        feedbackArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        JScrollPane feedbackScroll = new JScrollPane(feedbackArea);
        formPanel.add(feedbackScroll, gbc);

        // Instructions
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        JLabel instructionLabel = new JLabel(
            "<html><font color='gray' size='2'>Please provide constructive feedback about teaching, materials, or class experience.</font></html>"
        );
        formPanel.add(instructionLabel, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton submitBtn = new JButton("Submit Feedback");
        JButton cancelBtn = new JButton("Cancel");

        submitBtn.addActionListener(e -> {
            if (lecturerCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(dialog, 
                    "Please select a lecturer.", 
                    "Selection Required", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (classCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(dialog, 
                    "Please select a class.", 
                    "Selection Required", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            String feedbackText = feedbackArea.getText().trim();
            if (feedbackText.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, 
                    "Please enter your feedback.", 
                    "Feedback Required", 
                    JOptionPane.WARNING_MESSAGE);
                feedbackArea.requestFocus();
                return;
            }

            if (feedbackText.length() < 10) {
                JOptionPane.showMessageDialog(dialog, 
                    "Please provide more detailed feedback (minimum 10 characters).", 
                    "Feedback Too Short", 
                    JOptionPane.WARNING_MESSAGE);
                feedbackArea.requestFocus();
                return;
            }

            // Get selected lecturer ID
            String selectedLecturerDisplay = (String) lecturerCombo.getSelectedItem();
            String selectedLecturerID = null;
            for (Map.Entry<String, String> entry : lecturerMap.entrySet()) {
                if (entry.getValue().equals(selectedLecturerDisplay)) {
                    selectedLecturerID = entry.getKey();
                    break;
                }
            }

            // Get selected class ID (already just the class code)
            String selectedClassID = (String) classCombo.getSelectedItem();

            // Submit feedback
            if (submitFeedback(selectedLecturerID, selectedClassID, feedbackText)) {
                JOptionPane.showMessageDialog(dialog,
                    "Thank you for your feedback!\n" +
                    "Your feedback has been submitted to the lecturer.",
                    "Feedback Submitted",
                    JOptionPane.INFORMATION_MESSAGE);
                
                feedbackHandler.loadFeedbackComments();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog,
                    "Failed to submit feedback. Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(submitBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);

        // Trigger initial lecturer selection to populate classes
        if (lecturerCombo.getItemCount() > 0) {
            lecturerCombo.setSelectedIndex(0);
            SwingUtilities.invokeLater(() -> {
                lecturerCombo.getActionListeners()[0].actionPerformed(
                    new ActionEvent(lecturerCombo, ActionEvent.ACTION_PERFORMED, "")
                );
            });
        }
    }

    private boolean submitFeedback(String lecturerID, String classID, String feedback) {
        try {
            // Check if student is enrolled in the class
            if (!studentClassHandler.isStudentEnrolled(currentUserID, classID)) {
                System.err.println("Student " + currentUserID + " is not enrolled in class " + classID);
                return false;
            }

            // Check if lecturer teaches this class
            ClassEntity cls = classHandler.getClassByID(classID);
            if (cls == null || !lecturerID.equals(cls.getLecturerID())) {
                System.err.println("Lecturer " + lecturerID + " does not teach class " + classID);
                return false;
            }

            // Generate feedback ID
            String feedbackID = "FID" + System.currentTimeMillis();

            // Create feedback comment
            FeedbackComment feedbackComment = new FeedbackComment(
                feedbackID,
                currentUserID,
                lecturerID,
                classID,
                feedback,
                LocalDate.now()
            );

            // Save feedback
            boolean success = feedbackHandler.addFeedbackComment(feedbackComment);

            if (success) {
                System.out.println("Feedback submitted successfully: " + feedbackID);
                // Force immediate save to file
                feedbackHandler.loadFeedbackComments(); // This reloads and ensures data is fresh
            }

            return success;

        } catch (Exception e) {
            System.err.println("Error submitting feedback: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ========== VIEW MY FEEDBACK HISTORY ==========

    public void viewFeedbackHistory(JFrame parent) {
        List<FeedbackComment> feedbackList = feedbackHandler.getFeedbackByStudent(currentUserID);

        JDialog dialog = new JDialog(parent, "My Feedback History", true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("My Feedback History");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Create table
        String[] columnNames = {"Date", "Class", "Lecturer", "Feedback"};
        DefaultTableModel feedbackModel = new DefaultTableModel(columnNames, 0);

        for (FeedbackComment feedback : feedbackList) {
            // Get class details
            ClassEntity cls = classHandler.getClassByID(feedback.getClassID());
            String className = cls != null ? cls.getClassID() : feedback.getClassID();

            // Get lecturer details
            User lecturer = userHandler.getUserByID(feedback.getLecturerID());
            String lecturerName = lecturer != null ? lecturer.getName() : feedback.getLecturerID();

            // Truncate feedback if too long
            String feedbackText = feedback.getComment();
            if (feedbackText.length() > 50) {
                feedbackText = feedbackText.substring(0, 50) + "...";
            }

            feedbackModel.addRow(new Object[]{
                feedback.getDate().format(DateTimeFormatter.ISO_DATE),
                className,
                lecturerName,
                feedbackText
            });
        }

        JTable feedbackTable = new JTable(feedbackModel);
        feedbackTable.setRowHeight(25);

        // Set column widths
        feedbackTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        feedbackTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        feedbackTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        feedbackTable.getColumnModel().getColumn(3).setPreferredWidth(200);

        JScrollPane tableScroll = new JScrollPane(feedbackTable);

        // Summary
        JPanel summaryPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        summaryPanel.add(new JLabel("Total Feedback Submitted: " + feedbackList.size()));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(closeBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tableScroll, BorderLayout.CENTER);
        mainPanel.add(summaryPanel, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    // Also add this method to be called from the Dashboard button
    public void showFeedbackDialog(JFrame parent) {
        // Create a simple dialog with two options
        Object[] options = {"Provide New Feedback", "View My Feedback History", "Cancel"};
        int choice = JOptionPane.showOptionDialog(parent,
            "What would you like to do?",
            "Feedback Options",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]);

        if (choice == 0) {
            // Provide new feedback
            provideFeedback(parent);
        } else if (choice == 1) {
            // View feedback history
            viewFeedbackHistory(parent);
        }
        // If choice is 2 (Cancel) or -1 (closed), do nothing
    }
    
    // ========== SEND REMARK REQUEST ==========
    
    public void sendRemarkRequest(JFrame parent) {
        // Get graded assessments
        List<Grade> grades = gradeHandler.getGradesByStudent(currentUserID);

        if (grades.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                "You don't have any graded assessments yet.",
                "No Grades",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(parent, "Send Remark Request", true);
        dialog.setSize(600, 400); // Reduced height since no reason field
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Select Assessment for Remark Request");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Create assessment list
        String[] columnNames = {"Select", "Assessment", "Marks", "Grade", "Class"};
        DefaultTableModel assessmentModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };

        for (Grade grade : grades) {
            Assessment assessment = assessmentHandler.getAssessmentByID(grade.getAssessmentID());
            if (assessment != null) {
                ClassEntity cls = classHandler.getClassByID(assessment.getClassID());
                String className = cls != null ? cls.getClassID() : "N/A";

                assessmentModel.addRow(new Object[]{
                    false,
                    assessment.getTitle(),
                    String.format("%.1f/%.1f", grade.getMarks(), assessment.getTotalMarks()),
                    grade.getGrade(),
                    className
                });
            }
        }

        JTable assessmentTable = new JTable(assessmentModel);
        assessmentTable.setRowHeight(25);

        JScrollPane tableScroll = new JScrollPane(assessmentTable);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton submitBtn = new JButton("Send Remark Request");
        JButton cancelBtn = new JButton("Cancel");

        submitBtn.addActionListener(e -> {
            // Find selected assessment
            int selectedRow = -1;
            for (int i = 0; i < assessmentModel.getRowCount(); i++) {
                Boolean isSelected = (Boolean) assessmentModel.getValueAt(i, 0);
                if (isSelected != null && isSelected) {
                    selectedRow = i;
                    break;
                }
            }

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog,
                    "Please select an assessment.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            Grade selectedGrade = grades.get(selectedRow);

            // Ask for confirmation
            int confirm = JOptionPane.showConfirmDialog(dialog,
                "Are you sure you want to send a remark request for this assessment?\n\n" +
                "Assessment: " + assessmentModel.getValueAt(selectedRow, 1) + "\n" +
                "Marks: " + assessmentModel.getValueAt(selectedRow, 2) + "\n" +
                "Grade: " + assessmentModel.getValueAt(selectedRow, 3) + "\n\n" +
                "This will notify the lecturer to review your marks.",
                "Confirm Remark Request",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                if (submitRemarkRequest(selectedGrade.getAssessmentID())) {
                    JOptionPane.showMessageDialog(dialog,
                        "Remark request submitted successfully!\n" +
                        "The lecturer will review your assessment.",
                        "Request Sent",
                        JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "Failed to submit remark request. You may have already submitted one for this assessment.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(submitBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tableScroll, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
     private boolean submitRemarkRequest(String assessmentID) {
        try {
            Assessment assessment = assessmentHandler.getAssessmentByID(assessmentID);
            if (assessment == null) return false;

            ClassEntity cls = classHandler.getClassByID(assessment.getClassID());
            if (cls == null) return false;

            // Check if already has pending request
            if (remarkRequestHandler.hasPendingRequest(currentUserID, assessmentID)) {
                return false;
            }

            // Generate remark ID
            String remarkID = remarkRequestHandler.generateRemarkID();

            // Create remark request WITHOUT reason field
            // Remove the last parameter (reason) from the constructor call
            RemarkRequest request = new RemarkRequest(
                remarkID,
                currentUserID,
                cls.getLecturerID(),
                assessmentID,
                RemarkRequest.Status.PENDING
                // REMOVED: "Student requested remark review" - reason parameter
            );

            // Submit request
            return remarkRequestHandler.addRemarkRequest(request);

        } catch (Exception e) {
            System.err.println("Error submitting remark request: " + e.getMessage());
            return false;
        }
    }
    
    // ========== VIEW REMARK REQUESTS ==========
    
    public void viewRemarkRequests(JFrame parent) {
        List<RemarkRequest> requests = remarkRequestHandler.getRemarkRequestsByStudent(currentUserID);
        
        JDialog dialog = new JDialog(parent, "My Remark Requests", true);
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel header = new JLabel("My Remark Requests");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));
        
        // Create table
        String[] columnNames = {"Request ID", "Assessment", "Status", "Reason", "Date"};
        DefaultTableModel requestModel = new DefaultTableModel(columnNames, 0);
        
        for (RemarkRequest request : requests) {
            Assessment assessment = assessmentHandler.getAssessmentByID(request.getAssessmentID());
            String assessmentName = assessment != null ? assessment.getTitle() : request.getAssessmentID();
            
            String reason = request.getReason();
            if (reason != null && reason.length() > 30) {
                reason = reason.substring(0, 30) + "...";
            }
            
            requestModel.addRow(new Object[]{
                request.getRemarkID(),
                assessmentName,
                request.getStatus().toString(),
                reason != null ? reason : "",
                request.getRequestDate() != null ? 
                    request.getRequestDate().format(DateTimeFormatter.ISO_DATE) : "N/A"
            });
        }
        
        JTable requestTable = new JTable(requestModel);
        requestTable.setRowHeight(25);
        
        JScrollPane tableScroll = new JScrollPane(requestTable);
        
        // Summary
        JLabel summaryLabel = new JLabel("Total Requests: " + requests.size());
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(closeBtn);
        
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tableScroll, BorderLayout.CENTER);
        mainPanel.add(summaryLabel, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    // ========== STATISTICS METHODS ==========
    
    public int getTotalClassesCount() {
        return studentClassHandler.getClassesForStudent(currentUserID).size();
    }
    
    public int getActiveClassesCount() {
        int count = 0;
        List<String> classIDs = studentClassHandler.getClassesForStudent(currentUserID);
        
        for (String classID : classIDs) {
            ClassEntity cls = classHandler.getClassByID(classID);
            if (cls != null && cls.isActive()) {
                count++;
            }
        }
        
        return count;
    }
    
    public int getTotalAssessmentsCount() {
        int count = 0;
        List<String> classIDs = studentClassHandler.getClassesForStudent(currentUserID);
        
        for (String classID : classIDs) {
            List<Assessment> assessments = assessmentHandler.getAssessmentsByClass(classID);
            count += assessments.size();
        }
        
        return count;
    }
    
    public int getGradedAssessmentsCount() {
        int count = 0;
        List<Grade> grades = gradeHandler.getGradesByStudent(currentUserID);
        
        for (Grade grade : grades) {
            if (grade.getMarks() > 0) {
                count++;
            }
        }
        
        return count;
    }
    
    public void refreshAllData() {
        // Reload all data handlers
        classHandler.loadClasses();
        gradeHandler.loadGrades();
        studentClassHandler.loadStudentClasses();
        // Other handlers if needed
    }
    
    public List<FeedbackComment> getFeedbackForStudent(String studentID) {
        // Get all feedback submitted by this student
        feedbackHandler.loadFeedbackComments();
        return feedbackHandler.getFeedbackByStudent(studentID);
    }

    public String getLecturerName(String lecturerID) {
        User lecturer = userHandler.getUserByID(lecturerID);
        return lecturer != null ? lecturer.getName() : lecturerID;
    }
    
    public List<RemarkRequest> getRemarkRequestsForStudent(String studentID) {
        // Force reload from file to get latest data
        remarkRequestHandler.loadRemarkRequests();
        return remarkRequestHandler.getRemarkRequestsByStudent(studentID);
    }
}
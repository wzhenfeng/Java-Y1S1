/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.swing.table.DefaultTableCellRenderer;

public class LecturerDashboard extends JFrame {
    private String currentUserID;
    private JTabbedPane tabbedPane;
    private LecturerController controller;
    private JTable classesTable;
    private DefaultTableModel classesTableModel;
    
    public LecturerDashboard(String userID) {
        this.currentUserID = userID;
        this.controller = new LecturerController(userID);
        initUI();
    }
    
    private void initUI() {
        setTitle("APU AFS - Lecturer Dashboard");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // HEADER 
        JPanel headerPanel = createHeaderPanel();
        
        //  TABBED PANE 
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));
        
        // Home Tab (Class List)
        tabbedPane.addTab("My Classes", createHomePanel());
        
        // Assessment Design Tab
        tabbedPane.addTab("Assessment Design", createAssessmentDesignPanel());
        
        // Marks Entry Tab
        tabbedPane.addTab("Marks Entry", createMarksEntryPanel());
        
        // Feedback Tab
        tabbedPane.addTab("Student Feedback", createFeedbackPanel());
        
        // Remark Request Tab
        tabbedPane.addTab("Remark Request", createRemarkRequestsPanel());
        
        // Add components
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Load initial data
        controller.refreshClassesTable();
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 204));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Left side: Title
        JLabel titleLabel = new JLabel("Lecturer Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        // Right side: User info and Profile button
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userPanel.setOpaque(false);
        
        JLabel userLabel = new JLabel("User: " + currentUserID);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        
        // Announcement Button (left of Profile button)
        JButton announcementBtn = new JButton("Announcements");
        announcementBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        announcementBtn.setBackground(new Color(255, 193, 7)); // Yellow color for announcements
        announcementBtn.setForeground(Color.BLACK);
        announcementBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        announcementBtn.setFocusPainted(false);
        announcementBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        announcementBtn.addActionListener(e -> showAnnouncementsDialog());
        
        // Add hover effect for announcement button
        announcementBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                announcementBtn.setBackground(new Color(255, 210, 50));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                announcementBtn.setBackground(new Color(255, 193, 7));
            }
        });
        
        JButton profileBtn = new JButton("Profile");
        profileBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        profileBtn.setBackground(new Color(255, 255, 255, 150));
        profileBtn.setForeground(Color.BLACK);
        profileBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        profileBtn.setFocusPainted(false);
        profileBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileBtn.addActionListener(e -> showProfileDialog());
        
        // Add hover effect
        profileBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                profileBtn.setBackground(new Color(255, 255, 255, 200));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                profileBtn.setBackground(new Color(255, 255, 255, 150));
            }
        });
        
        userPanel.add(userLabel);
        userPanel.add(announcementBtn);
        userPanel.add(profileBtn);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private void showAnnouncementsDialog() {
        AnnouncementDialog announcementDialog = new AnnouncementDialog(this, currentUserID);
        announcementDialog.setVisible(true);
    }
    
    private void showProfileDialog() {
        ProfileDialog profileDialog = new ProfileDialog(this, currentUserID);
        profileDialog.setVisible(true);
    }
    
    // ========== TAB 1: HOME (MY CLASSES) ==========
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel titleLabel = new JLabel("My Assigned Classes");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(0, 102, 204));
        
        JButton refreshBtn = createToolbarButton("Refresh");
        refreshBtn.addActionListener(e -> controller.refreshClassesTable());
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(refreshBtn, BorderLayout.EAST);
        
        // Create classes table
        String[] columnNames = {"Class ID", "Module", "Module Code", "Schedule", "Room", 
                               "Max Students", "Enrolled", "Status"};
        classesTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        classesTable = new JTable(classesTableModel);
        classesTable.setFont(new Font("Arial", Font.PLAIN, 12));
        classesTable.setRowHeight(25);
        classesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        classesTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Set column widths
        classesTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        classesTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        classesTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        classesTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        classesTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        classesTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        classesTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        classesTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        
        // Double-click to view class details
        classesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = classesTable.getSelectedRow();
                    if (selectedRow != -1) {
                        String classID = (String) classesTable.getValueAt(selectedRow, 0);
                        controller.viewClassDetails(LecturerDashboard.this, classID);
                    }
                }
            }
        });
        
        // Set table model in controller
        controller.setClassesTableModel(classesTableModel);
        
        JScrollPane scrollPane = new JScrollPane(classesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        // Statistics panel
        JPanel statsPanel = createClassStatisticsPanel();
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(statsPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createClassStatisticsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Get statistics from controller
        int totalClasses = controller.getTotalClassesCount();
        int activeClasses = controller.getActiveClassesCount();
        int totalStudents = controller.getTotalStudentsCount();
        
        JPanel totalClassesCard = createStatCard("Total Classes", 
            String.valueOf(totalClasses), new Color(52, 152, 219));
        JPanel activeClassesCard = createStatCard("Active Classes", 
            String.valueOf(activeClasses), new Color(46, 204, 113));
        JPanel totalStudentsCard = createStatCard("Total Students", 
            String.valueOf(totalStudents), new Color(241, 196, 15));
        
        statsPanel.add(totalClassesCard);
        statsPanel.add(activeClassesCard);
        statsPanel.add(totalStudentsCard);
        
        return statsPanel;
    }
    
    // ASSESSMENT DESIGN 
    private JPanel createAssessmentDesignPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createTitledBorder("Module Assessment Design"));
        
        // Class selection
        JPanel classPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        classPanel.add(new JLabel("Select Class:"));
        
        // Get classes for this lecturer
        List<ClassEntity> classes = controller.getAssignedClasses();
        String[] classOptions = new String[classes.size()];
        for (int i = 0; i < classes.size(); i++) {
            ClassEntity cls = classes.get(i);
            classOptions[i] = cls.getClassID() + " - " + cls.getModuleCode() + 
                            " (" + cls.getSchedule() + ")";
        }
        
        JComboBox<String> classCombo = new JComboBox<>(classOptions);
        classCombo.setPreferredSize(new Dimension(300, 25));
        classPanel.add(classCombo);
        
        JButton selectBtn = new JButton("Select");
        selectBtn.addActionListener(e -> {
            String selected = (String) classCombo.getSelectedItem();
            if (selected != null) {
                String classID = selected.split(" - ")[0];
                controller.designAssessments(LecturerDashboard.this, classID);
            }
        });
        classPanel.add(selectBtn);
        
        // Info panel
        JTextArea infoArea = new JTextArea(10, 60);
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Arial", Font.PLAIN, 12));
        infoArea.setText("Assessment Design Features:\n\n" +
                        "1. Create different assessment types (Exam, Quiz, Assignment, Project)\n" +
                        "2. Set weightage for each assessment type\n" +
                        "3. Set assessment criteria\n" +
                        "4. Upload assessment rubrics\n\n" +
                        "Select a class above to design assessments.");
        infoArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane infoScroll = new JScrollPane(infoArea);
        
        contentPanel.add(classPanel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(infoScroll);
        
        panel.add(contentPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // MARKS ENTRY 
    private JPanel createMarksEntryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JButton enterMarksBtn = createToolbarButton("Enter Marks");
        JButton viewMarksBtn = createToolbarButton("View Marks");
        JButton refreshBtn = createToolbarButton("Refresh");
        
        enterMarksBtn.addActionListener(e -> controller.enterAssessmentMarks(this));
        viewMarksBtn.addActionListener(e -> controller.viewStudentMarks(this));
        refreshBtn.addActionListener(e -> controller.refreshMarksData());
        
        toolbar.add(enterMarksBtn);
        toolbar.add(viewMarksBtn);
        toolbar.add(refreshBtn);
        
        // Info panel
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("Marks Entry Information"));
        
        JTextArea infoArea = new JTextArea(8, 60);
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Arial", Font.PLAIN, 12));
        infoArea.setText("Marks Entry System:\n\n" +
                        "• Enter marks for different assessment types\n" +
                        "• Upload marks from CSV files\n" +
                        "• View and edit existing marks\n" +
                        "• Calculate final grades automatically\n" +
                        "• Generate mark sheets for students\n\n" +
                        "Use the buttons above to perform marks-related operations.");
        
        infoPanel.add(new JScrollPane(infoArea), BorderLayout.CENTER);
        
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(infoPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // STUDENT FEEDBACK
    private JPanel createFeedbackPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Student Feedback");
        header.setFont(new Font("Arial", Font.BOLD, 18));
        header.setForeground(new Color(0, 102, 204));
        header.setHorizontalAlignment(SwingConstants.CENTER);

        // Feedback table panel
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBorder(BorderFactory.createTitledBorder("Feedback from Students"));

        // Table column names
        String[] columns = {"Date", "Student ID", "Student Name", "Class", "Feedback"};

        // Create table model
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class;
            }
        };

        // Create table
        JTable feedbackTable = new JTable(model);
        feedbackTable.setFont(new Font("Arial", Font.PLAIN, 12));
        feedbackTable.setRowHeight(30);
        feedbackTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Set column widths
        feedbackTable.getColumnModel().getColumn(0).setPreferredWidth(100);  // Date
        feedbackTable.getColumnModel().getColumn(1).setPreferredWidth(80);   // Student ID
        feedbackTable.getColumnModel().getColumn(2).setPreferredWidth(150);  // Student Name
        feedbackTable.getColumnModel().getColumn(3).setPreferredWidth(100);  // Class
        feedbackTable.getColumnModel().getColumn(4).setPreferredWidth(300);  // Feedback

        // Load actual data using FeedbackDataHandler
        loadFeedbackDataFromHandler(model);

        JScrollPane scrollPane = new JScrollPane(feedbackTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Simple button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadFeedbackDataFromHandler(model));

        buttonPanel.add(refreshBtn);

        // Add components
        panel.add(header, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadFeedbackDataFromHandler(DefaultTableModel model) {
        // Clear existing data
        model.setRowCount(0);

        try {
            // Get feedback data using FeedbackDataHandler
            FeedbackDataHandler feedbackHandler = FeedbackDataHandler.getInstance();

            // Get feedback for the current lecturer
            List<FeedbackComment> feedbackList = feedbackHandler.getFeedbackForLecturer(controller.getCurrentUserID());

            System.out.println("Found " + feedbackList.size() + " feedback comments for lecturer " + controller.getCurrentUserID());

            if (feedbackList.isEmpty()) {
                model.addRow(new Object[]{"No feedback", "No data", "yet", "", "No student feedback received yet"});
                return;
            }

            // Get UserDataHandler to get student names
            UserDataHandler userHandler = UserDataHandler.getInstance();
            List<User> allUsers = userHandler.getAllUsers();
            Map<String, String> studentNameMap = new HashMap<>();

            for (User user : allUsers) {
                if ("STUDENT".equals(user.getRole())) {
                    studentNameMap.put(user.getUserID(), user.getName());
                }
            }

            // Format date
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            // Add each feedback comment to the table
            for (FeedbackComment feedback : feedbackList) {
                String studentName = studentNameMap.getOrDefault(feedback.getStudentID(), "Unknown Student");
                String dateString = feedback.getDate().format(dateFormatter);
                String className = feedback.getClassID();
                String comment = feedback.getComment();

                model.addRow(new Object[]{
                    dateString,
                    feedback.getStudentID(),
                    studentName,
                    className,
                    comment
                });

                System.out.println("Added feedback: " + feedback.getStudentID() + " - " + comment);
            }

            System.out.println("Successfully loaded " + feedbackList.size() + " feedback comments into table");

        } catch (Exception e) {
            System.err.println("Error loading feedback data: " + e.getMessage());
            e.printStackTrace();
            model.addRow(new Object[]{"Error", "Failed to load", "data", "Check", "console for errors: " + e.getMessage()});
        }
    }
    
    
    // REMARK REQUEST 
    private JPanel createRemarkRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel titleLabel = new JLabel("Remark Requests");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(0, 102, 204));

        // Toolbar buttons
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JButton refreshBtn = createToolbarButton("Refresh");
        JButton approveBtn = createToolbarButton("Approve Selected");
        JButton rejectBtn = createToolbarButton("Reject Selected");

        toolbarPanel.add(refreshBtn);
        toolbarPanel.add(approveBtn);
        toolbarPanel.add(rejectBtn);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(toolbarPanel, BorderLayout.EAST);

        // Create remark requests table - REMOVED REASON COLUMN
        String[] columnNames = {"Select", "Request ID", "Student ID", "Student Name", 
                               "Assessment", "Current Marks", "Status", "Request Date"};
        DefaultTableModel requestModel = new DefaultTableModel(columnNames, 0) {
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

        JTable requestTable = new JTable(requestModel);
        requestTable.setFont(new Font("Arial", Font.PLAIN, 12));
        requestTable.setRowHeight(30);
        requestTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        requestTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Set column widths (adjusted for 8 columns instead of 9)
        requestTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // Select
        requestTable.getColumnModel().getColumn(1).setPreferredWidth(80);   // Request ID
        requestTable.getColumnModel().getColumn(2).setPreferredWidth(80);   // Student ID
        requestTable.getColumnModel().getColumn(3).setPreferredWidth(120);  // Student Name
        requestTable.getColumnModel().getColumn(4).setPreferredWidth(150);  // Assessment (more space)
        requestTable.getColumnModel().getColumn(5).setPreferredWidth(100);  // Current Marks (more space)
        requestTable.getColumnModel().getColumn(6).setPreferredWidth(100);  // Status (more space)
        requestTable.getColumnModel().getColumn(7).setPreferredWidth(100);  // Request Date

        // Color code status column (now column 6 instead of 7)
        requestTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (value != null) {
                    String status = value.toString();
                    switch (status) {
                        case "PENDING":
                            c.setForeground(Color.ORANGE);
                            c.setFont(c.getFont().deriveFont(Font.BOLD));
                            break;
                        case "APPROVED":
                            c.setForeground(new Color(0, 153, 0)); // Green
                            c.setFont(c.getFont().deriveFont(Font.BOLD));
                            break;
                        case "REJECTED":
                            c.setForeground(Color.RED);
                            c.setFont(c.getFont().deriveFont(Font.BOLD));
                            break;
                        default:
                            c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(requestTable);

        // Summary panel
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JLabel pendingLabel = new JLabel("Pending: 0");
        JLabel approvedLabel = new JLabel("Approved: 0");
        JLabel rejectedLabel = new JLabel("Rejected: 0");
        JLabel totalLabel = new JLabel("Total: 0");

        Font statFont = new Font("Arial", Font.BOLD, 12);
        pendingLabel.setFont(statFont);
        pendingLabel.setForeground(Color.ORANGE);
        approvedLabel.setFont(statFont);
        approvedLabel.setForeground(new Color(0, 153, 0));
        rejectedLabel.setFont(statFont);
        rejectedLabel.setForeground(Color.RED);
        totalLabel.setFont(statFont);

        summaryPanel.add(pendingLabel);
        summaryPanel.add(approvedLabel);
        summaryPanel.add(rejectedLabel);
        summaryPanel.add(totalLabel);

        // Event handlers for buttons
        refreshBtn.addActionListener(e -> {
            // Load remark requests from controller
            loadRemarkRequests(requestModel, pendingLabel, approvedLabel, rejectedLabel, totalLabel);
        });

        approveBtn.addActionListener(e -> {
            approveSelectedRequests(requestTable, requestModel);
            loadRemarkRequests(requestModel, pendingLabel, approvedLabel, rejectedLabel, totalLabel);
        });

        rejectBtn.addActionListener(e -> {
            rejectSelectedRequests(requestTable, requestModel);
            loadRemarkRequests(requestModel, pendingLabel, approvedLabel, rejectedLabel, totalLabel);
        });

        // Load initial data
        loadRemarkRequests(requestModel, pendingLabel, approvedLabel, rejectedLabel, totalLabel);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(summaryPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadRemarkRequests(DefaultTableModel model, JLabel pendingLabel, 
                               JLabel approvedLabel, JLabel rejectedLabel, JLabel totalLabel) {
        // Clear existing data
        model.setRowCount(0);

        // Call controller method to load data
        if (controller != null) {
            // Refresh data first
            controller.refreshAllData();

            // Use the controller's method to populate the table
            controller.loadRemarkRequestsToTable(model, pendingLabel, approvedLabel, rejectedLabel, totalLabel);
        } else {
            // Fallback to sample data if controller is not available
            System.err.println("LecturerController is null! Loading sample data...");
        }
    }
    private void approveSelectedRequests(JTable table, DefaultTableModel model) {
        List<String> selectedRequestIDs = new ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean isSelected = (Boolean) model.getValueAt(i, 0);
            if (isSelected != null && isSelected) {
                String requestID = (String) model.getValueAt(i, 1);
                selectedRequestIDs.add(requestID);
            }
        }

        if (selectedRequestIDs.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please select remark requests to approve", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (controller != null) {
            // Call controller to approve selected requests
            controller.approveSelectedRequests(selectedRequestIDs);

            // Update status in table
            for (int i = 0; i < model.getRowCount(); i++) {
                Boolean isSelected = (Boolean) model.getValueAt(i, 0);
                if (isSelected != null && isSelected) {
                    model.setValueAt("APPROVED", i, 7);
                }
            }

            JOptionPane.showMessageDialog(this, 
                "Approved " + selectedRequestIDs.size() + " remark request(s)", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Controller not available", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rejectSelectedRequests(JTable table, DefaultTableModel model) {
        List<String> selectedRequestIDs = new ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean isSelected = (Boolean) model.getValueAt(i, 0);
            if (isSelected != null && isSelected) {
                String requestID = (String) model.getValueAt(i, 1);
                selectedRequestIDs.add(requestID);
            }
        }

        if (selectedRequestIDs.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please select remark requests to reject", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (controller != null) {
            // Call controller to reject selected requests
            controller.rejectSelectedRequests(selectedRequestIDs);

            // Update status in table
            for (int i = 0; i < model.getRowCount(); i++) {
                Boolean isSelected = (Boolean) model.getValueAt(i, 0);
                if (isSelected != null && isSelected) {
                    model.setValueAt("REJECTED", i, 7);
                }
            }

            JOptionPane.showMessageDialog(this, 
                "Rejected " + selectedRequestIDs.size() + " remark request(s)", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Controller not available", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // HELPER METHODS
    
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
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(Color.DARK_GRAY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    
}
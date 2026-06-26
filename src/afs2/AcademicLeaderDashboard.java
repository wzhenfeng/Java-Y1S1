/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

public class AcademicLeaderDashboard extends JFrame {
    private String currentUserID;
    private JTabbedPane tabbedPane;
    private AcademicLeaderController controller;
    private JTable modulesTable;
    private DefaultTableModel modulesTableModel;
    private JTable assignmentTable;
    private DefaultTableModel assignmentTableModel;
    private JPanel statsPanel; // Store reference to stats panel
    
    public AcademicLeaderDashboard(String userID) {
        this.currentUserID = userID;
        this.controller = new AcademicLeaderController(userID);
        initUI();
    }
    
    private void initUI() {
        setTitle("APU AFS - Academic Leader Dashboard");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        //  HEADER 
        JPanel headerPanel = createHeaderPanel();
        
        // TABBED PANE 
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));
        
        // Module Management Tab
        tabbedPane.addTab("Module Management", createModuleManagementPanel());
        
        // Lecturer Assignment Tab
        tabbedPane.addTab("Lecturer Assignment", createLecturerAssignmentPanel());
        
        // Reports Tab
        tabbedPane.addTab("Reports", createReportsPanel());
        
        // Add components
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 204));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Left side: Title
        JLabel titleLabel = new JLabel("Academic Leader Dashboard");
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
    
    // MODULE MANAGEMENT 
    private JPanel createModuleManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = createModuleToolbar();
        
        // Create table
        String[] columnNames = {"Module Code", "Module Name", "Credits", "Semester", 
                               "Academic Year", "Status", "Assigned Lecturer"};
        modulesTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 2: // Credits
                    case 3: // Semester
                    case 4: // Academic Year
                        return Integer.class;
                    default:
                        return String.class;
                }
            }
        };
        
        modulesTable = new JTable(modulesTableModel);
        modulesTable.setFont(new Font("Arial", Font.PLAIN, 12));
        modulesTable.setRowHeight(25);
        modulesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        modulesTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Set column widths
        modulesTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        modulesTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        modulesTable.getColumnModel().getColumn(2).setPreferredWidth(70);
        modulesTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        modulesTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        modulesTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        modulesTable.getColumnModel().getColumn(6).setPreferredWidth(150);
        
        // Set table model in controller
        controller.setModulesTableModel(modulesTableModel);
        
        // Load initial data
        controller.refreshModulesTable();
        
        JScrollPane scrollPane = new JScrollPane(modulesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createModuleToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JButton createBtn = createToolbarButton("Create Module");
        JButton editBtn = createToolbarButton("Edit Module");
        JButton deleteBtn = createToolbarButton("Delete Module");
        JButton refreshBtn = createToolbarButton("Refresh");
        
        createBtn.addActionListener(e -> {
            controller.createModule(this);
            // Refresh both tables after creating module
            controller.refreshModulesTable();
            refreshAssignmentTable();
            updateStatistics();
        });
        
        editBtn.addActionListener(e -> {
            controller.editModule(this, modulesTable);
            // Refresh both tables after editing module
            controller.refreshModulesTable();
            refreshAssignmentTable();
            updateStatistics();
        });
        
        deleteBtn.addActionListener(e -> {
            controller.deleteModule(this, modulesTable);
            // Refresh both tables after deleting module
            controller.refreshModulesTable();
            refreshAssignmentTable();
            updateStatistics();
        });
        
        refreshBtn.addActionListener(e -> {
            controller.refreshModulesTable();
            refreshAssignmentTable();
            updateStatistics();
        });
        
        toolbar.add(createBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(refreshBtn);
        
        return toolbar;
    }
    
    // LECTURER ASSIGNMENT 
    private JPanel createLecturerAssignmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = createAssignmentToolbar();
        
        // Create assignment table
        String[] columnNames = {"Module Code", "Module Name", "Semester", "Year", 
                               "Current Lecturer", "Lecturer ID", "Status"};
        assignmentTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        assignmentTable = new JTable(assignmentTableModel);
        assignmentTable.setFont(new Font("Arial", Font.PLAIN, 12));
        assignmentTable.setRowHeight(25);
        assignmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        assignmentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Set column widths
        assignmentTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        assignmentTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        assignmentTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        assignmentTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        assignmentTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        assignmentTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        assignmentTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(assignmentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        // Statistics panel - store reference
        statsPanel = createStatisticsPanel();
        
        // Main content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(statsPanel, BorderLayout.SOUTH);
        
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        
        // Load initial data
        refreshAssignmentTable();
        updateStatistics();
        
        return panel;
    }
    
    private JPanel createAssignmentToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JButton assignBtn = createToolbarButton("Assign Lecturer");
        JButton removeBtn = createToolbarButton("Remove Assignment");
        JButton refreshBtn = createToolbarButton("Refresh");
        
        assignBtn.addActionListener(e -> {
            controller.showAssignLecturerDialog(this);
            // After assigning, refresh everything
            refreshAfterAssignmentChange();
        });
        
        removeBtn.addActionListener(e -> {
            controller.removeLecturerAssignment(this);
            // After removing, refresh everything
            refreshAfterAssignmentChange();
        });
        
        refreshBtn.addActionListener(e -> {
            refreshAfterAssignmentChange();
        });
        
        toolbar.add(assignBtn);
        toolbar.add(removeBtn);
        toolbar.add(refreshBtn);
        
        return toolbar;
    }
    
    // Method to refresh after assignment changes
    private void refreshAfterAssignmentChange() {
        // Reload modules from file
        ModuleDataHandler moduleHandler = ModuleDataHandler.getInstance();
        moduleHandler.loadModules();
        
        // Refresh both tables
        controller.refreshModulesTable();
        refreshAssignmentTable();
        updateStatistics();
        
        // Show success message
        JOptionPane.showMessageDialog(this,
            "Lecturer assignments updated successfully!",
            "Refresh Complete",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private JPanel createStatisticsPanel() {
        statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        updateStatistics(); // Initial update
        
        return statsPanel;
    }
    
    public void refreshAssignmentTable() {
        assignmentTableModel.setRowCount(0);
        
        // Get modules for current academic leader
        java.util.List<Module> modules = controller.getModulesForAssignment();
        
        for (Module module : modules) {
            // Get lecturer info
            String lecturerName = "Not Assigned";
            String lecturerID = "";
            String status = "Unassigned";
            
            if (module.getAssignedLecturerID() != null && !module.getAssignedLecturerID().isEmpty()) {
                UserDataHandler userHandler = UserDataHandler.getInstance();
                User lecturer = userHandler.getUserByID(module.getAssignedLecturerID());
                if (lecturer != null) {
                    lecturerName = lecturer.getName();
                    lecturerID = lecturer.getUserID();
                    status = "Assigned";
                }
            }
            
            assignmentTableModel.addRow(new Object[]{
                module.getModuleCode(),
                module.getModuleName(),
                module.getSemester(),
                module.getAcademicYear(),
                lecturerName,
                lecturerID,
                status
            });
        }
        
    }
    
    public void updateStatistics() {
        // Clear existing stats
        statsPanel.removeAll();
        
        // Get updated statistics
        int total = controller.getTotalModulesCount();
        int assigned = controller.getAssignedModulesCount();
        int unassigned = controller.getUnassignedModulesCount();
        
        // Create updated stat cards
        JPanel totalModulesCard = createStatCard("Total Modules", 
            String.valueOf(total), new Color(52, 152, 219));
        JPanel assignedCard = createStatCard("Assigned", 
            String.valueOf(assigned), new Color(46, 204, 113));
        JPanel unassignedCard = createStatCard("Unassigned", 
            String.valueOf(unassigned), new Color(241, 196, 15));
        
        statsPanel.add(totalModulesCard);
        statsPanel.add(assignedCard);
        statsPanel.add(unassignedCard);
        
        // Refresh the panel
        statsPanel.revalidate();
        statsPanel.repaint();
        
        System.out.println("Statistics updated - Total: " + total + 
                         ", Assigned: " + assigned + 
                         ", Unassigned: " + unassigned);
    }
    
    // REPORTS 
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel reportsPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        
        // Report cards (3 only as requested)
        JPanel enrollmentCard = createReportCard("Enrollment Report", 
            "View student enrollment statistics for your modules");
        JPanel gradesCard = createReportCard("Grade Distribution", 
            "Analyze grade distribution across assessments");
        JPanel performanceCard = createReportCard("Performance Analysis", 
            "Analyze student performance trends");
        
        enrollmentCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                controller.generateEnrollmentReport(AcademicLeaderDashboard.this);
            }
        });
        
        gradesCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                controller.generateGradeReport(AcademicLeaderDashboard.this);
            }
        });
        
        performanceCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                controller.generatePerformanceReport(AcademicLeaderDashboard.this);
            }
        });
        
        reportsPanel.add(enrollmentCard);
        reportsPanel.add(gradesCard);
        reportsPanel.add(performanceCard);
        
        panel.add(new JLabel("Analytical Reports", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(reportsPanel, BorderLayout.CENTER);
        
        return panel;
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
        
        // Add hover effect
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
    
    private JPanel createReportCard(String title, String description) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setBackground(Color.WHITE);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(240, 245, 255));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
            }
        });
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(0, 102, 204));
        
        JLabel descLabel = new JLabel("<html><div style='text-align: center;'>" + description + "</div></html>");
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setForeground(Color.DARK_GRAY);
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(descLabel);
        
        card.add(textPanel, BorderLayout.CENTER);
        
        return card;
    }
}
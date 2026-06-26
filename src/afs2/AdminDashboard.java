/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import javax.swing.table.TableColumn;

public class AdminDashboard extends JFrame {
    private String currentUserID;
    private JTabbedPane tabbedPane;
    private AdminController controller;
    private JTable userTable;
    private JTable lecturerAssignmentTable; 
    private JTable gradingSystemTable; 
    private JTable classCreationTable; 
    private DefaultTableModel userTableModel;
    private DefaultTableModel announcementTableModel;
    private DefaultTableModel lecturerAssignmentTableModel;
    private DefaultTableModel gradingSystemTableModel;
    private DefaultTableModel classCreationTableModel;
    
    public AdminDashboard(String userID) {
        this.currentUserID = userID;
        this.controller = new AdminController(userID);
        initUI();
    }
    
    private void initUI() {
        setTitle("APU AFS - Admin Dashboard");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 204));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Left side: Title
        JLabel titleLabel = new JLabel("Admin Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        // Right side: User info and Profile button
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userPanel.setOpaque(false);
        
        JLabel userLabel = new JLabel("User: " + currentUserID);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        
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
        userPanel.add(profileBtn);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);
        
        // TABBED PANE 
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));
        
        // User Management Tab
        tabbedPane.addTab("User Management", createUserManagementPanel());
        
        // Announcements Tab
        tabbedPane.addTab("Announcements", createAnnouncementsPanel());
        tabbedPane.addTab("Lecturer Assignment", createLecturerAssignmentPanel());
        tabbedPane.addTab("Grading System", createGradingSystemPanel());
        tabbedPane.addTab("Class Creation", createClassCreationPanel());
        
        // Add components
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void showProfileDialog() {
        ProfileDialog profileDialog = new ProfileDialog(this, currentUserID);
        profileDialog.setVisible(true);
    }
    
    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JButton addUserBtn = createToolbarButton("Add User");
        JButton editUserBtn = createToolbarButton("Edit User");
        JButton deleteUserBtn = createToolbarButton("Delete User");
        JButton refreshBtn = createToolbarButton("Refresh");
        
        // Add action listeners
        addUserBtn.addActionListener(e -> controller.addUser(this));
        editUserBtn.addActionListener(e -> controller.editUser(this, userTable));
        deleteUserBtn.addActionListener(e -> controller.deleteUser(this, userTable));
        refreshBtn.addActionListener(e -> controller.refreshUserTable());
        
        toolbar.add(addUserBtn);
        toolbar.add(editUserBtn);
        toolbar.add(deleteUserBtn);
        toolbar.add(refreshBtn);
        
        // Create table model and table
        String[] columnNames = {"User ID", "Name", "Role", "Email", "Status"};
        userTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        userTable = new JTable(userTableModel);
        userTable.setFont(new Font("Arial", Font.PLAIN, 12));
        userTable.setRowHeight(25);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Add mouse listener for double-click to edit
        userTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    controller.editUser(AdminDashboard.this, userTable);
                }
            }
        });
        
        // Set the table model in controller
        controller.setUserTableModel(userTableModel);
        
        // Load initial data
        controller.refreshUserTable();
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JButton createToolbarButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 12));
        button.setBackground(Color.WHITE);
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
    
    private JPanel createAnnouncementsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JButton newBtn = createToolbarButton("New Announcement");
        JButton editBtn = createToolbarButton("Edit");
        JButton deleteBtn = createToolbarButton("Delete");
        JButton refreshBtn = createToolbarButton("Refresh");

        // Create table model and table
        String[] columnNames = {"ID", "Title", "Posted By", "Post Date", "Expiry Date", "Priority"};
        announcementTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3 || columnIndex == 4) {
                    return LocalDate.class;
                }
                return String.class;
            }
        };

        JTable announcementTable = new JTable(announcementTableModel);
        announcementTable.setFont(new Font("Arial", Font.PLAIN, 12));
        announcementTable.setRowHeight(25);
        announcementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        announcementTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Set column widths
        announcementTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID
        announcementTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Title
        announcementTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Posted By
        announcementTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Post Date
        announcementTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Expiry Date
        announcementTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // Priority

        // Add action listeners
        newBtn.addActionListener(e -> controller.createNewAnnouncement(this));
        editBtn.addActionListener(e -> controller.editAnnouncement(this, announcementTable));
        deleteBtn.addActionListener(e -> controller.deleteAnnouncement(this, announcementTable));
        refreshBtn.addActionListener(e -> controller.refreshAnnouncementTable());

        toolbar.add(newBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(refreshBtn);

        // Set the table model in controller
        controller.setAnnouncementTableModel(announcementTableModel);

        // Load initial data
        controller.refreshAnnouncementTable();

        JScrollPane scrollPane = new JScrollPane(announcementTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
    
    // LECTURER ASSIGNMENT
    private JPanel createLecturerAssignmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JButton assignBtn = createToolbarButton("Assign Lecturer");
        JButton removeBtn = createToolbarButton("Remove Assignment");
        JButton refreshBtn = createToolbarButton("Refresh");
        
        assignBtn.addActionListener(e -> controller.assignLecturerToLeader(this));
        removeBtn.addActionListener(e -> controller.removeLecturerAssignment(this, lecturerAssignmentTable));
        refreshBtn.addActionListener(e -> controller.refreshLecturerAssignmentTable());
        
        toolbar.add(assignBtn);
        toolbar.add(removeBtn);
        toolbar.add(refreshBtn);
        
        // Create table
        String[] columnNames = {"Academic Leader ID", "Academic Leader", "Lecturer ID", "Lecturer Name", "Email"};
        lecturerAssignmentTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        lecturerAssignmentTable = new JTable(lecturerAssignmentTableModel);
        lecturerAssignmentTable.setFont(new Font("Arial", Font.PLAIN, 12));
        lecturerAssignmentTable.setRowHeight(25);
        lecturerAssignmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lecturerAssignmentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Set column widths
        lecturerAssignmentTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        lecturerAssignmentTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        lecturerAssignmentTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        lecturerAssignmentTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        lecturerAssignmentTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        
        // Set table model in controller
        controller.setLecturerAssignmentTableModel(lecturerAssignmentTableModel);
        
        // Load initial data
        controller.refreshLecturerAssignmentTable();
        
        JScrollPane scrollPane = new JScrollPane(lecturerAssignmentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    // GRADING SYSTEM 
    private JPanel createGradingSystemPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JButton addBtn = createToolbarButton("Add Grade");
        JButton editBtn = createToolbarButton("Edit");
        JButton deleteBtn = createToolbarButton("Delete");
        JButton refreshBtn = createToolbarButton("Refresh");
        
        // Add action listeners - FIX THESE LINES
        addBtn.addActionListener(e -> controller.addGradingEntry(this));
        editBtn.addActionListener(e -> controller.editGradingEntry(this, gradingSystemTable));
        deleteBtn.addActionListener(e -> controller.deleteGradingEntry(this, gradingSystemTable));
        refreshBtn.addActionListener(e -> controller.refreshGradingSystemTable());
        
        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(refreshBtn);
        
        // Create table
        String[] columnNames = {"Grade", "Min Marks", "Max Marks", "Grade Points", "Description"};
        gradingSystemTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0 -> String.class;
                    case 1 -> Integer.class;
                    case 2 -> Integer.class;
                    case 3 -> Double.class;
                    case 4 -> String.class;
                    default -> Object.class;
                }; 
            }
        };
        
        gradingSystemTable = new JTable(gradingSystemTableModel);
        gradingSystemTable.setFont(new Font("Arial", Font.PLAIN, 12));
        gradingSystemTable.setRowHeight(25);
        gradingSystemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gradingSystemTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Set column widths
        gradingSystemTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        gradingSystemTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        gradingSystemTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        gradingSystemTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        gradingSystemTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        
        // Set table model in controller
        controller.setGradingSystemTableModel(gradingSystemTableModel);
        
        // Load initial data
        controller.refreshGradingSystemTable();
        
        JScrollPane scrollPane = new JScrollPane(gradingSystemTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    //CLASS CREATION 
    private JPanel createClassCreationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JButton createBtn = createToolbarButton("Create Class");
        JButton editBtn = createToolbarButton("Edit");
        JButton deleteBtn = createToolbarButton("Delete");
        JButton refreshBtn = createToolbarButton("Refresh");
        
        createBtn.addActionListener(e -> controller.createNewClass(this));
        editBtn.addActionListener(e -> controller.editClass(this, classCreationTable));
        deleteBtn.addActionListener(e -> controller.deleteClass(this, classCreationTable));
        refreshBtn.addActionListener(e -> controller.refreshClassCreationTable());
        
        toolbar.add(createBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(refreshBtn);
        
        // Create table
        String[] columnNames = {"Class ID", "Module Code", "Module Name", "Lecturer", "Schedule", "Room", "Max Students", "Enrolled", "Status"};
        classCreationTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 6: // Max Students
                    case 7: // Enrolled
                        return Integer.class;
                    default:
                        return String.class;
                }
            }
        };
        
        classCreationTable = new JTable(classCreationTableModel);
        classCreationTable.setFont(new Font("Arial", Font.PLAIN, 12));
        classCreationTable.setRowHeight(25);
        classCreationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        classCreationTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
    
        // Set column widths
        classCreationTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        classCreationTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        classCreationTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        classCreationTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        classCreationTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        classCreationTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        classCreationTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        classCreationTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        classCreationTable.getColumnModel().getColumn(8).setPreferredWidth(80);
        
        
        // Set table model in controller
        controller.setClassCreationTableModel(classCreationTableModel);
        
        // Load initial data
        controller.refreshClassCreationTable();
        
        JScrollPane scrollPane = new JScrollPane(classCreationTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
}
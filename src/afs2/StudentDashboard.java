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
import javax.swing.table.DefaultTableCellRenderer;

public class StudentDashboard extends JFrame {
    private String currentUserID;
    private JTabbedPane tabbedPane;
    private StudentController controller;
    private JTable classesTable;
    private DefaultTableModel classesTableModel;
    private JTable gradesTable;
    private DefaultTableModel gradesTableModel;
    private JPanel statsPanel;
    private JTable feedbackTable;
    private JScrollPane feedbackScrollPane;
    private JPanel feedbackTablePanel;
    private JPanel feedbackMainPanel;
    
    public StudentDashboard(String userID) {
        this.currentUserID = userID;
        this.controller = new StudentController(userID);
        initUI();
    }
    
    private void initUI() {
        setTitle("APU AFS - Student Dashboard");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // HEADER 
        JPanel headerPanel = createHeaderPanel();
        
        // TABBED PANE 
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));
        
        // Class Registration Tab
        tabbedPane.addTab("Class Registration", createClassRegistrationPanel());
        
        // Grades & Results Tab
        tabbedPane.addTab("Results", createGradesPanel());
        
        // Feedback Tab
        tabbedPane.addTab("Feedback", createFeedbackPanel());
        
        // Remark Requests Tab
        tabbedPane.addTab("Remark Request", createRemarkPanel());
        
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
        JLabel titleLabel = new JLabel("Student Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        // Right side: User info and Profile button
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userPanel.setOpaque(false);
        
        JLabel userLabel = new JLabel("Student: " + currentUserID);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        
        // Announcement Button
        JButton announcementBtn = new JButton("Announcements");
        announcementBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        announcementBtn.setBackground(new Color(255, 193, 7)); // Yellow color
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
    
    // CLASS REGISTRATION 
    private JPanel createClassRegistrationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = createClassToolbar();
        
        // Create classes table
        String[] columnNames = {"Select", "Class ID", "Module", "Lecturer", "Schedule", 
                               "Room", "Capacity", "Enrolled", "Status"};
        classesTableModel = new DefaultTableModel(columnNames, 0) {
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
        
        classesTable = new JTable(classesTableModel);
        classesTable.setFont(new Font("Arial", Font.PLAIN, 12));
        classesTable.setRowHeight(25);
        classesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        classesTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Set column widths
        classesTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        classesTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        classesTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        classesTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        classesTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        classesTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        classesTable.getColumnModel().getColumn(6).setPreferredWidth(70);
        classesTable.getColumnModel().getColumn(7).setPreferredWidth(70);
        classesTable.getColumnModel().getColumn(8).setPreferredWidth(70);
        
        JScrollPane scrollPane = new JScrollPane(classesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        // Stats panel
        statsPanel = createStatisticsPanel();
        
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(statsPanel, BorderLayout.SOUTH);
        
        // Load initial data
        refreshClassesTable();
        updateStatistics();
        
        return panel;
    }
    
    private JPanel createClassToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JButton registerBtn = createToolbarButton("Register Selected");
        JButton viewMyClassesBtn = createToolbarButton("View My Classes");
        JButton refreshBtn = createToolbarButton("Refresh");
        
        registerBtn.addActionListener(e -> {
            controller.registerForClasses(this);
            refreshClassesTable();
            updateStatistics();
        });
        
        viewMyClassesBtn.addActionListener(e -> {
            controller.viewRegisteredClasses(this);
        });
        
        refreshBtn.addActionListener(e -> {
            controller.refreshAllData();
            refreshClassesTable();
            updateStatistics();
        });
        
        toolbar.add(registerBtn);
        toolbar.add(viewMyClassesBtn);
        toolbar.add(refreshBtn);
        
        return toolbar;
    }
    
    // GRADES & RESULTS 
    private JPanel createGradesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = createGradesToolbar();
        
        // Create grades table
        String[] columnNames = {"Assessment", "Class", "Marks", "Grade", "Feedback", 
                               "Weightage", "Date", "Status"};
        gradesTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        gradesTable = new JTable(gradesTableModel);
        gradesTable.setFont(new Font("Arial", Font.PLAIN, 12));
        gradesTable.setRowHeight(25);
        gradesTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Set column widths
        gradesTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        gradesTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        gradesTable.getColumnModel().getColumn(2).setPreferredWidth(70);
        gradesTable.getColumnModel().getColumn(3).setPreferredWidth(50);
        gradesTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        gradesTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        gradesTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        gradesTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        
        // Color code grade column
        gradesTable.getColumnModel().getColumn(3).setCellRenderer(new GradeCellRenderer());
        
        JScrollPane scrollPane = new JScrollPane(gradesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        // Average score panel
        JPanel averagePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        averagePanel.setBorder(BorderFactory.createTitledBorder("Overall Performance"));
        JLabel averageLabel = new JLabel("Loading...");
        averageLabel.setFont(new Font("Arial", Font.BOLD, 14));
        averagePanel.add(averageLabel);
        
        // Load grades data
        loadGradesData(averageLabel);
        
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(averagePanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createGradesToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JButton remarkBtn = createToolbarButton("Send Remark Request");
        JButton refreshBtn = createToolbarButton("Refresh Grades");

        
        remarkBtn.addActionListener(e -> {
            controller.sendRemarkRequest(this);
        });
        
        refreshBtn.addActionListener(e -> {
            controller.refreshAllData();
            // Recreate the grades panel to refresh data
            int selectedIndex = tabbedPane.getSelectedIndex();
            tabbedPane.setComponentAt(1, createGradesPanel());
            tabbedPane.setSelectedIndex(selectedIndex);
        });

        toolbar.add(remarkBtn);
        toolbar.add(refreshBtn);
        
        return toolbar;
    }
    
    // FEEDBACK 
    private JPanel createFeedbackPanel() {
        feedbackMainPanel = new JPanel(new BorderLayout());
        feedbackMainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
        // Create top panel for button
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JButton feedbackBtn = new JButton("Provide New Feedback");
        feedbackBtn.setFont(new Font("Arial", Font.BOLD, 12));
        feedbackBtn.setBackground(new Color(0, 102, 204));
        feedbackBtn.setForeground(Color.BLACK);
        feedbackBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        feedbackBtn.setFocusPainted(false);
        feedbackBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        feedbackBtn.addActionListener(e -> {
            // Store a reference to the current panel
            Component currentPanel = SwingUtilities.getWindowAncestor(feedbackMainPanel);

            controller.provideFeedback((JFrame) currentPanel);

            // Add a small delay to ensure data is saved, then refresh
            SwingUtilities.invokeLater(() -> {
                refreshFeedbackTable();
                System.out.println("Table refreshed after feedback submission");
            });
        });

        // Add hover effects
        feedbackBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                feedbackBtn.setBackground(new Color(0, 122, 255));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                feedbackBtn.setBackground(new Color(0, 102, 204));
            }
        });

        topPanel.add(feedbackBtn);

        // Create table panel for sent feedback
        feedbackTablePanel = new JPanel(new BorderLayout());
        feedbackTablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1),
            "Your Sent Feedback to Lecturers"
        ));

        // Load initial data
        refreshFeedbackTable();

        // Add refresh button
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Arial", Font.PLAIN, 11));
        refreshBtn.addActionListener(e -> refreshFeedbackTable());
        topPanel.add(refreshBtn);

        // Add components to main panel
        feedbackMainPanel.add(topPanel, BorderLayout.NORTH);
        feedbackMainPanel.add(feedbackTablePanel, BorderLayout.CENTER);

        return feedbackMainPanel;
    }

    // Method to load feedback data from controller
    private Object[][] loadFeedbackData() {
        try {
            // Get feedback for current student
            List<FeedbackComment> feedbackList = controller.getFeedbackForStudent(currentUserID);

            if (feedbackList == null || feedbackList.isEmpty()) {
                return new Object[0][0];
            }

            // Sort by date (newest first)
            feedbackList.sort((f1, f2) -> f2.getDate().compareTo(f1.getDate()));

            Object[][] data = new Object[feedbackList.size()][5];
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            for (int i = 0; i < feedbackList.size(); i++) {
                FeedbackComment feedback = feedbackList.get(i);

                // Get lecturer name from controller
                String lecturerName = controller.getLecturerName(feedback.getLecturerID());
                if (lecturerName == null) {
                    lecturerName = feedback.getLecturerID();
                }

                // Truncate feedback if too long
                String feedbackText = feedback.getComment();
                if (feedbackText.length() > 100) {
                    feedbackText = feedbackText.substring(0, 97) + "...";
                }

                data[i][0] = feedback.getDate().format(formatter);
                data[i][1] = lecturerName;
                data[i][2] = feedback.getClassID();
                data[i][3] = feedbackText;
                data[i][4] = feedback.getCommentID();
            }

            return data;
        } catch (Exception e) {
            e.printStackTrace();
            return new Object[0][0];
        }
    }

    // Method to refresh the table
    private void refreshFeedbackTable() {
        // Clear the table panel
        feedbackTablePanel.removeAll();

        // Load fresh data
        Object[][] data = loadFeedbackData();

        if (data.length == 0) {
            // Show message when no data
            JLabel noDataLabel = new JLabel("No feedback sent yet. Click the button above to provide feedback.");
            noDataLabel.setHorizontalAlignment(SwingConstants.CENTER);
            noDataLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            noDataLabel.setForeground(Color.GRAY);
            feedbackTablePanel.add(noDataLabel, BorderLayout.CENTER);
        } else {
            // Create table with data
            String[] columnNames = {"Date", "Lecturer", "Class", "Feedback", "Feedback ID"};
            feedbackTable = new JTable(data, columnNames) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false; // Make table non-editable
                }
            };

            // Configure table appearance
            feedbackTable.setRowHeight(25);
            feedbackTable.setFont(new Font("Arial", Font.PLAIN, 12));
            feedbackTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
            feedbackTable.getTableHeader().setBackground(new Color(240, 240, 240));
            feedbackTable.setShowGrid(true);
            feedbackTable.setGridColor(Color.LIGHT_GRAY);
            feedbackTable.setSelectionBackground(new Color(220, 240, 255));

            // Make feedback column wrap text
            feedbackTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    JTextArea textArea = new JTextArea(value != null ? value.toString() : "");
                    textArea.setLineWrap(true);
                    textArea.setWrapStyleWord(true);
                    textArea.setFont(table.getFont());
                    textArea.setOpaque(true);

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

            // Set column widths
            feedbackTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Date
            feedbackTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Lecturer
            feedbackTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Class
            feedbackTable.getColumnModel().getColumn(3).setPreferredWidth(300); // Feedback
            feedbackTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Feedback ID

            // Wrap table in scroll pane
            feedbackScrollPane = new JScrollPane(feedbackTable);
            feedbackScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            feedbackScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

            feedbackTablePanel.add(feedbackScrollPane, BorderLayout.CENTER);
        }

        // Refresh the panel
        feedbackTablePanel.revalidate();
        feedbackTablePanel.repaint();

        // Also refresh the main panel to ensure visibility
        if (feedbackMainPanel != null) {
            feedbackMainPanel.revalidate();
            feedbackMainPanel.repaint();
        }
    }
    
    // HELPER METHODS
    
    private JPanel createStatisticsPanel() {
        statsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        updateStatistics(); // Initial update
        
        return statsPanel;
    }
    
    public void refreshClassesTable() {
        classesTableModel.setRowCount(0);
        
        // Get all available classes
        ClassDataHandler classHandler = ClassDataHandler.getInstance();
        java.util.List<ClassEntity> allClasses = classHandler.getAllClasses();
        
        // Get student's registered classes
        StudentClassDataHandler studentClassHandler = StudentClassDataHandler.getInstance();
        java.util.List<String> registeredClasses = studentClassHandler.getClassesForStudent(currentUserID);
        
        for (ClassEntity cls : allClasses) {
            // Check if class is available and not already registered
            if (cls.isActive() && 
                cls.getCurrentEnrollment() < cls.getMaxStudents() &&
                !registeredClasses.contains(cls.getClassID())) {
                
                // Get module name
                ModuleDataHandler moduleHandler = ModuleDataHandler.getInstance();
                Module module = moduleHandler.getModuleByCode(cls.getModuleCode());
                String moduleName = module != null ? module.getModuleName() : cls.getModuleCode();
                
                // Get lecturer name
                UserDataHandler userHandler = UserDataHandler.getInstance();
                User lecturer = userHandler.getUserByID(cls.getLecturerID());
                String lecturerName = lecturer != null ? lecturer.getName() : cls.getLecturerID();
                
                classesTableModel.addRow(new Object[]{
                    false, // Checkbox
                    cls.getClassID(),
                    moduleName,
                    lecturerName,
                    cls.getSchedule(),
                    cls.getRoom(),
                    cls.getMaxStudents(),
                    cls.getCurrentEnrollment(),
                    "Available"
                });
            }
        }
    }
    
    public void updateStatistics() {
        // Clear existing stats
        statsPanel.removeAll();
        
        // Get statistics from controller
        int totalClasses = controller.getTotalClassesCount();
        int activeClasses = controller.getActiveClassesCount();
        int totalAssessments = controller.getTotalAssessmentsCount();
        int gradedAssessments = controller.getGradedAssessmentsCount();
        
        // Create stat cards
        JPanel totalClassesCard = createStatCard("My Classes", 
            String.valueOf(totalClasses), new Color(52, 152, 219));
        JPanel activeClassesCard = createStatCard("Active Classes", 
            String.valueOf(activeClasses), new Color(46, 204, 113));
        JPanel totalAssessmentsCard = createStatCard("Total Assessments", 
            String.valueOf(totalAssessments), new Color(155, 89, 182));
        JPanel gradedCard = createStatCard("Graded", 
            String.valueOf(gradedAssessments), new Color(241, 196, 15));
        
        statsPanel.add(totalClassesCard);
        statsPanel.add(activeClassesCard);
        statsPanel.add(totalAssessmentsCard);
        statsPanel.add(gradedCard);
        
        // Refresh the panel
        statsPanel.revalidate();
        statsPanel.repaint();
    }
    
    private void loadGradesData(JLabel averageLabel) {
        gradesTableModel.setRowCount(0);
        
        // Get grades from controller
        GradeDataHandler gradeHandler = GradeDataHandler.getInstance();
        java.util.List<Grade> grades = gradeHandler.getGradesByStudent(currentUserID);
        
        double totalMarks = 0;
        double totalMaxMarks = 0;
        
        for (Grade grade : grades) {
            AssessmentDataHandler assessmentHandler = AssessmentDataHandler.getInstance();
            Assessment assessment = assessmentHandler.getAssessmentByID(grade.getAssessmentID());
            
            if (assessment != null) {
                // Get class details
                ClassDataHandler classHandler = ClassDataHandler.getInstance();
                ClassEntity cls = classHandler.getClassByID(assessment.getClassID());
                String className = cls != null ? cls.getClassID() : assessment.getClassID();
                
                // Calculate percentage
                double percentage = assessment.getTotalMarks() > 0 ? 
                    (grade.getMarks() / assessment.getTotalMarks()) * 100 : 0;
                
                // Add to table
                gradesTableModel.addRow(new Object[]{
                    assessment.getTitle(),
                    className,
                    String.format("%.1f/%.1f", grade.getMarks(), assessment.getTotalMarks()),
                    grade.getGrade(),
                    grade.getFeedback(),
                    String.format("%.1f%%", assessment.getWeightage()),
                    grade.getGradedDate().toString(),
                    percentage >= 50 ? "Passed" : "Failed"
                });
                
                // Update totals for average
                totalMarks += grade.getMarks();
                totalMaxMarks += assessment.getTotalMarks();
            }
        }
        
        // Update average label
        double averagePercentage = totalMaxMarks > 0 ? (totalMarks / totalMaxMarks) * 100 : 0;
        averageLabel.setText(String.format("Average Score: %.1f%% | Total Grades: %d", 
            averagePercentage, grades.size()));
        
        // Color code based on performance
        if (averagePercentage >= 80) {
            averageLabel.setForeground(new Color(46, 204, 113)); // Green
        } else if (averagePercentage >= 60) {
            averageLabel.setForeground(new Color(241, 196, 15)); // Yellow
        } else {
            averageLabel.setForeground(new Color(231, 76, 60)); // Red
        }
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
    
    // Custom cell renderer for grade column
    class GradeCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null) {
                String grade = value.toString();
                switch (grade.toUpperCase()) {
                    case "A+":
                    case "A":
                        c.setForeground(new Color(0, 128, 0)); // Green
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                        break;
                    case "B+":
                    case "B":
                        c.setForeground(new Color(0, 102, 204)); // Blue
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                        break;
                    case "C+":
                    case "C":
                        c.setForeground(Color.ORANGE);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                        break;
                    case "D":
                        c.setForeground(new Color(255, 102, 0)); // Dark orange
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                        break;
                    case "F":
                        c.setForeground(Color.RED);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                        break;
                    default:
                        c.setForeground(Color.BLACK);
                }
            }
            return c;
        }
    }
    
    private JPanel createRemarkPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create title
        JLabel titleLabel = new JLabel("Your Remark Requests", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(153, 0, 0));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Create table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Table column names
        String[] columnNames = {
            "Request ID", 
            "Date", 
            "Lecturer", 
            "Assessment", 
            "Status"
        };

        // Load remark request data
        Object[][] data = loadRemarkRequestData();

        // Create table
        JTable remarkTable = new JTable(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only table
            }
        };

        // Configure table appearance
        remarkTable.setRowHeight(30);
        remarkTable.setFont(new Font("Arial", Font.PLAIN, 12));
        remarkTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        remarkTable.getTableHeader().setBackground(new Color(240, 240, 240));
        remarkTable.getTableHeader().setPreferredSize(new Dimension(0, 35));
        remarkTable.setShowGrid(true);
        remarkTable.setGridColor(Color.LIGHT_GRAY);
        remarkTable.setSelectionBackground(new Color(255, 230, 230));
        remarkTable.setSelectionForeground(Color.BLACK);

        // Set column widths
        remarkTable.getColumnModel().getColumn(0).setPreferredWidth(100);  // Request ID
        remarkTable.getColumnModel().getColumn(1).setPreferredWidth(120);  // Date
        remarkTable.getColumnModel().getColumn(2).setPreferredWidth(150);  // Lecturer
        remarkTable.getColumnModel().getColumn(3).setPreferredWidth(200);  // Assessment
        remarkTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // Status

        // Color code status column
        remarkTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (value != null) {
                    String status = value.toString();
                    if (status.equals("PENDING")) {
                        c.setForeground(Color.ORANGE);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if (status.equals("APPROVED")) {
                        c.setForeground(new Color(0, 128, 0)); // Green
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if (status.equals("REJECTED")) {
                        c.setForeground(Color.RED);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    }
                }

                return c;
            }
        });

        // Wrap table in scroll pane
        JScrollPane scrollPane = new JScrollPane(remarkTable);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Add no remark requests message if table is empty
        if (data.length == 0) {
            JLabel noDataLabel = new JLabel("No remark requests found.");
            noDataLabel.setHorizontalAlignment(SwingConstants.CENTER);
            noDataLabel.setFont(new Font("Arial", Font.ITALIC, 14));
            noDataLabel.setForeground(Color.GRAY);
            tablePanel.add(noDataLabel, BorderLayout.CENTER);
        }

        panel.add(tablePanel, BorderLayout.CENTER);

        return panel;
    }

    // Method to load real remark request data
    private Object[][] loadRemarkRequestData() {
        try {
            // Get remark requests for current student
            List<RemarkRequest> remarkRequests = new ArrayList<>();

            // Try to get data from controller if available
            if (controller != null) {
                // Assuming you have a method in controller to get remark requests
                remarkRequests = controller.getRemarkRequestsForStudent(currentUserID);
            } else {
                // Fallback: Try to load directly from file
                RemarkRequestDataHandler handler = RemarkRequestDataHandler.getInstance();
                handler.loadRemarkRequests();
                remarkRequests = handler.getRemarkRequestsByStudent(currentUserID);
            }

            if (remarkRequests == null || remarkRequests.isEmpty()) {
                return new Object[0][0];
            }

            // Sort by date (newest first)
            remarkRequests.sort((r1, r2) -> r2.getRequestDate().compareTo(r1.getRequestDate()));

            Object[][] data = new Object[remarkRequests.size()][5];

            for (int i = 0; i < remarkRequests.size(); i++) {
                RemarkRequest request = remarkRequests.get(i);

                // Format date (only date part, not time)
                String dateStr = request.getRequestDate().toLocalDate().toString();

                // Get lecturer ID
                String lecturerID = request.getLecturerID();

                // Get assessment ID
                String assessmentID = request.getAssessmentID();

                data[i][0] = request.getRemarkID();
                data[i][1] = dateStr;
                data[i][2] = lecturerID;  // Shows lecturer ID
                data[i][3] = assessmentID; // Shows assessment ID
                data[i][4] = request.getStatus().toString();
            }

            return data;

        } catch (Exception e) {
            e.printStackTrace();
            return new Object[0][0];
        }
    }

}
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminController {

    private UserDataHandler userHandler;
    private AnnouncementDataHandler announcementHandler;
    private ModuleDataHandler moduleHandler;
    private ClassDataHandler classHandler;
    private GradingSystemDataHandler gradingHandler;
    private DefaultTableModel userTableModel;
    private DefaultTableModel announcementTableModel;
    private DefaultTableModel lecturerAssignmentTableModel;
    private DefaultTableModel gradingSystemTableModel;
    private DefaultTableModel classCreationTableModel;
    private String currentUserID;

    public AdminController(String currentUserID) {
        this.userHandler = UserDataHandler.getInstance();
        this.announcementHandler = AnnouncementDataHandler.getInstance();
        this.moduleHandler = ModuleDataHandler.getInstance();
        this.classHandler = ClassDataHandler.getInstance();
        this.gradingHandler = GradingSystemDataHandler.getInstance();
        this.currentUserID = currentUserID;
    }

    public void setUserTableModel(DefaultTableModel model) {
        this.userTableModel = model;
    }

    public void refreshUserTable() {
        if (userTableModel == null) {
            return;
        }

        // Clear the table
        userTableModel.setRowCount(0);

        // Reload data from file
        userHandler.loadUsers();
        List<User> users = userHandler.getAllUsers();

        // Add refreshed data to table
        for (User user : users) {
            Object[] rowData = {
                user.getUserID(),
                user.getName(),
                user.getRole(),
                user.getEmail(),
                "Active"
            };
            userTableModel.addRow(rowData);
        }
    }

    private String getRolePrefix(String role) {
        if (role == null) {
            return "USR";
        }

        switch (role.toUpperCase()) {
            case "ADMIN":
                return "ADM";
            case "ACADEMIC_LEADER":
                return "AL";
            case "LECTURER":
                return "LEC";
            case "STUDENT":
                return "TP";
            default:
                return "USR"; // Default prefix for unknown roles
        }
    }

    public void addUser(JFrame parent) {
        // Create a dialog for adding new user
        JDialog addUserDialog = new JDialog(parent, "Add New User", true);
        addUserDialog.setSize(400, 350);
        addUserDialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // User ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("User ID:"), gbc);
        JTextField userIdField = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(userIdField, gbc);

        // Name
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Name:"), gbc);
        JTextField nameField = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(nameField, gbc);

        // Role
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Role:"), gbc);
        String[] roles = {"ADMIN", "ACADEMIC_LEADER", "LECTURER", "STUDENT"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        gbc.gridx = 1;
        gbc.gridy = 2;
        formPanel.add(roleCombo, gbc);

        // Email
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Email:"), gbc);
        JTextField emailField = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 3;
        formPanel.add(emailField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("Password:"), gbc);
        JPasswordField passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 4;
        formPanel.add(passwordField, gbc);

        // Confirm Password
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("Confirm Password:"), gbc);
        JPasswordField confirmPasswordField = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 5;
        formPanel.add(confirmPasswordField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            // Validate and save user
            String userId = userIdField.getText().trim();
            String name = nameField.getText().trim();
            String role = (String) roleCombo.getSelectedItem();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            // Validation
            if (userId.isEmpty() || name.isEmpty() || email.isEmpty()
                    || password.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(addUserDialog,
                        "Please fill in all fields!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(addUserDialog,
                        "Passwords do not match!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
// Force User ID to uppercase and check if original was lowercase
            String userIdUpper = userId.toUpperCase();
            if (!userId.equals(userIdUpper)) {
                JOptionPane.showMessageDialog(addUserDialog,
                        "User ID must be in CAPITAL LETTERS!\n"
                        + "Please use: " + userIdUpper + " instead of " + userId,
                        "Invalid User ID",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String requiredPrefix = getRolePrefix(role);
            int prefixLength = requiredPrefix.length();
            int expectedLength = (requiredPrefix.equals("AL") || requiredPrefix.equals("TP")) ? 8 : 9;

            // Check if User ID starts with correct prefix
            if (!userId.startsWith(requiredPrefix)) {
                JOptionPane.showMessageDialog(addUserDialog,
                        "User ID for " + role + " must start with: " + requiredPrefix + "\n"
                        + "Example: " + requiredPrefix + "123456",
                        "Invalid User ID",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check total length
            if (userId.length() != expectedLength) {
                JOptionPane.showMessageDialog(addUserDialog,
                        "User ID for " + role + " must be " + expectedLength + " characters\n"
                        + requiredPrefix + " (prefix) + 6 digits\n"
                        + "Example: " + requiredPrefix + "123456",
                        "Invalid User ID",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if last 6 characters are digits
            String numericPart = userId.substring(prefixLength);
            if (!numericPart.matches("\\d{6}")) {
                JOptionPane.showMessageDialog(addUserDialog,
                        "Last 6 characters must be numbers\n"
                        + "Example: " + requiredPrefix + "123456",
                        "Invalid User ID",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if user ID already exists
            if (userHandler.getUserByID(userId) != null) {
                JOptionPane.showMessageDialog(addUserDialog,
                        "User ID already exists!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Create new user
            User newUser = new User(userId, password, role, name, email, null);

            // Save to file
            boolean success = userHandler.addUser(newUser);

            if (success) {
                JOptionPane.showMessageDialog(addUserDialog,
                        "User added successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                addUserDialog.dispose();
                refreshUserTable(); // Refresh the table
            } else {
                JOptionPane.showMessageDialog(addUserDialog,
                        "Failed to add user!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> addUserDialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        addUserDialog.add(mainPanel);
        addUserDialog.setVisible(true);
    }

    public void editUser(JFrame parent, JTable userTable) {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent,
                    "Please select a user to edit!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String userId = (String) userTable.getValueAt(selectedRow, 0);
        User user = userHandler.getUserByID(userId);

        if (user == null) {
            JOptionPane.showMessageDialog(parent,
                    "User not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create edit dialog
        JDialog editUserDialog = new JDialog(parent, "Edit User", true);
        editUserDialog.setSize(400, 300);
        editUserDialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // User ID (read-only)
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("User ID:"), gbc);
        JTextField userIdField = new JTextField(user.getUserID());
        userIdField.setEditable(false);
        userIdField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(userIdField, gbc);

        // Name
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Name:"), gbc);
        JTextField nameField = new JTextField(user.getName());
        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Role:"), gbc);
        JTextField roleField = new JTextField(user.getRole());
        roleField.setEditable(false);
        roleField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1;
        gbc.gridy = 2;
        formPanel.add(roleField, gbc);

        // Email
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Email:"), gbc);
        JTextField emailField = new JTextField(user.getEmail());
        gbc.gridx = 1;
        gbc.gridy = 3;
        formPanel.add(emailField, gbc);

        // Add note about what can be edited
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JLabel noteLabel = new JLabel("Note: Only name and email can be edited");
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        noteLabel.setForeground(Color.GRAY);
        formPanel.add(noteLabel, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(editUserDialog,
                        "Please fill in all fields!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate email format (basic check)
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(editUserDialog,
                        "Please enter a valid email address!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Update user - ONLY name and email
            user.setName(name);
            user.setEmail(email);
            // Role is NOT changed

            // Save to file
            boolean success = userHandler.updateUser(user);

            if (success) {
                JOptionPane.showMessageDialog(editUserDialog,
                        "User updated successfully!\n"
                        + "Name: " + name + "\n"
                        + "Email: " + email,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                editUserDialog.dispose();
                refreshUserTable(); // Refresh the table
            } else {
                JOptionPane.showMessageDialog(editUserDialog,
                        "Failed to update user!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> editUserDialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        editUserDialog.add(mainPanel);
        editUserDialog.setVisible(true);
    }

    public void deleteUser(JFrame parent, JTable userTable) {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent,
                    "Please select a user to delete!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String userId = (String) userTable.getValueAt(selectedRow, 0);
        String userName = (String) userTable.getValueAt(selectedRow, 1);

        // Prevent deleting current user
        if (userId.equals(currentUserID)) {
            JOptionPane.showMessageDialog(parent,
                    "You cannot delete your own account!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parent,
                "Are you sure you want to delete user:\n"
                + "ID: " + userId + "\n"
                + "Name: " + userName + "\n\n"
                + "This action cannot be undone!",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // Delete from file
            boolean success = userHandler.deleteUser(userId);

            if (success) {
                JOptionPane.showMessageDialog(parent,
                        "User deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                refreshUserTable(); // Refresh the table
            } else {
                JOptionPane.showMessageDialog(parent,
                        "Failed to delete user!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshAnnouncementTable() {
        if (announcementTableModel == null) {
            return;
        }

        // Clear the table
        announcementTableModel.setRowCount(0);

        // Reload data from file
        List<Announcement> announcements = announcementHandler.getAllAnnouncements();

        // Add refreshed data to table
        for (Announcement announcement : announcements) {
            Object[] rowData = {
                announcement.getAnnouncementID(),
                announcement.getTitle(),
                announcement.getPostedBy(),
                announcement.getPostDate(),
                announcement.getExpiryDate(),
                announcement.getPriorityString()
            };
            announcementTableModel.addRow(rowData);
        }
    }

    public void setAnnouncementTableModel(DefaultTableModel model) {
        this.announcementTableModel = model;
    }

    public void createNewAnnouncement(JFrame parent) {
        JDialog announcementDialog = new JDialog(parent, "Create New Announcement", true);
        announcementDialog.setSize(700, 500); // Wider dialog
        announcementDialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel headerLabel = new JLabel("Create New Announcement");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setForeground(new Color(0, 102, 204));
        headerPanel.add(headerLabel, BorderLayout.WEST);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Title - Wider field
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Title*:"), gbc);
        JTextField titleField = new JTextField(40); // Wider text field
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(titleField, gbc);

        // Priority
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Priority*:"), gbc);
        String[] priorities = {"HIGH", "MEDIUM", "LOW"};
        JComboBox<String> priorityCombo = new JComboBox<>(priorities);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        formPanel.add(priorityCombo, gbc);

        // Expiry Date
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Expiry Date*:"), gbc);
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JTextField expiryDateField = new JTextField(15);
        expiryDateField.setText(LocalDate.now().plusDays(7).toString());
        JLabel formatLabel = new JLabel("(YYYY-MM-DD)");
        formatLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        formatLabel.setForeground(Color.GRAY);
        datePanel.add(expiryDateField);
        datePanel.add(formatLabel);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formPanel.add(datePanel, gbc);

        // Content - Larger text area
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Content*:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea contentArea = new JTextArea(12, 40); // Larger text area
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setPreferredSize(new Dimension(400, 200));
        formPanel.add(contentScroll, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0;
        gbc.weighty = 0;

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton saveBtn = new JButton("Publish Announcement");
        saveBtn.setBackground(new Color(0, 102, 204));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 12));
        saveBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        saveBtn.setFocusPainted(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(Color.LIGHT_GRAY);
        cancelBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        cancelBtn.setFocusPainted(false);

        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String content = contentArea.getText().trim();
            String priority = (String) priorityCombo.getSelectedItem();
            String expiryDateStr = expiryDateField.getText().trim();

            // Validation
            if (title.isEmpty() || content.isEmpty() || expiryDateStr.isEmpty()) {
                JOptionPane.showMessageDialog(announcementDialog,
                        "Please fill in all required fields!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                LocalDate expiryDate = LocalDate.parse(expiryDateStr);
                LocalDate today = LocalDate.now();

                if (expiryDate.isBefore(today)) {
                    JOptionPane.showMessageDialog(announcementDialog,
                            "Expiry date cannot be in the past!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Generate announcement ID
                String announcementID = announcementHandler.generateNextAnnouncementID();

                // Create new announcement
                Announcement newAnnouncement = new Announcement(
                        announcementID,
                        title,
                        content,
                        currentUserID,
                        LocalDate.now(),
                        expiryDate,
                        Announcement.Priority.valueOf(priority)
                );

                // Save to file
                boolean success = announcementHandler.addAnnouncement(newAnnouncement);

                if (success) {
                    JOptionPane.showMessageDialog(announcementDialog,
                            "Announcement published successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);

                    announcementDialog.dispose();
                    refreshAnnouncementTable(); // Refresh the table
                } else {
                    JOptionPane.showMessageDialog(announcementDialog,
                            "Failed to publish announcement!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(announcementDialog,
                        "Invalid date format! Please use YYYY-MM-DD format.\nExample: 2024-12-31",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> announcementDialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        announcementDialog.add(mainPanel);
        announcementDialog.setVisible(true);
    }

    public void editAnnouncement(JFrame parent, JTable announcementTable) {
        int selectedRow = announcementTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent,
                    "Please select an announcement to edit!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String announcementID = (String) announcementTable.getValueAt(selectedRow, 0);
        Announcement announcement = announcementHandler.getAnnouncementByID(announcementID);

        if (announcement == null) {
            JOptionPane.showMessageDialog(parent,
                    "Announcement not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if current user is the author
        if (!announcement.getPostedBy().equals(currentUserID)) {
            JOptionPane.showMessageDialog(parent,
                    "You can only edit announcements that you created!",
                    "Permission Denied",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog editDialog = new JDialog(parent, "Edit Announcement", true);
        editDialog.setSize(700, 500); // Wider dialog
        editDialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel headerLabel = new JLabel("Edit Announcement");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setForeground(new Color(0, 102, 204));
        headerPanel.add(headerLabel, BorderLayout.WEST);

        JLabel idLabel = new JLabel("ID: " + announcementID);
        idLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        idLabel.setForeground(Color.DARK_GRAY);
        headerPanel.add(idLabel, BorderLayout.EAST);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Title - Wider field
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Title*:"), gbc);
        JTextField titleField = new JTextField(announcement.getTitle(), 40); // Wider text field
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(titleField, gbc);

        // Priority
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Priority*:"), gbc);
        String[] priorities = {"HIGH", "MEDIUM", "LOW"};
        JComboBox<String> priorityCombo = new JComboBox<>(priorities);
        priorityCombo.setSelectedItem(announcement.getPriorityString());
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        formPanel.add(priorityCombo, gbc);

        // Expiry Date
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Expiry Date*:"), gbc);
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JTextField expiryDateField = new JTextField(announcement.getExpiryDate().toString(), 15);
        JLabel formatLabel = new JLabel("(YYYY-MM-DD)");
        formatLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        formatLabel.setForeground(Color.GRAY);
        datePanel.add(expiryDateField);
        datePanel.add(formatLabel);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formPanel.add(datePanel, gbc);

        // Content - Larger text area
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Content*:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea contentArea = new JTextArea(announcement.getContent(), 12, 40); // Larger text area
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setPreferredSize(new Dimension(400, 200));
        formPanel.add(contentScroll, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0;
        gbc.weighty = 0;

        // Additional info
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));
        infoPanel.setBackground(new Color(240, 240, 240));

        JLabel postedByLabel = new JLabel("Posted by: " + announcement.getPostedBy());
        postedByLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        postedByLabel.setForeground(Color.DARK_GRAY);

        JLabel postDateLabel = new JLabel("Post Date: " + announcement.getPostDate());
        postDateLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        postDateLabel.setForeground(Color.DARK_GRAY);

        infoPanel.add(postedByLabel);
        infoPanel.add(Box.createHorizontalStrut(20));
        infoPanel.add(postDateLabel);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(new Color(0, 102, 204));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 12));
        saveBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        saveBtn.setFocusPainted(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(Color.LIGHT_GRAY);
        cancelBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        cancelBtn.setFocusPainted(false);

        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String content = contentArea.getText().trim();
            String priority = (String) priorityCombo.getSelectedItem();
            String expiryDateStr = expiryDateField.getText().trim();

            // Validation
            if (title.isEmpty() || content.isEmpty() || expiryDateStr.isEmpty()) {
                JOptionPane.showMessageDialog(editDialog,
                        "Please fill in all required fields!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                LocalDate expiryDate = LocalDate.parse(expiryDateStr);
                LocalDate today = LocalDate.now();

                if (expiryDate.isBefore(today)) {
                    JOptionPane.showMessageDialog(editDialog,
                            "Expiry date cannot be in the past!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update announcement
                announcement.setTitle(title);
                announcement.setContent(content);
                announcement.setExpiryDate(expiryDate);
                announcement.setPriority(Announcement.Priority.valueOf(priority));

                // Save to file
                boolean success = announcementHandler.updateAnnouncement(announcement);

                if (success) {
                    JOptionPane.showMessageDialog(editDialog,
                            "Announcement updated successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);

                    editDialog.dispose();
                    refreshAnnouncementTable(); // Refresh the table
                } else {
                    JOptionPane.showMessageDialog(editDialog,
                            "Failed to update announcement!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(editDialog,
                        "Invalid date format! Please use YYYY-MM-DD format.\nExample: 2024-12-31",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> editDialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(infoPanel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        editDialog.add(mainPanel);
        editDialog.setVisible(true);
    }

    public void deleteAnnouncement(JFrame parent, JTable announcementTable) {
        int selectedRow = announcementTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent,
                    "Please select an announcement to delete!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String announcementID = (String) announcementTable.getValueAt(selectedRow, 0);
        String announcementTitle = (String) announcementTable.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(parent,
                "Are you sure you want to delete announcement:\n"
                + "ID: " + announcementID + "\n"
                + "Title: " + announcementTitle + "\n\n"
                + "This action cannot be undone!",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // Delete from file
            boolean success = announcementHandler.deleteAnnouncement(announcementID);

            if (success) {
                JOptionPane.showMessageDialog(parent,
                        "Announcement deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                refreshAnnouncementTable(); // Refresh the table
            } else {
                JOptionPane.showMessageDialog(parent,
                        "Failed to delete announcement!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // New setters for additional tables
    public void setLecturerAssignmentTableModel(DefaultTableModel model) {
        this.lecturerAssignmentTableModel = model;
    }

    public void setGradingSystemTableModel(DefaultTableModel model) {
        this.gradingSystemTableModel = model;
    }

    public void setClassCreationTableModel(DefaultTableModel model) {
        this.classCreationTableModel = model;
    }

    //LECTURER ASSIGNMENT TAB 
    public void refreshLecturerAssignmentTable() {
        if (lecturerAssignmentTableModel == null) {
            return;
        }

        lecturerAssignmentTableModel.setRowCount(0);

        // Get academic leaders
        List<User> academicLeaders = new ArrayList<>();
        List<User> allUsers = userHandler.getAllUsers();
        for (User user : allUsers) {
            if ("ACADEMIC_LEADER".equals(user.getRole())) {
                academicLeaders.add(user);
            }
        }

        // Get lecturers
        List<User> lecturers = new ArrayList<>();
        for (User user : allUsers) {
            if ("LECTURER".equals(user.getRole())) {
                lecturers.add(user);
            }
        }

        // Create assignment map
        Map<String, List<User>> assignmentMap = new HashMap<>();
        for (User leader : academicLeaders) {
            assignmentMap.put(leader.getUserID(), new ArrayList<>());
        }
        assignmentMap.put("UNASSIGNED", new ArrayList<>());

        // Group lecturers
        for (User lecturer : lecturers) {
            String leaderID = lecturer.getAcademicLeaderID();
            if (leaderID == null || leaderID.isEmpty() || !assignmentMap.containsKey(leaderID)) {
                assignmentMap.get("UNASSIGNED").add(lecturer);
            } else {
                assignmentMap.get(leaderID).add(lecturer);
            }
        }

        // Populate table
        for (User leader : academicLeaders) {
            List<User> assignedLecturers = assignmentMap.get(leader.getUserID());
            for (User lecturer : assignedLecturers) {
                lecturerAssignmentTableModel.addRow(new Object[]{
                    leader.getUserID(),
                    leader.getName(),
                    lecturer.getUserID(),
                    lecturer.getName(),
                    lecturer.getEmail()
                });
            }
        }

        // Unassigned lecturers
        List<User> unassigned = assignmentMap.get("UNASSIGNED");
        for (User lecturer : unassigned) {
            lecturerAssignmentTableModel.addRow(new Object[]{
                "UNASSIGNED",
                "Not Assigned",
                lecturer.getUserID(),
                lecturer.getName(),
                lecturer.getEmail()
            });
        }
    }

    public void assignLecturerToLeader(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Assign Lecturer", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel header = new JLabel("Assign Lecturer to Academic Leader");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(0, 102, 204));

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Academic Leader
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Academic Leader:"), gbc);

        List<User> academicLeaders = new ArrayList<>();
        List<User> allUsers = userHandler.getAllUsers();
        for (User user : allUsers) {
            if ("ACADEMIC_LEADER".equals(user.getRole())) {
                academicLeaders.add(user);
            }
        }

        String[] leaderOptions = new String[academicLeaders.size()];
        Map<String, User> leaderMap = new HashMap<>();
        for (int i = 0; i < academicLeaders.size(); i++) {
            User leader = academicLeaders.get(i);
            leaderOptions[i] = leader.getUserID() + " - " + leader.getName();
            leaderMap.put(leaderOptions[i], leader);
        }

        JComboBox<String> leaderCombo = new JComboBox<>(leaderOptions);
        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(leaderCombo, gbc);

        // Lecturer
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Lecturer:"), gbc);

        List<User> unassignedLecturers = new ArrayList<>();
        for (User user : allUsers) {
            if ("LECTURER".equals(user.getRole())
                    && (user.getAcademicLeaderID() == null || user.getAcademicLeaderID().isEmpty())) {
                unassignedLecturers.add(user);
            }
        }

        String[] lecturerOptions = new String[unassignedLecturers.size()];
        Map<String, User> lecturerMap = new HashMap<>();
        for (int i = 0; i < unassignedLecturers.size(); i++) {
            User lecturer = unassignedLecturers.get(i);
            lecturerOptions[i] = lecturer.getUserID() + " - " + lecturer.getName();
            lecturerMap.put(lecturerOptions[i], lecturer);
        }

        JComboBox<String> lecturerCombo = new JComboBox<>(lecturerOptions);
        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(lecturerCombo, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton assignBtn = new JButton("Assign");
        JButton cancelBtn = new JButton("Cancel");

        assignBtn.addActionListener(e -> {
            if (leaderCombo.getSelectedIndex() == -1 || lecturerCombo.getSelectedIndex() == -1) {
                JOptionPane.showMessageDialog(dialog, "Please select both leader and lecturer!");
                return;
            }

            String selectedLeader = (String) leaderCombo.getSelectedItem();
            String selectedLecturer = (String) lecturerCombo.getSelectedItem();

            User leader = leaderMap.get(selectedLeader);
            User lecturer = lecturerMap.get(selectedLecturer);

            // Update lecturer
            lecturer.setAcademicLeaderID(leader.getUserID());
            boolean success = userHandler.updateUser(lecturer);

            if (success) {
                JOptionPane.showMessageDialog(dialog, "Lecturer assigned successfully!");
                dialog.dispose();
                refreshLecturerAssignmentTable();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to assign lecturer!");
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

    //GRADING SYSTEM METHODS 
    public void refreshGradingSystemTable() {
        if (gradingSystemTableModel == null) {
            return;
        }

        gradingSystemTableModel.setRowCount(0);

        try {
            // Load data from file using GradingSystemDataHandler
            GradingSystemDataHandler handler = GradingSystemDataHandler.getInstance();
            List<GradingSystem> gradingSystems = handler.getAllGradingSystems();

            for (GradingSystem gs : gradingSystems) {
                gradingSystemTableModel.addRow(new Object[]{
                    gs.getGrade(),
                    gs.getMinMarks(),
                    gs.getMaxMarks(),
                    gs.getGradePoints(),
                    gs.getDescription()
                });
            }

        } catch (Exception e) {
            System.err.println("Error loading grading system data: " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Error loading grading system data: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void addGradingEntry(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Add Grading Entry", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        formPanel.add(new JLabel("Grade:"));
        JTextField gradeField = new JTextField();
        formPanel.add(gradeField);

        formPanel.add(new JLabel("Min Marks:"));
        JTextField minField = new JTextField();
        formPanel.add(minField);

        formPanel.add(new JLabel("Max Marks:"));
        JTextField maxField = new JTextField();
        formPanel.add(maxField);

        formPanel.add(new JLabel("Grade Points:"));
        JTextField pointsField = new JTextField();
        formPanel.add(pointsField);

        formPanel.add(new JLabel("Description:"));
        JTextField descField = new JTextField();
        formPanel.add(descField);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            try {
                String grade = gradeField.getText().trim();
                int min = Integer.parseInt(minField.getText().trim());
                int max = Integer.parseInt(maxField.getText().trim());
                double points = Double.parseDouble(pointsField.getText().trim());
                String desc = descField.getText().trim();

                if (grade.isEmpty() || desc.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all fields!");
                    return;
                }

                // Validate marks range
                if (min < 0 || max > 100 || min > max) {
                    JOptionPane.showMessageDialog(dialog,
                            "Invalid marks range! (0-100, min ≤ max)");
                    return;
                }

                // Create new GradingSystem object
                GradingSystem newEntry = new GradingSystem(grade, min, max, points, desc);

                // Save to file using GradingSystemDataHandler
                GradingSystemDataHandler handler = GradingSystemDataHandler.getInstance();
                boolean success = handler.addGradingEntry(newEntry);

                if (success) {
                    // Refresh the table
                    refreshGradingSystemTable();
                    JOptionPane.showMessageDialog(dialog, "Grading entry added successfully!");
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add grading entry!");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers!");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(new JLabel("Add New Grading Entry"), BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    // NEW: Edit grading entry method
    public void editGradingEntry(JFrame parent, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent,
                    "Please select a grading entry to edit!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get current values
        String currentGrade = (String) table.getValueAt(selectedRow, 0);
        int currentMinMarks = (int) table.getValueAt(selectedRow, 1);
        int currentMaxMarks = (int) table.getValueAt(selectedRow, 2);
        double currentGradePoints = (double) table.getValueAt(selectedRow, 3);
        String currentDescription = (String) table.getValueAt(selectedRow, 4);

        JDialog editDialog = new JDialog(parent, "Edit Grading Entry", true);
        editDialog.setSize(400, 350);
        editDialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        formPanel.add(new JLabel("Grade:"));
        JTextField gradeField = new JTextField(currentGrade);
        gradeField.setEditable(false); // Grade should not be editable as it's a key
        gradeField.setBackground(new Color(240, 240, 240));
        formPanel.add(gradeField);

        formPanel.add(new JLabel("Min Marks:"));
        JTextField minField = new JTextField(String.valueOf(currentMinMarks));
        formPanel.add(minField);

        formPanel.add(new JLabel("Max Marks:"));
        JTextField maxField = new JTextField(String.valueOf(currentMaxMarks));
        formPanel.add(maxField);

        formPanel.add(new JLabel("Grade Points:"));
        JTextField pointsField = new JTextField(String.valueOf(currentGradePoints));
        formPanel.add(pointsField);

        formPanel.add(new JLabel("Description:"));
        JTextField descField = new JTextField(currentDescription);
        formPanel.add(descField);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton("Save Changes");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            try {
                String grade = gradeField.getText().trim();
                int min = Integer.parseInt(minField.getText().trim());
                int max = Integer.parseInt(maxField.getText().trim());
                double points = Double.parseDouble(pointsField.getText().trim());
                String desc = descField.getText().trim();

                if (grade.isEmpty() || desc.isEmpty()) {
                    JOptionPane.showMessageDialog(editDialog, "Please fill all fields!");
                    return;
                }

                if (min < 0 || max > 100 || min > max) {
                    JOptionPane.showMessageDialog(editDialog,
                            "Invalid marks range! (0-100, min ≤ max)");
                    return;
                }

                // Create updated GradingSystem object
                GradingSystem updatedEntry = new GradingSystem(grade, min, max, points, desc);

                // Save to file using GradingSystemDataHandler
                GradingSystemDataHandler handler = GradingSystemDataHandler.getInstance();
                boolean success = handler.updateGradingEntry(grade, updatedEntry);

                if (success) {
                    // Update table
                    table.setValueAt(min, selectedRow, 1);
                    table.setValueAt(max, selectedRow, 2);
                    table.setValueAt(points, selectedRow, 3);
                    table.setValueAt(desc, selectedRow, 4);

                    // Refresh the table to ensure consistency
                    refreshGradingSystemTable();

                    JOptionPane.showMessageDialog(editDialog,
                            "Grading entry updated successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);

                    editDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(editDialog,
                            "Failed to update grading entry!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(editDialog, "Please enter valid numbers!");
            }
        });

        cancelBtn.addActionListener(e -> editDialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(new JLabel("Edit Grading Entry: " + currentGrade), BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        editDialog.add(mainPanel);
        editDialog.setVisible(true);
    }

    // NEW: Delete grading entry method
    public void deleteGradingEntry(JFrame parent, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent,
                    "Please select a grading entry to delete!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String grade = (String) table.getValueAt(selectedRow, 0);
        int minMarks = (int) table.getValueAt(selectedRow, 1);
        int maxMarks = (int) table.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(parent,
                "Are you sure you want to delete this grading entry?\n\n"
                + "Grade: " + grade + "\n"
                + "Range: " + minMarks + " - " + maxMarks + "\n\n"
                + "This action cannot be undone!",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // Delete from file using GradingSystemDataHandler
            GradingSystemDataHandler handler = GradingSystemDataHandler.getInstance();
            boolean success = handler.deleteGradingEntry(grade);

            if (success) {
                // Remove from table model
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                model.removeRow(selectedRow);

                // Refresh the table
                refreshGradingSystemTable();

                JOptionPane.showMessageDialog(parent,
                        "Grading entry deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(parent,
                        "Failed to delete grading entry!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // CLASS CREATION METHODS
    public void refreshClassCreationTable() {
        if (classCreationTableModel == null) {
            return;
        }

        classCreationTableModel.setRowCount(0);

        try {
            // Load classes from file
            List<ClassEntity> classes = classHandler.getAllClasses();
            List<User> lecturers = userHandler.getAllUsers().stream()
                    .filter(u -> "LECTURER".equals(u.getRole()))
                    .collect(java.util.stream.Collectors.toList());

            Map<String, String> lecturerMap = new HashMap<>();
            for (User lecturer : lecturers) {
                lecturerMap.put(lecturer.getUserID(), lecturer.getName());
            }

            for (ClassEntity classEntity : classes) {
                String lecturerName = lecturerMap.getOrDefault(classEntity.getLecturerID(), "Unknown");

                classCreationTableModel.addRow(new Object[]{
                    classEntity.getClassID(),
                    classEntity.getModuleCode(),
                    getModuleName(classEntity.getModuleCode()),
                    lecturerName + " (" + classEntity.getLecturerID() + ")",
                    classEntity.getSchedule(),
                    classEntity.getRoom(),
                    classEntity.getMaxStudents(),
                    classEntity.getCurrentEnrollment(),
                    classEntity.isActive() ? "Active" : "Inactive",});
            }
        } catch (Exception e) {
            System.err.println("Error loading classes: " + e.getMessage());
        }
    }

    public void createNewClass(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Create New Class", true);
        dialog.setSize(700, 550);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel headerLabel = new JLabel("Create New Class");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setForeground(new Color(0, 102, 204));
        headerPanel.add(headerLabel, BorderLayout.WEST);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Class ID
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Class ID*:"), gbc);
        JTextField classIdField = new JTextField(30);
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 0.7;
        formPanel.add(classIdField, gbc);
        gbc.weightx = 0;
        row++;

        // Module
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Module Code*:"), gbc);
        JTextField moduleField = new JTextField(30);
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 0.7;
        formPanel.add(moduleField, gbc);
        gbc.weightx = 0;
        row++;

        // Module validation info label
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        JLabel moduleInfoLabel = new JLabel("Enter a valid module code");
        moduleInfoLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        moduleInfoLabel.setForeground(Color.GRAY);
        formPanel.add(moduleInfoLabel, gbc);
        row++;

        // Lecturer
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Lecturer*:"), gbc);

        List<User> lecturers = userHandler.getAllUsers().stream()
                .filter(u -> "LECTURER".equals(u.getRole()))
                .collect(java.util.stream.Collectors.toList());

        String[] lecturerOptions = new String[lecturers.size()];
        Map<String, String> lecturerMap = new HashMap<>();
        for (int i = 0; i < lecturers.size(); i++) {
            User lecturer = lecturers.get(i);
            lecturerOptions[i] = lecturer.getUserID() + " - " + lecturer.getName();
            lecturerMap.put(lecturerOptions[i], lecturer.getUserID());
        }

        JComboBox<String> lecturerCombo = new JComboBox<>(lecturerOptions);
        lecturerCombo.setPreferredSize(new Dimension(300, 25));
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        formPanel.add(lecturerCombo, gbc);
        row++;

        // Day
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Day*:"), gbc);
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        JComboBox<String> dayCombo = new JComboBox<>(days);
        dayCombo.setPreferredSize(new Dimension(100, 25));
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        formPanel.add(dayCombo, gbc);

        // Start Time
        gbc.gridx = 2;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("Start Time*:"), gbc);

        String[] hours = {"8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18"};
        JComboBox<String> startHourCombo = new JComboBox<>(hours);
        startHourCombo.setPreferredSize(new Dimension(80, 25));
        gbc.gridx = 3;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.2;
        formPanel.add(startHourCombo, gbc);

        JLabel toLabel = new JLabel("to");
        toLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 4;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        formPanel.add(toLabel, gbc);

        // End Time
        JComboBox<String> endHourCombo = new JComboBox<>(hours);
        endHourCombo.setPreferredSize(new Dimension(80, 25));
        endHourCombo.setSelectedIndex(2); // Default to 10
        gbc.gridx = 5;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.2;
        formPanel.add(endHourCombo, gbc);

        gbc.weightx = 0;
        row++;

        // Schedule display field (hidden, just for storing the combined value)
        JTextField scheduleField = new JTextField(30);
        scheduleField.setVisible(false);
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 5;
        formPanel.add(scheduleField, gbc);
        row++;

        // Schedule info label
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 5;
        JLabel scheduleInfoLabel = new JLabel("Select day and time range for the class");
        scheduleInfoLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        scheduleInfoLabel.setForeground(Color.GRAY);
        formPanel.add(scheduleInfoLabel, gbc);
        row++;

        // Room
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Room*:"), gbc);
        JTextField roomField = new JTextField(30);
        roomField.setText("Room A-101");
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 5;
        formPanel.add(roomField, gbc);
        row++;

        // Max Students
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Max Students*:"), gbc);
        JTextField maxField = new JTextField(25);
        maxField.setText("30");
        maxField.setPreferredSize(new Dimension(200, 25));
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 5;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(maxField, gbc);
        gbc.weightx = 0;
        row++;

        // Max students info label
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 5;
        JLabel maxInfoLabel = new JLabel("Enter a number between 1 and 200");
        maxInfoLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        maxInfoLabel.setForeground(Color.GRAY);
        formPanel.add(maxInfoLabel, gbc);
        row++;

        // Status
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Status:"), gbc);
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JCheckBox activeCheckbox = new JCheckBox("Active", true);
        activeCheckbox.setFont(new Font("Arial", Font.PLAIN, 12));
        statusPanel.add(activeCheckbox);

        JLabel statusHelpLabel = new JLabel("(Class will be available for enrollment)");
        statusHelpLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        statusHelpLabel.setForeground(Color.GRAY);
        statusPanel.add(statusHelpLabel);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 5;
        formPanel.add(statusPanel, gbc);
        row++;

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton saveBtn = new JButton("Create Class");
        saveBtn.setBackground(new Color(0, 102, 204));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 12));
        saveBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        saveBtn.setFocusPainted(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(Color.LIGHT_GRAY);
        cancelBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        cancelBtn.setFocusPainted(false);

        saveBtn.addActionListener(e -> {
            try {
                String classID = classIdField.getText().trim();
                String moduleCode = moduleField.getText().trim().toUpperCase();
                String lecturerSelection = (String) lecturerCombo.getSelectedItem();

                // Build schedule string
                String day = (String) dayCombo.getSelectedItem();
                String startHour = (String) startHourCombo.getSelectedItem();
                String endHour = (String) endHourCombo.getSelectedItem();

                // Validate time range
                int startTime = Integer.parseInt(startHour);
                int endTime = Integer.parseInt(endHour);

                if (endTime <= startTime) {
                    JOptionPane.showMessageDialog(dialog,
                            "End time must be after start time!",
                            "Invalid Schedule",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String schedule = day + " " + startHour + "-" + endHour;
                scheduleField.setText(schedule);

                String room = roomField.getText().trim();
                int maxStudents = Integer.parseInt(maxField.getText().trim());
                boolean isActive = activeCheckbox.isSelected();

                // Validate all required fields
                if (classID.isEmpty() || moduleCode.isEmpty() || room.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog,
                            "Please fill in all required fields (*)!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // VALIDATE MODULE CODE EXISTS IN TEXT FILE
                if (!isModuleExists(moduleCode)) {
                    JOptionPane.showMessageDialog(dialog,
                            "Module code '" + moduleCode + "' does not exist!\n\n"
                            + "Please check:\n"
                            + "1. The module code is correct\n"
                            + "2. The module exists in modules.txt\n"
                            + "3. Or create the module first in Module Management",
                            "Invalid Module Code",
                            JOptionPane.ERROR_MESSAGE);
                    moduleField.requestFocus();
                    moduleField.selectAll();
                    return;
                }

                // Validate max students
                if (maxStudents <= 0 || maxStudents > 200) {
                    JOptionPane.showMessageDialog(dialog,
                            "Maximum students must be between 1 and 200!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    maxField.requestFocus();
                    maxField.selectAll();
                    return;
                }

                String lecturerID = lecturerMap.get(lecturerSelection);

                // CHECK FOR SCHEDULE CONFLICTS
                List<ClassEntity> existingClasses = classHandler.getAllClasses();

                // Check if same lecturer has overlapping schedule
                for (ClassEntity existingClass : existingClasses) {
                    if (existingClass.getLecturerID().equals(lecturerID)) {
                        if (isOverlappingSchedule(existingClass.getSchedule(), schedule)) {
                            JOptionPane.showMessageDialog(dialog,
                                    "Schedule conflict!\n\n"
                                    + "Lecturer " + lecturerSelection + " already has a class scheduled:\n"
                                    + "Class ID: " + existingClass.getClassID() + "\n"
                                    + "Schedule: " + existingClass.getSchedule() + "\n"
                                    + "Room: " + existingClass.getRoom() + "\n\n"
                                    + "Please select a different time slot.",
                                    "Lecturer Schedule Conflict",
                                    JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }
                }

                // Check if same room has overlapping schedule
                for (ClassEntity existingClass : existingClasses) {
                    if (existingClass.getRoom().equalsIgnoreCase(room)) {
                        if (isOverlappingSchedule(existingClass.getSchedule(), schedule)) {
                            JOptionPane.showMessageDialog(dialog,
                                    "Room conflict!\n\n"
                                    + "Room " + room + " is already booked for:\n"
                                    + "Class ID: " + existingClass.getClassID() + "\n"
                                    + "Schedule: " + existingClass.getSchedule() + "\n"
                                    + "Lecturer: " + existingClass.getLecturerID() + "\n\n"
                                    + "Please select a different room or time slot.",
                                    "Room Schedule Conflict",
                                    JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }
                }

                // Check if same module has duplicate schedule
                for (ClassEntity existingClass : existingClasses) {
                    if (existingClass.getModuleCode().equals(moduleCode)) {
                        if (existingClass.getSchedule().equals(schedule)) {
                            JOptionPane.showMessageDialog(dialog,
                                    "Duplicate class schedule!\n\n"
                                    + "Module " + moduleCode + " already has a class scheduled:\n"
                                    + "Class ID: " + existingClass.getClassID() + "\n"
                                    + "Schedule: " + existingClass.getSchedule() + "\n"
                                    + "Lecturer: " + existingClass.getLecturerID() + "\n\n"
                                    + "Please select a different time slot.",
                                    "Duplicate Module Schedule",
                                    JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }
                }

                // Create new class
                ClassEntity newClass = new ClassEntity(
                        classID,
                        moduleCode,
                        lecturerID,
                        schedule,
                        room,
                        maxStudents,
                        0, // initial enrollment
                        isActive
                );

                // Save to file
                boolean success = classHandler.addClass(newClass);

                if (success) {
                    // Show success message with module details
                    String moduleName = getModuleName(moduleCode);
                    JOptionPane.showMessageDialog(dialog,
                            "Class created successfully!\n\n"
                            + "Class ID: " + classID + "\n"
                            + "Module: " + moduleCode + " - " + moduleName + "\n"
                            + "Lecturer: " + lecturerSelection + "\n"
                            + "Schedule: " + schedule + "\n"
                            + "Room: " + room,
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);

                    dialog.dispose();
                    refreshClassCreationTable();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to create class!\n"
                            + "Class ID '" + classID + "' might already exist.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Please enter a valid number for maximum students!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                maxField.requestFocus();
                maxField.selectAll();
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private boolean isOverlappingSchedule(String schedule1, String schedule2) {
        try {
            // Parse first schedule
            String[] parts1 = schedule1.split(" ");
            String day1 = parts1[0];
            String[] timeParts1 = parts1[1].split("-");
            int start1 = Integer.parseInt(timeParts1[0]);
            int end1 = Integer.parseInt(timeParts1[1]);

            // Parse second schedule
            String[] parts2 = schedule2.split(" ");
            String day2 = parts2[0];
            String[] timeParts2 = parts2[1].split("-");
            int start2 = Integer.parseInt(timeParts2[0]);
            int end2 = Integer.parseInt(timeParts2[1]);

            // Check if same day and overlapping time range
            if (day1.equals(day2)) {
                // Overlap if start1 < end2 AND start2 < end1
                return (start1 < end2) && (start2 < end1);
            }

            return false;
        } catch (Exception e) {
            System.err.println("Error parsing schedule: " + e.getMessage());
            return false;
        }
    }

    // Helper method to check if module exists by reading the modules.txt file
    private boolean isModuleExists(String moduleCode) {
        try {
            // Use ModuleDataHandler to read from modules.txt
            ModuleDataHandler moduleHandler = ModuleDataHandler.getInstance();

            // Load modules from file
            moduleHandler.loadModules();

            // Check if module exists
            Module module = moduleHandler.getModuleByCode(moduleCode);

            // Debug output to see what's happening
            System.out.println("Checking module: " + moduleCode);
            if (module != null) {
                System.out.println("✓ Module found: " + module.getModuleName());
                return true;
            } else {
                System.out.println("✗ Module not found: " + moduleCode);

                // Debug: List all available modules
                List<Module> allModules = moduleHandler.getAllModules();
                System.out.println("Available modules in system:");
                for (Module m : allModules) {
                    System.out.println("  - " + m.getModuleCode() + ": " + m.getModuleName());
                }
                return false;
            }
        } catch (Exception e) {
            System.err.println("Error checking module existence: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Helper method to get module name from modules.txt
    private String getModuleName(String moduleCode) {
        try {
            ModuleDataHandler moduleHandler = ModuleDataHandler.getInstance();
            moduleHandler.loadModules(); // Ensure data is loaded
            Module module = moduleHandler.getModuleByCode(moduleCode);
            return module != null ? module.getModuleName() : "Unknown Module";
        } catch (Exception e) {
            System.err.println("Error getting module name: " + e.getMessage());
            return "Unknown Module";
        }
    }

    // NEW: Edit class method
    public void editClass(JFrame parent, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent,
                    "Please select a class to edit!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String classID = (String) table.getValueAt(selectedRow, 0);
        String moduleCode = (String) table.getValueAt(selectedRow, 1);
        String lecturerInfo = (String) table.getValueAt(selectedRow, 3);
        String schedule = (String) table.getValueAt(selectedRow, 4);
        String room = (String) table.getValueAt(selectedRow, 5);
        int maxStudents = (int) table.getValueAt(selectedRow, 6);
        int currentEnrollment = (int) table.getValueAt(selectedRow, 7);
        String status = (String) table.getValueAt(selectedRow, 8);

        // Extract lecturerID from lecturerInfo (format: "Name (ID)")
        String lecturerID = extractLecturerID(lecturerInfo);

        JDialog dialog = new JDialog(parent, "Edit Class", true);
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel headerLabel = new JLabel("Edit Class: " + classID);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setForeground(new Color(0, 102, 204));
        headerPanel.add(headerLabel, BorderLayout.WEST);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Class ID (read-only)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Class ID:"), gbc);
        JTextField classIdField = new JTextField(classID, 30);
        classIdField.setEditable(false);
        classIdField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 0.7;
        formPanel.add(classIdField, gbc);
        gbc.weightx = 0;

        // Module Code (read-only or editable)
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Module Code:"), gbc);
        JTextField moduleField = new JTextField(moduleCode, 30);
        moduleField.setEditable(false);
        moduleField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.7;
        formPanel.add(moduleField, gbc);
        gbc.weightx = 0;

        // Lecturer
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Lecturer*:"), gbc);

        List<User> lecturers = userHandler.getAllUsers().stream()
                .filter(u -> "LECTURER".equals(u.getRole()))
                .collect(java.util.stream.Collectors.toList());

        String[] lecturerOptions = new String[lecturers.size()];
        Map<String, String> lecturerMap = new HashMap<>();
        for (int i = 0; i < lecturers.size(); i++) {
            User lecturer = lecturers.get(i);
            lecturerOptions[i] = lecturer.getUserID() + " - " + lecturer.getName();
            lecturerMap.put(lecturerOptions[i], lecturer.getUserID());
        }

        JComboBox<String> lecturerCombo = new JComboBox<>(lecturerOptions);
        lecturerCombo.setPreferredSize(new Dimension(350, 25));

        // Set current lecturer
        String currentLecturerOption = findLecturerOption(lecturerID, lecturers);
        if (currentLecturerOption != null) {
            lecturerCombo.setSelectedItem(currentLecturerOption);
        }

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formPanel.add(lecturerCombo, gbc);

        // Schedule
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Schedule*:"), gbc);
        JTextField scheduleField = new JTextField(schedule, 30);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formPanel.add(scheduleField, gbc);

        // Room
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Room*:"), gbc);
        JTextField roomField = new JTextField(room, 30);
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        formPanel.add(roomField, gbc);

        // Max Students
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Max Students*:"), gbc);
        JTextField maxField = new JTextField(String.valueOf(maxStudents), 20);
        maxField.setPreferredSize(new Dimension(150, 25));
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        formPanel.add(maxField, gbc);

        // Current Enrollment (read-only)
        gbc.gridx = 0;
        gbc.gridy = 6;  // Changed from gridy=5 to gridy=6
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Current Enrollment:"), gbc);
        JTextField enrollmentField = new JTextField(String.valueOf(currentEnrollment), 10);
        enrollmentField.setEditable(false);
        enrollmentField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1;
        gbc.gridy = 6;  // Changed from gridy=5 to gridy=6
        gbc.gridwidth = 1;
        formPanel.add(enrollmentField, gbc);

        // Status
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Status:"), gbc);
        JCheckBox activeCheckbox = new JCheckBox("Active");
        activeCheckbox.setSelected("Active".equals(status));
        gbc.gridx = 1;
        gbc.gridy = 7;
        formPanel.add(activeCheckbox, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(new Color(0, 102, 204));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 12));
        saveBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        saveBtn.setFocusPainted(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(Color.LIGHT_GRAY);
        cancelBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        cancelBtn.setFocusPainted(false);

        saveBtn.addActionListener(e -> {
            try {
                String newSchedule = scheduleField.getText().trim();
                String newRoom = roomField.getText().trim();
                int newMaxStudents = Integer.parseInt(maxField.getText().trim());
                boolean newIsActive = activeCheckbox.isSelected();
                String newLecturerSelection = (String) lecturerCombo.getSelectedItem();
                String newLecturerID = lecturerMap.get(newLecturerSelection);

                if (newSchedule.isEmpty() || newRoom.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog,
                            "Please fill in all required fields (*)!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (newMaxStudents <= 0 || newMaxStudents > 200) {
                    JOptionPane.showMessageDialog(dialog,
                            "Maximum students must be between 1 and 200!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (newMaxStudents < currentEnrollment) {
                    JOptionPane.showMessageDialog(dialog,
                            "Maximum students cannot be less than current enrollment (" + currentEnrollment + ")!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                ClassEntity existingClass = classHandler.getClassByID(classID);
                if (existingClass == null) {
                    JOptionPane.showMessageDialog(dialog,
                            "Class not found!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update class
                existingClass.setSchedule(newSchedule);
                existingClass.setRoom(newRoom);
                existingClass.setMaxStudents(newMaxStudents);
                existingClass.setActive(newIsActive);
                existingClass.setLecturerID(newLecturerID);

                // Save to file
                boolean success = classHandler.updateClass(existingClass);

                if (success) {
                    // Update the table - get lecturer name from ID
                    String newLecturerName = getLecturerName(newLecturerID);

                    table.setValueAt(newLecturerName + " (" + newLecturerID + ")", selectedRow, 3);
                    table.setValueAt(newSchedule, selectedRow, 4);
                    table.setValueAt(newRoom, selectedRow, 5);
                    table.setValueAt(newMaxStudents, selectedRow, 6);
                    table.setValueAt(newIsActive ? "Active" : "Inactive", selectedRow, 8);
                    JOptionPane.showMessageDialog(dialog,
                            "Class updated successfully!\n"
                            + "Class ID: " + classID,
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);

                    dialog.dispose();
                    refreshClassCreationTable();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to update class!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Please enter a valid number for maximum students!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private String findLecturerOption(String lecturerID, List<User> lecturers) {
        for (User lecturer : lecturers) {
            if (lecturer.getUserID().equals(lecturerID)) {
                return lecturer.getUserID() + " - " + lecturer.getName();
            }
        }
        return null;
    }

    private String getLecturerName(String lecturerID) {
        List<User> allUsers = userHandler.getAllUsers();
        for (User user : allUsers) {
            if (user.getUserID().equals(lecturerID)) {
                return user.getName();
            }
        }
        return "Unknown";
    }

    // Delete class method
    public void deleteClass(JFrame parent, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent,
                    "Please select a class to delete!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Get data from model
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        String classID = (String) table.getValueAt(selectedRow, 0);
        String moduleCode = (String) table.getValueAt(selectedRow, 1);
        String lecturerName = (String) table.getValueAt(selectedRow, 3);
        int currentEnrollment = (int) table.getValueAt(selectedRow, 7);

        // Check if class has students enrolled
        if (currentEnrollment > 0) {
            JOptionPane.showMessageDialog(parent,
                    "Cannot delete class!\n\n"
                    + "Class: " + classID + "\n"
                    + "Module: " + moduleCode + "\n\n"
                    + "Reason: There are " + currentEnrollment + " students enrolled in this class.\n"
                    + "Please transfer or remove students first.",
                    "Cannot Delete",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parent,
                "Are you sure you want to delete this class?\n\n"
                + "Class ID: " + classID + "\n"
                + "Module: " + moduleCode + "\n"
                + "Lecturer: " + lecturerName + "\n\n"
                + "This action cannot be undone!",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // Delete from file
            boolean success = classHandler.deleteClass(classID);

            if (success) {
                model.removeRow(selectedRow);

                JOptionPane.showMessageDialog(parent,
                        "Class deleted successfully!\n"
                        + "Class ID: " + classID,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(parent,
                        "Failed to delete class!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void removeLecturerAssignment(JFrame parent, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parent,
                    "Please select an assignment to remove!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String lecturerID = (String) table.getValueAt(selectedRow, 2);
        String lecturerName = (String) table.getValueAt(selectedRow, 3);
        String leaderName = (String) table.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(parent,
                "Remove assignment for:\n"
                + lecturerName + " (" + lecturerID + ")\n\n"
                + "From academic leader: " + leaderName + "\n\n"
                + "This will unassign the lecturer from the academic leader.",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // Get the lecturer
            User lecturer = null;
            List<User> allUsers = userHandler.getAllUsers();
            for (User user : allUsers) {
                if (user.getUserID().equals(lecturerID)) {
                    lecturer = user;
                    break;
                }
            }

            if (lecturer != null) {
                // Set academicLeaderID to null
                lecturer.setAcademicLeaderID(null);

                // Update in file
                boolean success = userHandler.updateUser(lecturer);

                if (success) {
                    JOptionPane.showMessageDialog(parent,
                            "Assignment removed successfully!\n"
                            + lecturerName + " is now unassigned.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Refresh the table
                    refreshLecturerAssignmentTable();
                } else {
                    JOptionPane.showMessageDialog(parent,
                            "Failed to remove assignment!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(parent,
                        "Lecturer not found!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String extractLecturerID(String lecturerInfo) {
        if (lecturerInfo == null || !lecturerInfo.contains("(")) {
            return "";
        }
        // Extract ID from format: "Name (ID)"
        int start = lecturerInfo.lastIndexOf("(") + 1;
        int end = lecturerInfo.lastIndexOf(")");
        if (start > 0 && end > start) {
            return lecturerInfo.substring(start, end);
        }
        return "";
    }
}

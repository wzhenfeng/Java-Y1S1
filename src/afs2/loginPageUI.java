/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import javax.swing.*;
import java.awt.*;

public class loginPageUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private loginService loginService;
    private JButton passVisibleBtn;
    private boolean passwordVisible = false;
    
    public loginPageUI() {
        loginService = new loginService();
        initUI();
    }
    
    private void initUI() {
        setTitle("APU Assessment Feedback System - Login");
        setSize(550, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 245, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0,0,20,0));
        
        // Welcome label
        JLabel welcomeLabel = new JLabel("Welcome to Assessment Feedback System");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(0,102,204));
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Please login to continue");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setForeground(Color.DARK_GRAY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        headerPanel.add(welcomeLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 215, 230), 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        formPanel.setBackground(Color.WHITE);
        
        // Username Section
        JPanel usernamePanel = new JPanel(new BorderLayout(10, 5));
        usernamePanel.setOpaque(false);
        
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameLabel.setForeground(new Color(50, 50, 50));
        
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 195, 210)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        usernameField.setMaximumSize(new Dimension(300, 40));
        
        usernamePanel.add(usernameLabel, BorderLayout.NORTH);
        usernamePanel.add(usernameField, BorderLayout.CENTER);
        
        // Add spacing
        usernamePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Password Section
        JPanel passwordPanel = new JPanel(new BorderLayout(10, 5));
        passwordPanel.setOpaque(false);
        
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordLabel.setForeground(new Color(50, 50, 50));
        
        // Password field with visibility toggle
        JPanel passwordFieldPanel = new JPanel(new BorderLayout());
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 195, 210)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        
        passVisibleBtn = new JButton(" Show ");
        passVisibleBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        passVisibleBtn.setBackground(Color.WHITE);
        passVisibleBtn.setBorder(BorderFactory.createLineBorder(new Color(180, 195, 210)));
        passVisibleBtn.setFocusPainted(false);
        passVisibleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        passVisibleBtn.setToolTipText("Show/Hide Password");
        passVisibleBtn.addActionListener(e -> togglePasswordVisibility());
        
        passwordFieldPanel.add(passwordField, BorderLayout.CENTER);
        passwordFieldPanel.add(passVisibleBtn, BorderLayout.EAST);
        passwordFieldPanel.setMaximumSize(new Dimension(300, 40));
        
        passwordPanel.add(passwordLabel, BorderLayout.NORTH);
        passwordPanel.add(passwordFieldPanel, BorderLayout.CENTER);
        
        // FORGOT PASSWORD LINK
        JPanel forgotPasswordPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 5));
        forgotPasswordPanel.setOpaque(false);
        forgotPasswordPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        
        JLabel forgotPasswordLabel = new JLabel("Forgot Password?");
        forgotPasswordLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        forgotPasswordLabel.setForeground(new Color(0, 102, 204));
        forgotPasswordLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add underline to make it look like a link
        forgotPasswordLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0, 102, 204)));
        
        // Add hover effect
        forgotPasswordLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showForgotPasswordDialog();
            }
            
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                forgotPasswordLabel.setForeground(new Color(0, 82, 184));
                forgotPasswordLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0, 82, 184)));
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                forgotPasswordLabel.setForeground(new Color(0, 102, 204));
                forgotPasswordLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0, 102, 204)));
            }
        });
        
        forgotPasswordPanel.add(forgotPasswordLabel);
        
        // Add components to form panel
        formPanel.add(usernamePanel);
        formPanel.add(passwordPanel);
        formPanel.add(forgotPasswordPanel);
        
        // Center the form panel
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setOpaque(false);
        formContainer.add(formPanel);
        
        //  LOGIN BUTTON SECTION 
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(25, 0, 0, 0));
        
        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Arial", Font.BOLD, 14));
        loginBtn.setBackground(new Color(0, 102, 204));
        loginBtn.setForeground(Color.BLACK);
        loginBtn.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.addActionListener(e -> login());
        
        // Add hover effect
        loginBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginBtn.setBackground(new Color(0, 82, 184));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginBtn.setBackground(new Color(0, 102, 204));
            }
        });
        
        // Center the button using GridBagConstraints
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        buttonPanel.add(loginBtn, gbc);
        
        // FOOTER SECTION 
        JPanel footerPanel = new JPanel();
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JLabel footerLabel = new JLabel("© 2026 Asia Pacific University - Assessment Feedback System v1.0");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        footerLabel.setForeground(Color.GRAY);
        footerPanel.add(footerLabel);
        
        // Add all panels to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formContainer, BorderLayout.CENTER);
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);

        bottomPanel.add(buttonPanel);
        bottomPanel.add(footerPanel);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Add Enter key support
        getRootPane().setDefaultButton(loginBtn);
        
        // Focus on username field when window opens
        SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
        
        setVisible(true);
    }
    
    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password!",
                "Login Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Authenticate user
        User user = loginService.verify(username, password);
        
        if (user != null) {
            // Success - redirect based on role
            redirectToDashboard(user);
        } else {
            JOptionPane.showMessageDialog(this,
                "Invalid username or password",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void redirectToDashboard(User user) {
        String userID = user.getUserID();
        String fullname = user.getName();

        // Get role as string - user.getRole() returns String
        String userRole = user.getRole();

        JOptionPane.showMessageDialog(this,
            "Welcome " + fullname + "\nRole: " + userRole,
            "Login Successful",
            JOptionPane.INFORMATION_MESSAGE);

        dispose(); // Close login window

        // Create final variables for lambda
        final String finalUserID = userID;
        final String finalUserRole = userRole;

        SwingUtilities.invokeLater(() -> {
            // No need for the if statement since ACADEMIC_LEADER is already correct
            switch(finalUserRole.toUpperCase()) {
                case "ADMIN":
                    AdminDashboard adminDashboard = new AdminDashboard(finalUserID);
                    adminDashboard.setVisible(true);
                    break;

                case "ACADEMIC_LEADER":
                    AcademicLeaderDashboard leaderDashboard = new AcademicLeaderDashboard(userID);
                    leaderDashboard.setVisible(true);
                    break;

                case "LECTURER":
                    LecturerDashboard lecturerDashboard = new LecturerDashboard(userID);
                    lecturerDashboard.setVisible(true);
                    break;

                case "STUDENT":
                    StudentDashboard studentDashboard = new StudentDashboard(finalUserID);
                    studentDashboard.setVisible(true);
                    break;

                default:
                    JOptionPane.showMessageDialog(null, 
                        "Unknown role: " + finalUserRole + ". Please contact administrator.");
                    new loginPageUI().setVisible(true); // Return to login
            }
        });
    }
    
    private void showForgotPasswordDialog() {
        JDialog dialog = new JDialog(this, "Forgot Password", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(240, 245, 250));
        
        // Header
        JLabel headerLabel = new JLabel("Reset Password");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setForeground(new Color(0, 102, 204));
        headerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 215, 230)));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        
        JTextField resetUsernameField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1.0;
        formPanel.add(resetUsernameField, gbc);
        
        // New Password
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("New Password:"), gbc);
        
        JPasswordField newPasswordField = new JPasswordField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1.0;
        formPanel.add(newPasswordField, gbc);
        
        // Confirm Password
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Confirm Password:"), gbc);
        
        JPasswordField confirmPasswordField = new JPasswordField(20);
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.weightx = 1.0;
        formPanel.add(confirmPasswordField, gbc);
        
        // Note label
        JLabel noteLabel = new JLabel("Note: Contact admin if you don't remember your username");
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        noteLabel.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(5, 10, 10, 10);
        formPanel.add(noteLabel, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JButton resetBtn = new JButton("Reset Password");
        resetBtn.setBackground(new Color(0, 102, 204));
        resetBtn.setForeground(Color.BLACK);
        resetBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        resetBtn.setFocusPainted(false);
        resetBtn.addActionListener(e -> {
            String username = resetUsernameField.getText().trim();
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            if (username.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                    "Please fill in all fields!",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(dialog,
                    "Passwords do not match!",
                    "Password Mismatch",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (newPassword.length() < 6) {
                JOptionPane.showMessageDialog(dialog,
                    "Password must be at least 6 characters long!",
                    "Weak Password",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean success = loginService.resetPassword(username, newPassword);
            
            if (success) {
                JOptionPane.showMessageDialog(dialog,
                    "Password reset successfully!\nYou can now login with your new password.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog,
                    "Failed to reset password.\nPlease check your username and try again.",
                    "Reset Failed",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(Color.LIGHT_GRAY);
        cancelBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(resetBtn);
        buttonPanel.add(cancelBtn);
        
        // Add all panels to dialog
        mainPanel.add(headerLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    
    private void togglePasswordVisibility() {
        if (passwordVisible) {
            // Hide password (show dots)
            passwordField.setEchoChar('•'); // Or use the default echo char
            passVisibleBtn.setText(" Show ");
            passwordVisible = false;
        } else {
            // Show password (show characters)
            passwordField.setEchoChar((char) 0); // 0 means show characters
            passVisibleBtn.setText(" Hide ");
            passwordVisible = true;
        }
    }
}
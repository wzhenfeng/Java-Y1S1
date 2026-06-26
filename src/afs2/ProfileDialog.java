/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ProfileDialog extends JDialog {
    private String userID;
    private UserDataHandler userHandler;
    private JPasswordField oldPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    
    public ProfileDialog(JFrame parent, String userID) {
        super(parent, "User Profile", true);
        this.userID = userID;
        this.userHandler = UserDataHandler.getInstance();
        
        initUI();
        pack();
        setLocationRelativeTo(parent);
    }
    
    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("User Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 102, 204));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JLabel userLabel = new JLabel("User ID: " + userID);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        userLabel.setForeground(Color.DARK_GRAY);
        headerPanel.add(userLabel, BorderLayout.EAST);
        
        // USER DETAILS 
        User user = userHandler.getUserByID(userID);
        
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            "User Information"
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // User ID
        gbc.gridx = 0; gbc.gridy = 0;
        detailsPanel.add(new JLabel("User ID:"), gbc);
        JTextField idField = new JTextField(user.getUserID());
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 0;
        detailsPanel.add(idField, gbc);
        
        // Name
        gbc.gridx = 0; gbc.gridy = 1;
        detailsPanel.add(new JLabel("Name:"), gbc);
        JTextField nameField = new JTextField(user.getName());
        nameField.setEditable(false);
        nameField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 1;
        detailsPanel.add(nameField, gbc);
        
        // Role
        gbc.gridx = 0; gbc.gridy = 2;
        detailsPanel.add(new JLabel("Role:"), gbc);
        JTextField roleField = new JTextField(user.getRole());
        roleField.setEditable(false);
        roleField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 2;
        detailsPanel.add(roleField, gbc);
        
        // Email
        gbc.gridx = 0; gbc.gridy = 3;
        detailsPanel.add(new JLabel("Email:"), gbc);
        JTextField emailField = new JTextField(user.getEmail());
        emailField.setEditable(false);
        emailField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 3;
        detailsPanel.add(emailField, gbc);
        
        // CHANGE PASSWORD 
        JPanel passwordPanel = new JPanel(new GridBagLayout());
        passwordPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            "Change Password"
        ));
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(8, 8, 8, 8);
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        gbc2.anchor = GridBagConstraints.WEST;
        
        // Old Password
        gbc2.gridx = 0; gbc2.gridy = 0;
        passwordPanel.add(new JLabel("Old Password:"), gbc2);
        oldPasswordField = new JPasswordField(20);
        oldPasswordField.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        gbc2.gridx = 1; gbc2.gridy = 0;
        passwordPanel.add(oldPasswordField, gbc2);
        
        // New Password
        gbc2.gridx = 0; gbc2.gridy = 1;
        passwordPanel.add(new JLabel("New Password:"), gbc2);
        newPasswordField = new JPasswordField(20);
        newPasswordField.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        gbc2.gridx = 1; gbc2.gridy = 1;
        passwordPanel.add(newPasswordField, gbc2);
        
        // Confirm Password
        gbc2.gridx = 0; gbc2.gridy = 2;
        passwordPanel.add(new JLabel("Confirm Password:"), gbc2);
        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        gbc2.gridx = 1; gbc2.gridy = 2;
        passwordPanel.add(confirmPasswordField, gbc2);
        
        // BUTTONS 
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton changePasswordBtn = new JButton("Change Password");
        changePasswordBtn.setBackground(new Color(0, 102, 204));
        changePasswordBtn.setForeground(Color.BLACK);
        changePasswordBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        changePasswordBtn.setFocusPainted(false);
        changePasswordBtn.addActionListener(e -> changePassword());
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(220, 53, 69));
        logoutBtn.setForeground(Color.BLACK);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> logout());
        
        JButton closeBtn = new JButton("Close");
        closeBtn.setBackground(Color.LIGHT_GRAY);
        closeBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        closeBtn.setFocusPainted(false);
        closeBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(changePasswordBtn);
        buttonPanel.add(logoutBtn);
        buttonPanel.add(closeBtn);
        
        //  ASSEMBLE PANELS 
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(detailsPanel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(passwordPanel);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void changePassword() {
        String oldPassword = new String(oldPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        // Validation
        if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all password fields!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                "New password and confirm password do not match!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (newPassword.length() < 6) {
            JOptionPane.showMessageDialog(this,
                "New password must be at least 6 characters long!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Verify old password
        User user = userHandler.getUserByID(userID);
        if (user == null || !user.getPassword().equals(oldPassword)) {
            JOptionPane.showMessageDialog(this,
                "Old password is incorrect!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Update password (in real application, this would update the database)
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to change your password?",
            "Confirm Password Change",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Update user password
            user.setPassword(newPassword);
            
            // Save to file
            boolean success = userHandler.updateUser(user);
            
            if (success) {
                JOptionPane.showMessageDialog(this,
                    "Password changed successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Clear fields
                oldPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to change password!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose(); // Close profile dialog
            ((JFrame) SwingUtilities.getWindowAncestor(this)).dispose();
            
            // Return to login page
            SwingUtilities.invokeLater(() -> {
                new loginPageUI().setVisible(true);
            });
        }
    }
}

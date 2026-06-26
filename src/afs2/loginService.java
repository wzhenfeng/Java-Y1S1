/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class loginService {
    private static final String USERS_FILE = "users.txt";
    private Map<String, User> users;
    
    public loginService() {
        users = new HashMap<>();
        loadUsers();
    }
    
    private void loadUsers() {
        try {
            if (!Files.exists(Paths.get(USERS_FILE))) {
                System.err.println("Error: users.txt file not found at " + USERS_FILE);
                System.err.println("Please make sure the data folder and users.txt file exist.");
                return;
            }
            
            List<String> lines = Files.readAllLines(Paths.get(USERS_FILE));
            for (int i = 1; i < lines.size(); i++) { // Skip header
                String[] parts = lines.get(i).split(",", -1);
                if (parts.length >= 5) {
                    String academicLeaderID = null;
                    if (parts.length >= 6 && !parts[5].trim().isEmpty()) {
                        academicLeaderID = parts[5].trim();
                    }
                    
                    User user = new User(
                        parts[0].trim(),  // userID
                        parts[1].trim(),  // password
                        parts[2].trim(),  // role
                        parts[3].trim(),  // name
                        parts[4].trim(),  // email
                        academicLeaderID  // academicLeaderID (can be null)
                    );
                    users.put(user.getUserID(), user);
                    System.out.println("Loaded user: " + user.getUserID() + " - " + user.getName());
                }
            }
            System.out.println("Total users loaded: " + users.size());
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public User verify(String userID, String password) {
        User user = users.get(userID);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
    
    public User getUserById(String userID) {
        return users.get(userID);
    }
    
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }
    
    public boolean resetPassword(String userID, String newPassword) {
        // Check if user exists
        if (!users.containsKey(userID)) {
            System.err.println("User not found: " + userID);
            return false;
        }
        
        // Update the user's password in memory
        User user = users.get(userID);
        user.setPassword(newPassword);
        users.put(userID, user);
        
        // Save the updated user list to file
        return saveUsersToFile();
    }

    private boolean saveUsersToFile() {
        try {
            // Create a list to hold all lines
            List<String> lines = new ArrayList<>();
            
            // Add header
            lines.add("userID,password,role,name,email,academicLeaderID");
            
            // Add all users
            for (User user : users.values()) {
                String academicLeaderID = user.getAcademicLeaderID() != null ? user.getAcademicLeaderID() : "";
                String line = String.format("%s,%s,%s,%s,%s,%s",
                    user.getUserID(),
                    user.getPassword(),
                    user.getRole(),
                    user.getName(),
                    user.getEmail(),
                    academicLeaderID
                );
                lines.add(line);
            }
            
            // Write all lines to file
            Files.write(Paths.get(USERS_FILE), lines);
            
            System.out.println("Users saved successfully to " + USERS_FILE);
            return true;
            
        } catch (IOException e) {
            System.err.println("Error saving users to file: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean resetPasswordWithConfirmation(String userID, String newPassword, String confirmPassword) {
        // Validate inputs
        if (userID == null || userID.trim().isEmpty()) {
            System.err.println("User ID cannot be empty");
            return false;
        }
        
        if (newPassword == null || newPassword.trim().isEmpty()) {
            System.err.println("New password cannot be empty");
            return false;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            System.err.println("Passwords do not match");
            return false;
        }
        
        if (newPassword.length() < 6) {
            System.err.println("Password must be at least 6 characters long");
            return false;
        }
        
        // Call the main resetPassword method
        return resetPassword(userID, newPassword);
    }
    
    public boolean changePasswordWithVerification(String userID, String currentPassword, String newPassword) {
        // Verify current password first
        User user = verify(userID, currentPassword);
        if (user == null) {
            System.err.println("Current password is incorrect");
            return false;
        }
        
        // Check if new password is different from current password
        if (currentPassword.equals(newPassword)) {
            System.err.println("New password must be different from current password");
            return false;
        }
        
        // Reset the password
        return resetPassword(userID, newPassword);
    }
    
    public boolean resetPasswordByEmail(String email, String newPassword) {
        // Find user by email
        String userID = null;
        for (User user : users.values()) {
            if (email.equalsIgnoreCase(user.getEmail())) {
                userID = user.getUserID();
                break;
            }
        }
        
        if (userID == null) {
            System.err.println("No user found with email: " + email);
            return false;
        }
        
        // Reset the password
        return resetPassword(userID, newPassword);
    }
    
    public boolean userExists(String userID) {
        return users.containsKey(userID);
    }
    
    public String getUserEmail(String userID) {
        User user = users.get(userID);
        return user != null ? user.getEmail() : null;
    }
}

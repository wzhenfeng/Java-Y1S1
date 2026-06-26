/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class UserDataHandler {
    private static final String USERS_FILE = "users.txt";
    private List<User> users;
    private static UserDataHandler instance;
    
    private UserDataHandler() {
        users = new ArrayList<>();
        loadUsers();
    }
    
    public static synchronized UserDataHandler getInstance() {
        if (instance == null) {
            instance = new UserDataHandler();
        }
        return instance;
    }
    
    public List<User> loadUsers() {
        users.clear();
        try {
            List<String> lines = Files.readAllLines(Paths.get(USERS_FILE));
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",", -1);
                if (parts.length >= 5) {
                    String academicLeaderID = (parts.length >= 6) ? parts[5].trim() : null;
                    User user = new User(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim(),
                        academicLeaderID
                    );
                    users.add(user);
                }
                
            }
        } catch (IOException e) {
            System.err.println("Error loading users from " + USERS_FILE + ": " + e.getMessage());
        }
        return users;
    }
    
    public void saveUsersToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            writer.println("userID,password,role,name,email");
            for (User user : users) {
                writer.println(user.toString());
            }
            System.out.println("Users saved to file successfully!");
        } catch (IOException e) {
            System.err.println("Error saving users to file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public boolean addUser(User newUser) {
        // Check if user already exists
        for (User user : users) {
            if (user.getUserID().equals(newUser.getUserID())) {
                return false; // User ID already exists
            }
        }
        
        users.add(newUser);
        saveUsersToFile();
        return true;
    }
    
    public boolean updateUser(User updatedUser) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserID().equals(updatedUser.getUserID())) {
                users.set(i, updatedUser);
                saveUsersToFile();
                return true;
            }
        }
        return false; // User not found
    }
    
    public boolean deleteUser(String userID) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserID().equals(userID)) {
                users.remove(i);
                saveUsersToFile();
                return true;
            }
        }
        return false; // User not found
    }
    
    public User authenticateUser(String userID, String password) {
        loadUsers();
        for (User user : users) {
            if (user.getUserID().equals(userID) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }
    
    public User getUserByID(String userID) {
        loadUsers();
        for (User user : users) {
            if (user.getUserID().equals(userID)) {
                return user;
            }
        }
        return null;
    }
    
    public List<User> getAllUsers() {
        loadUsers();
        return new ArrayList<>(users);
    }
    
    // Add new method to get lecturers by academic leader
    public List<User> getLecturersByAcademicLeader(String academicLeaderID) {
        loadUsers();
        List<User> lecturers = new ArrayList<>();
        for (User user : users) {
            if (user.getRole().equals("LECTURER") && 
                academicLeaderID.equals(user.getAcademicLeaderID())) {
                lecturers.add(user);
            }
        }
        return lecturers;
    }

    // Add method to get available lecturers (not assigned to any academic leader)
    public List<User> getUnassignedLecturers() {
        loadUsers();
        List<User> unassigned = new ArrayList<>();
        for (User user : users) {
            if (user.getRole().equals("LECTURER") && 
                (user.getAcademicLeaderID() == null || user.getAcademicLeaderID().isEmpty())) {
                unassigned.add(user);
            }
        }
        return unassigned;
    }
    
    public List<User> getUsersByRole(String role) {
        loadUsers();
        List<User> result = new ArrayList<>();
        for (User user : users) {
            if (user.getRole().equals(role)) {
                result.add(user);
            }
        }
        return result;
}
}

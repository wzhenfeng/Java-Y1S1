/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

public class User {
    private String userID;
    private String password;
    private String role;  // Changed from Role enum to String for compatibility
    private String name;
    private String email;
    private String academicLeaderID;
    
    public User(String userID, String password, String role, String name, String email, String academicLeaderID) {
        this.userID = userID;
        this.password = password;
        this.role = role;
        this.name = name;
        this.email = email;
        this.academicLeaderID = academicLeaderID;
    }
    
    // Getters and Setters
    public String getUserID() { return userID; }
    public void setUserID(String userID) { this.userID = userID; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getAcademicLeaderID() { return academicLeaderID; }
    public void setAcademicLeaderID(String academicLeaderID) { this.academicLeaderID = academicLeaderID; }
    
    // For backward compatibility
    public String getUsername() { return userID; }
    public String getFullname() { return name; }
    
    @Override
    public String toString() {
        if (academicLeaderID != null && !academicLeaderID.isEmpty()) {
            return userID + "," + password + "," + role + "," + name + "," + email + "," + academicLeaderID;
        }
        return userID + "," + password + "," + role + "," + name + "," + email;
    }
}
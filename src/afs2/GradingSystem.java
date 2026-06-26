/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.Serializable;

public class GradingSystem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String grade;
    private int minMarks;
    private int maxMarks;
    private double gradePoints;
    private String description;
    
    public GradingSystem() {}
    
    public GradingSystem(String grade, int minMarks, int maxMarks, double gradePoints, String description) {
        this.grade = grade;
        this.minMarks = minMarks;
        this.maxMarks = maxMarks;
        this.gradePoints = gradePoints;
        this.description = description;
    }
    
    // Getters and Setters
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    
    public int getMinMarks() { return minMarks; }
    public void setMinMarks(int minMarks) { this.minMarks = minMarks; }
    
    public int getMaxMarks() { return maxMarks; }
    public void setMaxMarks(int maxMarks) { this.maxMarks = maxMarks; }
    
    public double getGradePoints() { return gradePoints; }
    public void setGradePoints(double gradePoints) { this.gradePoints = gradePoints; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    @Override
    public String toString() {
        return grade + "," + minMarks + "," + maxMarks + "," + gradePoints + "," + description;
    }
}

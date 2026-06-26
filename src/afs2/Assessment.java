/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Assessment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String assessmentID;
    private String classID;
    private AssessmentType assessmentType;
    private String title;
    private double totalMarks;
    private double weightage;
    private LocalDate dueDate;
    private AssessmentStatus status;
    
    public enum AssessmentType {
        ASSIGNMENT, EXAM, QUIZ, PROJECT, PRESENTATION
    }
    
    public enum AssessmentStatus {
        ACTIVE, INACTIVE, GRADED, PENDING
    }
    
    public Assessment() {}
    
    public Assessment(String assessmentID, String classID, AssessmentType assessmentType, 
                      String title, double totalMarks, double weightage, 
                      LocalDate dueDate, AssessmentStatus status) {
        this.assessmentID = assessmentID;
        this.classID = classID;
        this.assessmentType = assessmentType;
        this.title = title;
        this.totalMarks = totalMarks;
        this.weightage = weightage;
        this.dueDate = dueDate;
        this.status = status;
    }
    
    // Getters and Setters
    public String getAssessmentID() { return assessmentID; }
    public void setAssessmentID(String assessmentID) { this.assessmentID = assessmentID; }
    
    public String getClassID() { return classID; }
    public void setClassID(String classID) { this.classID = classID; }
    
    public AssessmentType getAssessmentType() { return assessmentType; }
    public void setAssessmentType(AssessmentType assessmentType) { this.assessmentType = assessmentType; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public double getTotalMarks() { return totalMarks; }
    public void setTotalMarks(double totalMarks) { this.totalMarks = totalMarks; }
    
    public double getWeightage() { return weightage; }
    public void setWeightage(double weightage) { this.weightage = weightage; }
    
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    
    public AssessmentStatus getStatus() { return status; }
    public void setStatus(AssessmentStatus status) { this.status = status; }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return assessmentID + "," + classID + "," + assessmentType + "," + title + "," + 
               totalMarks + "," + weightage + "," + dueDate.format(formatter) + "," + status;
    }
}
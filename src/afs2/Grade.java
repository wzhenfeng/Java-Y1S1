/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Grade implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String gradeID;
    private String studentID;
    private String assessmentID;
    private double marks;
    private String grade;
    private String feedback;
    private LocalDate submittedDate;
    private LocalDate gradedDate;
    
    public Grade(String gradeID, String studentID, String assessmentID, double marks, 
                 String grade, String feedback, LocalDate submittedDate, LocalDate gradedDate) {
        this.gradeID = gradeID;
        this.studentID = studentID;
        this.assessmentID = assessmentID;
        this.marks = marks;
        this.grade = grade;
        this.feedback = feedback != null ? feedback : "";
        this.submittedDate = submittedDate;
        this.gradedDate = gradedDate;
    }
    
    // Getters and Setters
    public String getGradeID() { return gradeID; }
    public void setGradeID(String gradeID) { this.gradeID = gradeID; }
    
    public String getStudentID() { return studentID; }
    public void setStudentID(String studentID) { this.studentID = studentID; }
    
    public String getAssessmentID() { return assessmentID; }
    public void setAssessmentID(String assessmentID) { this.assessmentID = assessmentID; }
    
    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }
    
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    
    public String getFeedback() { return feedback != null ? feedback : ""; }
    public void setFeedback(String feedback) { this.feedback = feedback != null ? feedback : ""; }
    
    public LocalDate getSubmittedDate() { return submittedDate; }
    public void setSubmittedDate(LocalDate submittedDate) { this.submittedDate = submittedDate; }
    
    public LocalDate getGradedDate() { return gradedDate; }
    public void setGradedDate(LocalDate gradedDate) { this.gradedDate = gradedDate; }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return gradeID + "," + studentID + "," + assessmentID + "," + marks + "," + 
               grade + "," + feedback + "," + 
               submittedDate.format(formatter) + "," + gradedDate.format(formatter);
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FeedbackComment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String commentID;
    private String studentID;
    private String lecturerID;
    private String classID;
    private String comment;
    private LocalDate date;
    
    public FeedbackComment() {}
    
    public FeedbackComment(String commentID, String studentID, String lecturerID, 
                          String classID, String comment, LocalDate date) {
        this.commentID = commentID;
        this.studentID = studentID;
        this.lecturerID = lecturerID;
        this.classID = classID;
        this.comment = comment;
        this.date = date;
    }
    
    // Getters and Setters
    public String getCommentID() { return commentID; }
    public void setCommentID(String commentID) { this.commentID = commentID; }
    
    public String getStudentID() { return studentID; }
    public void setStudentID(String studentID) { this.studentID = studentID; }
    
    public String getLecturerID() { return lecturerID; }
    public void setLecturerID(String lecturerID) { this.lecturerID = lecturerID; }
    
    public String getClassID() { return classID; }
    public void setClassID(String classID) { this.classID = classID; }
    
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return commentID + "," + studentID + "," + lecturerID + "," + classID + "," + 
               comment + "," + date.format(formatter);
    }
}

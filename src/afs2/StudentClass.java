/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StudentClass implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String studentID;
    private String classID;
    private LocalDate enrollmentDate;
    private EnrollmentStatus status;
    
    public enum EnrollmentStatus {
        ENROLLED, WITHDRAWN, COMPLETED, FAILED
    }
    
    public StudentClass() {}
    
    public StudentClass(String studentID, String classID, LocalDate enrollmentDate, EnrollmentStatus status) {
        this.studentID = studentID;
        this.classID = classID;
        this.enrollmentDate = enrollmentDate;
        this.status = status;
    }
    
    // Getters and Setters
    public String getStudentID() { return studentID; }
    public void setStudentID(String studentID) { this.studentID = studentID; }
    
    public String getClassID() { return classID; }
    public void setClassID(String classID) { this.classID = classID; }
    
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }
    
    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return studentID + "," + classID + "," + enrollmentDate.format(formatter) + "," + status;
    }
}

package afs2;

import java.time.LocalDateTime;

public class RemarkRequest {
    public enum Status {
        PENDING, APPROVED, REJECTED
    }
    
    private String remarkID;
    private String studentID;
    private String lecturerID;
    private String assessmentID;
    private Status status;
    private LocalDateTime requestDate;
    private String reason; // Optional: You might want to add this field
    
    // Constructor
    public RemarkRequest(String remarkID, String studentID, String lecturerID, 
                        String assessmentID, Status status) {
        this.remarkID = remarkID;
        this.studentID = studentID;
        this.lecturerID = lecturerID;
        this.assessmentID = assessmentID;
        this.status = status;
        this.requestDate = LocalDateTime.now();
    }
    
    // Constructor with reason
    public RemarkRequest(String remarkID, String studentID, String lecturerID, 
                        String assessmentID, Status status, String reason) {
        this(remarkID, studentID, lecturerID, assessmentID, status);
        this.reason = reason;
    }
    
    // Getters and Setters
    public String getRemarkID() {
        return remarkID;
    }
    
    public void setRemarkID(String remarkID) {
        this.remarkID = remarkID;
    }
    
    public String getStudentID() {
        return studentID;
    }
    
    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }
    
    public String getLecturerID() {
        return lecturerID;
    }
    
    public void setLecturerID(String lecturerID) {
        this.lecturerID = lecturerID;
    }
    
    public String getAssessmentID() {
        return assessmentID;
    }
    
    public void setAssessmentID(String assessmentID) {
        this.assessmentID = assessmentID;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public LocalDateTime getRequestDate() {
        return requestDate;
    }
    
    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    // Convert to CSV format for saving
    public String toCSV() {
        return String.format("%s,%s,%s,%s,%s",
            remarkID,
            studentID,
            lecturerID,
            assessmentID,
            status.toString()
        );
    }
    
    // Parse from CSV line
    public static RemarkRequest fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 5) {
            return new RemarkRequest(
                parts[0].trim(), // remarkID
                parts[1].trim(), // studentID
                parts[2].trim(), // lecturerID
                parts[3].trim(), // assessmentID
                Status.valueOf(parts[4].trim()) // status
            );
        }
        return null;
    }
    
    @Override
    public String toString() {
        return "RemarkRequest{" +
                "remarkID='" + remarkID + '\'' +
                ", studentID='" + studentID + '\'' +
                ", lecturerID='" + lecturerID + '\'' +
                ", assessmentID='" + assessmentID + '\'' +
                ", status=" + status +
                ", requestDate=" + requestDate +
                ", reason='" + reason + '\'' +
                '}';
    }
}
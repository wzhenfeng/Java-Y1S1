/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Announcement {
    private String announcementID;
    private String title;
    private String content;
    private String postedBy;
    private LocalDate postDate;
    private LocalDate expiryDate;
    private Priority priority;
    
    public enum Priority {
        HIGH, MEDIUM, LOW
    }
    
    public Announcement(String announcementID, String title, String content, String postedBy,
                        LocalDate postDate, LocalDate expiryDate, Priority priority) {
        this.announcementID = announcementID;
        this.title = title;
        this.content = content;
        this.postedBy = postedBy;
        this.postDate = postDate;
        this.expiryDate = expiryDate;
        this.priority = priority;
    }
    
    // Constructor with String dates (for file loading)
    public Announcement(String announcementID, String title, String content, String postedBy,
                        String postDate, String expiryDate, String priority) {
        this.announcementID = announcementID;
        this.title = title;
        this.content = content;
        this.postedBy = postedBy;
        this.postDate = LocalDate.parse(postDate);
        this.expiryDate = LocalDate.parse(expiryDate);
        this.priority = Priority.valueOf(priority);
    }
    
    // Getters
    public String getAnnouncementID() { return announcementID; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getPostedBy() { return postedBy; }
    public LocalDate getPostDate() { return postDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public Priority getPriority() { return priority; }
    
    // Setters
    public void setAnnouncementID(String announcementID) { this.announcementID = announcementID; }
    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setPostedBy(String postedBy) { this.postedBy = postedBy; }
    public void setPostDate(LocalDate postDate) { this.postDate = postDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public void setPriority(Priority priority) { this.priority = priority; }
    
    // Get priority as String
    public String getPriorityString() {
        return priority.toString();
    }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return announcementID + "," + title + "," + content + "," + postedBy + "," + 
               postDate.format(formatter) + "," + expiryDate.format(formatter) + "," + priority;
    }
}
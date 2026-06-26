/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.Serializable;

public class ClassEntity implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String classID;
    private String moduleCode;
    private String lecturerID;
    private String schedule;
    private String room;
    private int maxStudents;
    private int currentEnrollment;
    private boolean isActive;
    
    public ClassEntity() {}
    
    public ClassEntity(String classID, String moduleCode, String lecturerID, String schedule, 
                       String room, int maxStudents, int currentEnrollment, boolean isActive) {
        this.classID = classID;
        this.moduleCode = moduleCode;
        this.lecturerID = lecturerID;
        this.schedule = schedule;
        this.room = room;
        this.maxStudents = maxStudents;
        this.currentEnrollment = currentEnrollment;
        this.isActive = isActive;
    }

    public boolean isIsActive() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }
    
    // Getters and Setters
    public String getClassID() { return classID; }
    public void setClassID(String classID) { this.classID = classID; }
    
    public String getModuleCode() { return moduleCode; }
    public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }
    
    public String getLecturerID() { return lecturerID; }
    public void setLecturerID(String lecturerID) { this.lecturerID = lecturerID; }
    
    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
    
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    
    public int getMaxStudents() { return maxStudents; }
    public void setMaxStudents(int maxStudents) { this.maxStudents = maxStudents; }
    
    public int getCurrentEnrollment() { return currentEnrollment; }
    public void setCurrentEnrollment(int currentEnrollment) { this.currentEnrollment = currentEnrollment; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    @Override
    public String toString() {
        return classID + "," + moduleCode + "," + lecturerID + "," + schedule + "," + 
               room + "," + maxStudents + "," + currentEnrollment + "," + isActive;
    }
}

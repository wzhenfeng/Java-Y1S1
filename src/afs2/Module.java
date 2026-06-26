/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.Serializable;

public class Module implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String moduleCode;
    private String moduleName;
    private int credits;
    private int semester;
    private int academicYear;
    private String academicLeaderID;
    private String assignedLecturerID;
    private boolean isActive;
    
    public Module() {}
    
    public Module(String moduleCode, String moduleName, int credits, int semester, 
                  int academicYear, String academicLeaderID, boolean isActive) {
        this.moduleCode = moduleCode;
        this.moduleName = moduleName;
        this.credits = credits;
        this.semester = semester;
        this.academicYear = academicYear;
        this.academicLeaderID = academicLeaderID;
        this.assignedLecturerID = "";
        this.isActive = isActive;
    }
    
    // Getters and Setters
    public String getModuleCode() { return moduleCode; }
    public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }
    
    public String getModuleName() { return moduleName; }
    public void setModuleName(String moduleName) { this.moduleName = moduleName; }
    
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    
    public int getAcademicYear() { return academicYear; }
    public void setAcademicYear(int academicYear) { this.academicYear = academicYear; }
    
    public String getAcademicLeaderID() { return academicLeaderID; }
    public void setAcademicLeaderID(String academicLeaderID) { this.academicLeaderID = academicLeaderID; }
    
    public String getAssignedLecturerID() { return assignedLecturerID; }
    public void setAssignedLecturerID(String assignedLecturerID) { this.assignedLecturerID = assignedLecturerID; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    @Override
    public String toString() {
        return moduleCode + "," + moduleName + "," + credits + "," + semester + "," + 
               academicYear + "," + academicLeaderID + "," + isActive;
    }
    
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RemarkRequestDataHandler {
    private static RemarkRequestDataHandler instance;
    private List<RemarkRequest> remarkRequests;
    private static final String FILE_PATH = "remark_request.txt";
    private static final Logger LOGGER = Logger.getLogger(RemarkRequestDataHandler.class.getName());
    
    // Private constructor for singleton pattern
    private RemarkRequestDataHandler() {
        remarkRequests = new ArrayList<>();
        loadRemarkRequests();
    }
    
    // Get singleton instance
    public static RemarkRequestDataHandler getInstance() {
        if (instance == null) {
            instance = new RemarkRequestDataHandler();
        }
        return instance;
    }
    
    // Load remark requests from file
    public void loadRemarkRequests() {
        remarkRequests.clear();
        
        try {
            Path path = Paths.get(FILE_PATH);
            if (!Files.exists(path)) {
                System.out.println("Remark request file not found. Creating new file.");
                // Create header for new file
                Files.write(path, "remarkID,studentID,lecturerID,assessmentID,status\n".getBytes(), 
                    StandardOpenOption.CREATE);
                return;
            }
            
            List<String> lines = Files.readAllLines(path);
            
            // Skip header line
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (!line.isEmpty()) {
                    RemarkRequest request = RemarkRequest.fromCSV(line);
                    if (request != null) {
                        remarkRequests.add(request);
                    }
                }
            }
            
            System.out.println("Loaded " + remarkRequests.size() + " remark requests from file.");
            
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error loading remark requests from file: " + e.getMessage(), e);
            System.err.println("Error loading remark requests: " + e.getMessage());
        }
    }
    
    // Save remark requests to file
    public boolean saveRemarkRequests() {
        try {
            List<String> lines = new ArrayList<>();
            lines.add("remarkID,studentID,lecturerID,assessmentID,status");
            
            for (RemarkRequest request : remarkRequests) {
                lines.add(request.toCSV());
            }
            
            Files.write(Paths.get(FILE_PATH), lines);
            System.out.println("Saved " + remarkRequests.size() + " remark requests to file.");
            return true;
            
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error saving remark requests to file: " + e.getMessage(), e);
            System.err.println("Error saving remark requests: " + e.getMessage());
            return false;
        }
    }
    
    // Add a new remark request
    public boolean addRemarkRequest(RemarkRequest request) {
        // Check if request ID already exists
        if (getRemarkRequestByID(request.getRemarkID()) != null) {
            System.err.println("Remark request with ID " + request.getRemarkID() + " already exists.");
            return false;
        }
        
        remarkRequests.add(request);
        System.out.println("Added remark request: " + request.getRemarkID());
        
        // Auto-save to file
        return saveRemarkRequests();
    }
    
    // Update existing remark request
    public boolean updateRemarkRequest(RemarkRequest updatedRequest) {
        for (int i = 0; i < remarkRequests.size(); i++) {
            RemarkRequest request = remarkRequests.get(i);
            if (request.getRemarkID().equals(updatedRequest.getRemarkID())) {
                remarkRequests.set(i, updatedRequest);
                System.out.println("Updated remark request: " + updatedRequest.getRemarkID());
                return saveRemarkRequests();
            }
        }
        
        System.err.println("Remark request not found for update: " + updatedRequest.getRemarkID());
        return false;
    }
    
    // Delete remark request by ID
    public boolean deleteRemarkRequest(String remarkID) {
        boolean removed = remarkRequests.removeIf(request -> request.getRemarkID().equals(remarkID));
        
        if (removed) {
            System.out.println("Deleted remark request: " + remarkID);
            return saveRemarkRequests();
        } else {
            System.err.println("Remark request not found for deletion: " + remarkID);
            return false;
        }
    }
    
    // Get all remark requests
    public List<RemarkRequest> getAllRemarkRequests() {
        return new ArrayList<>(remarkRequests);
    }
    
    // Get remark request by ID
    public RemarkRequest getRemarkRequestByID(String remarkID) {
        for (RemarkRequest request : remarkRequests) {
            if (request.getRemarkID().equals(remarkID)) {
                return request;
            }
        }
        return null;
    }
    
    // Get remark requests by student ID
    public List<RemarkRequest> getRemarkRequestsByStudent(String studentID) {
        List<RemarkRequest> result = new ArrayList<>();
        for (RemarkRequest request : remarkRequests) {
            if (request.getStudentID().equals(studentID)) {
                result.add(request);
            }
        }
        return result;
    }
    
    // Get remark requests by lecturer ID
    public List<RemarkRequest> getRemarkRequestsByLecturer(String lecturerID) {
        List<RemarkRequest> result = new ArrayList<>();
        for (RemarkRequest request : remarkRequests) {
            if (request.getLecturerID().equals(lecturerID)) {
                result.add(request);
            }
        }
        return result;
    }
    
    // Get remark requests by assessment ID
    public List<RemarkRequest> getRemarkRequestsByAssessment(String assessmentID) {
        List<RemarkRequest> result = new ArrayList<>();
        for (RemarkRequest request : remarkRequests) {
            if (request.getAssessmentID().equals(assessmentID)) {
                result.add(request);
            }
        }
        return result;
    }
    
    // Get remark requests by status
    public List<RemarkRequest> getRemarkRequestsByStatus(RemarkRequest.Status status) {
        List<RemarkRequest> result = new ArrayList<>();
        for (RemarkRequest request : remarkRequests) {
            if (request.getStatus() == status) {
                result.add(request);
            }
        }
        return result;
    }
    
    // Get pending remark requests for a lecturer
    public List<RemarkRequest> getPendingRequestsForLecturer(String lecturerID) {
        List<RemarkRequest> result = new ArrayList<>();
        for (RemarkRequest request : remarkRequests) {
            if (request.getLecturerID().equals(lecturerID) && 
                request.getStatus() == RemarkRequest.Status.PENDING) {
                result.add(request);
            }
        }
        return result;
    }
    
    // Approve remark request
    public boolean approveRemarkRequest(String remarkID, String lecturerID) {
        RemarkRequest request = getRemarkRequestByID(remarkID);
        
        if (request == null) {
            System.err.println("Remark request not found: " + remarkID);
            return false;
        }
        
        if (!request.getLecturerID().equals(lecturerID)) {
            System.err.println("Unauthorized: Lecturer " + lecturerID + 
                             " cannot approve request " + remarkID);
            return false;
        }
        
        request.setStatus(RemarkRequest.Status.APPROVED);
        System.out.println("Approved remark request: " + remarkID);
        return saveRemarkRequests();
    }
    
    // Reject remark request
    public boolean rejectRemarkRequest(String remarkID, String lecturerID) {
        RemarkRequest request = getRemarkRequestByID(remarkID);
        
        if (request == null) {
            System.err.println("Remark request not found: " + remarkID);
            return false;
        }
        
        if (!request.getLecturerID().equals(lecturerID)) {
            System.err.println("Unauthorized: Lecturer " + lecturerID + 
                             " cannot reject request " + remarkID);
            return false;
        }
        
        request.setStatus(RemarkRequest.Status.REJECTED);
        System.out.println("Rejected remark request: " + remarkID);
        return saveRemarkRequests();
    }
    
    // Generate new remark ID
    public String generateRemarkID() {
        int maxNumber = 0;
        for (RemarkRequest request : remarkRequests) {
            String id = request.getRemarkID();
            if (id.matches("REM\\d+")) {
                try {
                    int num = Integer.parseInt(id.substring(3));
                    if (num > maxNumber) maxNumber = num;
                } catch (NumberFormatException e) {
                    // Ignore invalid format
                }
            }
        }
        return String.format("REM%04d", maxNumber + 1);
    }
    
    // Check if student already has pending request for assessment
    public boolean hasPendingRequest(String studentID, String assessmentID) {
        for (RemarkRequest request : remarkRequests) {
            if (request.getStudentID().equals(studentID) && 
                request.getAssessmentID().equals(assessmentID) && 
                request.getStatus() == RemarkRequest.Status.PENDING) {
                return true;
            }
        }
        return false;
    }
    
    // Get statistics
    public int getTotalCount() {
        return remarkRequests.size();
    }
    
    public int getPendingCount() {
        return (int) remarkRequests.stream()
            .filter(r -> r.getStatus() == RemarkRequest.Status.PENDING)
            .count();
    }
    
    public int getApprovedCount() {
        return (int) remarkRequests.stream()
            .filter(r -> r.getStatus() == RemarkRequest.Status.APPROVED)
            .count();
    }
    
    public int getRejectedCount() {
        return (int) remarkRequests.stream()
            .filter(r -> r.getStatus() == RemarkRequest.Status.REJECTED)
            .count();
    }
    
    // Clear all data (for testing)
    public void clearData() {
        remarkRequests.clear();
        saveRemarkRequests();
        System.out.println("Cleared all remark request data.");
    }
    
}
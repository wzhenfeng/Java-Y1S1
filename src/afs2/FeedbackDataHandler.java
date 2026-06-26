/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FeedbackDataHandler {
    private static final String FEEDBACK_FILE = "feedback_comments.txt";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private List<FeedbackComment> feedbackComments;
    private static FeedbackDataHandler instance;
    
    private FeedbackDataHandler() {
        feedbackComments = new ArrayList<>();
        loadFeedbackComments();
    }
    
    public static synchronized FeedbackDataHandler getInstance() {
        if (instance == null) {
            instance = new FeedbackDataHandler();
        }
        return instance;
    }
    
    public List<FeedbackComment> loadFeedbackComments() {
        feedbackComments.clear();
        try {
            Path path = Paths.get(FEEDBACK_FILE);
            if (!Files.exists(path)) {
                String header = "commentID,studentID,lecturerID,classID,comment,date\n";
                Files.write(path, header.getBytes(), StandardOpenOption.CREATE);
                System.out.println("Created new feedback file: " + FEEDBACK_FILE);
                return feedbackComments;
            }
            
            List<String> lines = Files.readAllLines(path);
            
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split(",", -1);
                    if (parts.length >= 6) {
                        FeedbackComment feedback = new FeedbackComment(
                            parts[0].trim(),
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim(),
                            LocalDate.parse(parts[5].trim(), DATE_FORMATTER)
                        );
                        feedbackComments.add(feedback);
                    }
                }
            }
            System.out.println("Loaded " + feedbackComments.size() + " feedback comments.");
        } catch (IOException e) {
            System.err.println("Error loading feedback comments: " + e.getMessage());
        }
        return feedbackComments;
    }
    
    public List<FeedbackComment> getFeedbackForLecturer(String lecturerID) {
        List<FeedbackComment> result = new ArrayList<>();
        for (FeedbackComment feedback : feedbackComments) {
            if (feedback.getLecturerID().equals(lecturerID)) {
                result.add(feedback);
            }
        }
        return result;
    }
    
    public List<FeedbackComment> getFeedbackByStudent(String studentID) {
        List<FeedbackComment> result = new ArrayList<>();
        for (FeedbackComment feedback : feedbackComments) {
            if (feedback.getStudentID().equals(studentID)) {
                result.add(feedback);
            }
        }
        return result;
    }
    
    public List<FeedbackComment> getFeedbackByStudentAndClass(String studentID, String classID) {
        List<FeedbackComment> result = new ArrayList<>();
        for (FeedbackComment feedback : feedbackComments) {
            if (feedback.getStudentID().equals(studentID) && 
                feedback.getClassID().equals(classID)) {
                result.add(feedback);
            }
        }
        return result;
    }
    
    public List<FeedbackComment> getAllFeedbackComments() {
        return new ArrayList<>(feedbackComments);
    }
    
    
    public boolean addFeedbackComment(FeedbackComment feedback) {
        try {
            // Load existing comments first
            loadFeedbackComments();

            // Generate ID if not provided
            if (feedback.getCommentID() == null || feedback.getCommentID().isEmpty()) {
                int maxNumber = 0;
                for (FeedbackComment fc : feedbackComments) {
                    String id = fc.getCommentID();
                    if (id.matches("COM\\d+")) {
                        try {
                            int num = Integer.parseInt(id.substring(3));
                            if (num > maxNumber) maxNumber = num;
                        } catch (NumberFormatException e) {
                            // Ignore
                        }
                    }
                }
                String newID = String.format("COM%03d", maxNumber + 1);
                feedback.setCommentID(newID);
            }

            // Set current date if not provided
            if (feedback.getDate() == null) {
                feedback.setDate(LocalDate.now());
            }

            // Add to list
            feedbackComments.add(feedback);

            // Save to file
            return saveFeedbackComments();

        } catch (Exception e) {
            System.err.println("Error adding feedback: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private boolean saveFeedbackComments() {
        try {
            List<String> lines = new ArrayList<>();
            // Header
            lines.add("commentID,studentID,lecturerID,classID,comment,date");

            // Add all feedback comments
            for (FeedbackComment feedback : feedbackComments) {
                lines.add(feedback.toString());
            }

            // Write to file
            Files.write(Paths.get(FEEDBACK_FILE), lines);
            System.out.println("Saved " + feedbackComments.size() + " feedback comments.");
            return true;

        } catch (IOException e) {
            System.err.println("Error saving feedback: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
}
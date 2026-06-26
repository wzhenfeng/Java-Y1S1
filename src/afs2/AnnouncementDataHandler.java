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
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class AnnouncementDataHandler {
    private static final String ANNOUNCEMENTS_FILE = "announcements.txt";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private List<Announcement> announcements;
    private static AnnouncementDataHandler instance;
    
    private AnnouncementDataHandler() {
        announcements = new ArrayList<>();
        loadAnnouncements();
    }
    
    public static synchronized AnnouncementDataHandler getInstance() {
        if (instance == null) {
            instance = new AnnouncementDataHandler();
        }
        return instance;
    }
    
    public List<Announcement> loadAnnouncements() {
        announcements.clear();
        try {
            if (!Files.exists(Paths.get(ANNOUNCEMENTS_FILE))) {
                // Show dialog message instead of creating file
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(null,
                        "Announcements file not found: " + ANNOUNCEMENTS_FILE + "\n" +
                        "Please ensure the file exists in the data folder.",
                        "File Not Found",
                        JOptionPane.WARNING_MESSAGE);
                });
                return announcements; // Return empty list
            }
            
            List<String> lines = Files.readAllLines(Paths.get(ANNOUNCEMENTS_FILE));
            for (int i = 1; i < lines.size(); i++) { // Skip header
                String[] parts = lines.get(i).split(",", -1);
                if (parts.length >= 7) {
                    Announcement announcement = new Announcement(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim(),
                        parts[5].trim(),
                        parts[6].trim()
                    );
                    announcements.add(announcement);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading announcements from " + ANNOUNCEMENTS_FILE + ": " + e.getMessage());
        }
        return announcements;
    }

    
    public void saveAnnouncementsToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ANNOUNCEMENTS_FILE))) {
            writer.println("announcementID,title,content,postedBy,postDate,expiryDate,priority");
            for (Announcement announcement : announcements) {
                writer.println(announcement.toString());
            }
        } catch (IOException e) {
            System.err.println("Error saving announcements to file: " + e.getMessage());
        }
    }
    
    public boolean addAnnouncement(Announcement newAnnouncement) {
        announcements.add(newAnnouncement);
        saveAnnouncementsToFile();
        return true;
    }
    
    public boolean updateAnnouncement(Announcement updatedAnnouncement) {
        for (int i = 0; i < announcements.size(); i++) {
            if (announcements.get(i).getAnnouncementID().equals(updatedAnnouncement.getAnnouncementID())) {
                announcements.set(i, updatedAnnouncement);
                saveAnnouncementsToFile();
                return true;
            }
        }
        return false;
    }
    
    public boolean deleteAnnouncement(String announcementID) {
        for (int i = 0; i < announcements.size(); i++) {
            if (announcements.get(i).getAnnouncementID().equals(announcementID)) {
                announcements.remove(i);
                saveAnnouncementsToFile();
                return true;
            }
        }
        return false;
    }
    
    public Announcement getAnnouncementByID(String announcementID) {
        for (Announcement announcement : announcements) {
            if (announcement.getAnnouncementID().equals(announcementID)) {
                return announcement;
            }
        }
        return null;
    }
    
    public List<Announcement> getAllAnnouncements() {
        loadAnnouncements(); // Refresh data
        return new ArrayList<>(announcements);
    }
    
    public List<Announcement> getActiveAnnouncements() {
        loadAnnouncements(); // Refresh data
        LocalDate today = LocalDate.now();
        List<Announcement> activeAnnouncements = new ArrayList<>();
        
        for (Announcement announcement : announcements) {
            if (!announcement.getExpiryDate().isBefore(today)) {
                activeAnnouncements.add(announcement);
            }
        }
        
        // Sort by priority (HIGH first) and then by post date (newest first)
        activeAnnouncements.sort((a1, a2) -> {
            int priorityCompare = a2.getPriority().compareTo(a1.getPriority());
            if (priorityCompare != 0) return priorityCompare;
            return a2.getPostDate().compareTo(a1.getPostDate());
        });
        
        return activeAnnouncements;
    }
    
    public String generateNextAnnouncementID() {
        loadAnnouncements(); // Refresh data
        int maxNumber = 0;
        
        for (Announcement announcement : announcements) {
            String id = announcement.getAnnouncementID();
            if (id.startsWith("ANN")) {
                try {
                    int num = Integer.parseInt(id.substring(3));
                    if (num > maxNumber) {
                        maxNumber = num;
                    }
                } catch (NumberFormatException e) {
                    // Skip invalid IDs
                }
            }
        }
        
        return String.format("ANN%03d", maxNumber + 1);
    }
}
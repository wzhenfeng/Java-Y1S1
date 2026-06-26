/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;

public class AnnouncementDetailsDialog extends JDialog {
    
    public AnnouncementDetailsDialog(JDialog parent, Announcement announcement) {
        super(parent, "Announcement Details", true);
        initUI(announcement);
    }
    
    private void initUI(Announcement announcement) {
        setSize(600, 500);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));
        
        // Main content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title with priority indicator
        JPanel titlePanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel(announcement.getTitle());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        
        // Priority badge
        JLabel priorityLabel = new JLabel(getPriorityText(announcement.getPriority()));
        priorityLabel.setFont(new Font("Arial", Font.BOLD, 12));
        priorityLabel.setForeground(getPriorityColor(announcement.getPriority()));
        priorityLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        priorityLabel.setOpaque(true);
        priorityLabel.setBackground(Color.WHITE);
        priorityLabel.setBorder(BorderFactory.createLineBorder(getPriorityColor(announcement.getPriority()), 2));
        
        titlePanel.add(titleLabel, BorderLayout.WEST);
        titlePanel.add(priorityLabel, BorderLayout.EAST);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Information panel
        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        
        // Announcement ID
        addInfoRow(infoPanel, "Announcement ID:", announcement.getAnnouncementID());
        
        // Posted By
        addInfoRow(infoPanel, "Posted By:", announcement.getPostedBy());
        
        // Post Date
        addInfoRow(infoPanel, "Posted On:", announcement.getPostDate().format(formatter));
        
        // Expiry Date
        addInfoRow(infoPanel, "Expires On:", announcement.getExpiryDate().format(formatter));
        
        // Content area
        JLabel contentLabel = new JLabel("Content:");
        contentLabel.setFont(new Font("Arial", Font.BOLD, 14));
        contentLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        
        JTextArea contentArea = new JTextArea(announcement.getContent());
        contentArea.setFont(new Font("Arial", Font.PLAIN, 13));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        contentArea.setBackground(new Color(245, 245, 245));
        contentArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(null);
        
        // Add all components
        contentPanel.add(titlePanel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(infoPanel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(contentLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(contentScroll);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        buttonPanel.add(closeBtn);
        
        // Add to dialog
        add(contentPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void addInfoRow(JPanel panel, String label, String value) {
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Arial", Font.BOLD, 12));
        
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Arial", Font.PLAIN, 12));
        
        panel.add(labelComp);
        panel.add(valueComp);
    }
    
    private String getPriorityText(Announcement.Priority priority) {
        switch (priority) {
            case HIGH: return "HIGH PRIORITY";
            case MEDIUM: return "MEDIUM PRIORITY";
            case LOW: return "LOW PRIORITY";
            default: return priority.toString();
        }
    }
    
    private Color getPriorityColor(Announcement.Priority priority) {
        switch (priority) {
            case HIGH: return Color.RED;
            case MEDIUM: return Color.ORANGE;
            case LOW: return Color.GREEN;
            default: return Color.BLACK;
        }
    }
}
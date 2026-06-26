/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package afs2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

public class AnnouncementDialog extends JDialog {
    private JTable announcementsTable;
    private DefaultTableModel tableModel;
    private AnnouncementDataHandler dataHandler;
    private String currentUserID;
    
    public AnnouncementDialog(JFrame parent, String userID) {
        super(parent, "Announcements", true);
        this.currentUserID = userID;
        this.dataHandler = AnnouncementDataHandler.getInstance();
        initUI();
        loadAnnouncements();
    }
    
    private void initUI() {
        setSize(900, 600);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        headerPanel.setBackground(new Color(0, 102, 204));
        
        JLabel titleLabel = new JLabel("University Announcements");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel countLabel = new JLabel();
        countLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        countLabel.setForeground(Color.WHITE);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);
        rightPanel.add(countLabel);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        
        // Toolbar Panel
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolbarPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        // Table Panel
        String[] columnNames = {"Title", "Content", "Posted By", "Post Date", "Expiry Date", "Priority"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class;
            }
        };
        
        announcementsTable = new JTable(tableModel);
        announcementsTable.setRowHeight(80); // Increased row height for better content visibility
        announcementsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        announcementsTable.setFont(new Font("Arial", Font.PLAIN, 11));
        
        // Set column widths
        announcementsTable.getColumnModel().getColumn(0).setPreferredWidth(150); // Title
        announcementsTable.getColumnModel().getColumn(1).setPreferredWidth(350); // Content
        announcementsTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Posted By
        announcementsTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Post Date
        announcementsTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Expiry Date
        announcementsTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // Priority
        
        // Wrap text in content column
        announcementsTable.getColumnModel().getColumn(1).setCellRenderer(new TextAreaRenderer());
        
        // Add double-click listener to view details
        announcementsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showAnnouncementDetails();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(announcementsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Bottom Panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        bottomPanel.add(closeBtn);
        
        // Add all components
        add(headerPanel, BorderLayout.NORTH);
        add(toolbarPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Update count label when announcements are loaded
        tableModel.addTableModelListener(e -> {
            countLabel.setText(tableModel.getRowCount() + " announcement(s)");
        });
    }
    
    private void loadAnnouncements() {
        tableModel.setRowCount(0);
        
        List<Announcement> announcements = dataHandler.getActiveAnnouncements();
        
        // Sort by post date (newest first)
        announcements.sort(Comparator.comparing(Announcement::getPostDate).reversed());
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (Announcement announcement : announcements) {
            String priorityText = getPriorityWithColor(announcement.getPriority());
            
            tableModel.addRow(new Object[]{
                announcement.getTitle(),
                formatContent(announcement.getContent()),
                announcement.getPostedBy(),
                announcement.getPostDate().format(formatter),
                announcement.getExpiryDate().format(formatter),
                priorityText
            });
        }
    }
    
    private void showAnnouncementDetails() {
        int selectedRow = announcementsTable.getSelectedRow();
        if (selectedRow >= 0) {
            // Get the announcement title from selected row
            String title = (String) tableModel.getValueAt(selectedRow, 0);
            
            // Find the full announcement details
            Announcement selectedAnnouncement = null;
            List<Announcement> announcements = dataHandler.getActiveAnnouncements();
            
            for (Announcement announcement : announcements) {
                if (announcement.getTitle().equals(title)) {
                    selectedAnnouncement = announcement;
                    break;
                }
            }
            
            if (selectedAnnouncement != null) {
                // Create and show details dialog
                AnnouncementDetailsDialog detailsDialog = new AnnouncementDetailsDialog(
                    this, selectedAnnouncement);
                detailsDialog.setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                "Please select an announcement to view details.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private String formatContent(String content) {
        // Wrap content to multiple lines for better display
        return "<html><body style='width: 300px'>" + 
               content.replace("\n", "<br>") + 
               "</body></html>";
    }
    
    private String getPriorityWithColor(Announcement.Priority priority) {
        switch (priority) {
            case HIGH: return "<html><font color='red'><b>HIGH</b></font></html>";
            case MEDIUM: return "<html><font color='orange'><b>MEDIUM</b></font></html>";
            case LOW: return "<html><font color='green'><b>LOW</b></font></html>";
            default: return priority.toString();
        }
    }
    
    // Custom renderer for text wrapping in content column
    class TextAreaRenderer extends JTextArea implements javax.swing.table.TableCellRenderer {
        public TextAreaRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            if (isSelected) {
                setForeground(table.getSelectionForeground());
                setBackground(table.getSelectionBackground());
            } else {
                setForeground(table.getForeground());
                setBackground(table.getBackground());
            }
            
            setText(value != null ? value.toString().replaceAll("<[^>]*>", "") : "");
            setFont(table.getFont());
            
            // Adjust row height based on content
            int lineHeight = getFontMetrics(getFont()).getHeight();
            int textLength = getText().length();
            int lines = Math.max(1, (textLength * lineHeight) / 300);
            table.setRowHeight(row, lineHeight * lines + 5);
            
            return this;
        }
    }
}
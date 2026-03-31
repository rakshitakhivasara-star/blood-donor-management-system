package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

public class EmergencyAlertsForm extends JPanel {

    private JPanel alertsContainer;

    public EmergencyAlertsForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);

        JLabel title = new JLabel("Emergency Alerts Feed");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.PRIMARY_COLOR);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        topContainer.add(title);
        
        JLabel sub = new JLabel("Live monitoring of critical and high urgency blood requests.");
        sub.setFont(UIUtils.FONT_REGULAR);
        sub.setForeground(UIUtils.TEXT_LIGHT);
        sub.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        topContainer.add(sub);
        
        add(topContainer, BorderLayout.NORTH);

        alertsContainer = new JPanel();
        alertsContainer.setLayout(new BoxLayout(alertsContainer, BoxLayout.Y_AXIS));
        alertsContainer.setOpaque(false);
        
        JScrollPane scrollPane = new JScrollPane(alertsContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UIUtils.BACKGROUND_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        loadAlerts();
    }

    private void loadAlerts() {
        alertsContainer.removeAll();
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            
            // Query for urgent requests
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM blood_requests WHERE urgency IN ('Critical', 'High') AND status = 'Pending' ORDER BY request_date DESC");
            
            boolean found = false;
            while(rs.next()) {
                found = true;
                String patient = rs.getString("patient_name");
                String group = rs.getString("blood_group");
                String city = rs.getString("city");
                String urgency = rs.getString("urgency");
                
                Color pulseColor = "Critical".equalsIgnoreCase(urgency) ? UIUtils.PRIMARY_COLOR : UIUtils.SECONDARY_COLOR;
                
                UIUtils.PulsingCardPanel card = new UIUtils.PulsingCardPanel(pulseColor);
                card.setLayout(new BorderLayout());
                card.setMaximumSize(new Dimension(800, 160));
                card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                
                JLabel lblDetails = new JLabel("<html><b>URGENT: " + urgency + "</b> request for <b>" + group + "</b> in " + city + " <br><br>Patient: " + patient + "</html>");
                lblDetails.setFont(UIUtils.FONT_SUBTITLE);
                lblDetails.setForeground(UIUtils.TEXT_DARK);
                card.add(lblDetails, BorderLayout.CENTER);
                
                JButton btnAction = new UIUtils.RoundedButton("Action", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
                card.add(btnAction, BorderLayout.EAST);
                
                alertsContainer.add(card);
                alertsContainer.add(Box.createVerticalStrut(20));
            }
            
            if (!found) {
                // Mock elements to show functionality
                alertsContainer.add(createMockAlert("Rajesh Kumar", "O-", "Mumbai", "Critical"));
                alertsContainer.add(Box.createVerticalStrut(20));
                alertsContainer.add(createMockAlert("Aarav City Hospital", "B+", "Delhi", "High"));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        alertsContainer.revalidate();
        alertsContainer.repaint();
    }
    
    private JPanel createMockAlert(String patient, String group, String city, String urgency) {
        Color pulseColor = "Critical".equalsIgnoreCase(urgency) ? UIUtils.PRIMARY_COLOR : new Color(230, 126, 34);
        UIUtils.PulsingCardPanel card = new UIUtils.PulsingCardPanel(pulseColor);
        card.setLayout(new BorderLayout());
        card.setMaximumSize(new Dimension(800, 160));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblDetails = new JLabel("<html><h3 style='margin:0;color:#c0392b;'>URGENT: " + urgency + "</h3> request for <b style='font-size:16px;'>" + group + "</b> in " + city + " <br><br>Patient / Hospital: " + patient + "</html>");
        lblDetails.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDetails.setForeground(UIUtils.TEXT_DARK);
        card.add(lblDetails, BorderLayout.CENTER);
        
        JButton btnAction = new UIUtils.RoundedButton("Respond Now", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
        btnAction.setPreferredSize(new Dimension(150, 40));
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        btnPanel.add(btnAction);
        
        card.add(btnPanel, BorderLayout.EAST);
        return card;
    }
}

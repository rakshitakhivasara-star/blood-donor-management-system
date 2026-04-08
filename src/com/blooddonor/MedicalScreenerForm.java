package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MedicalScreenerForm extends JPanel {

    private JTextField txtDonorId;
    private JLabel lblDonorName;
    private JCheckBox chkTattoo, chkTravel, chkAntibiotics, chkPermanent;
    private JButton btnEvaluate;
    private JPanel resultPanel;
    private JLabel lblResultText;

    public MedicalScreenerForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Top Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Pre-Donation Medical Screener");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.PRIMARY_COLOR);
        headerPanel.add(title, BorderLayout.NORTH);
        
        JLabel subtitle = new JLabel("Enforces WHO safety guidelines by evaluating health deferrals dynamically.");
        subtitle.setFont(UIUtils.FONT_REGULAR);
        subtitle.setForeground(UIUtils.TEXT_LIGHT);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Center Container
        JPanel centerContainer = new JPanel(new GridLayout(1, 2, 30, 0));
        centerContainer.setOpaque(false);

        // Left Panel - Questionnaire
        UIUtils.CardPanel formCard = new UIUtils.CardPanel();
        formCard.setLayout(null);
        
        JLabel lblId = UIUtils.createLabel("Enter Target Donor ID:");
        lblId.setBounds(30, 30, 150, 20);
        formCard.add(lblId);

        txtDonorId = new UIUtils.RoundedTextField(10);
        txtDonorId.setBounds(30, 55, 120, 40);
        formCard.add(txtDonorId);

        JButton btnSearch = new UIUtils.RoundedButton("Fetch", UIUtils.SECONDARY_COLOR, new Color(31, 97, 141));
        btnSearch.setBounds(160, 55, 100, 40);
        btnSearch.addActionListener(e -> searchDonor());
        formCard.add(btnSearch);

        lblDonorName = new JLabel("Awaiting valid Donor ID...");
        lblDonorName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblDonorName.setForeground(new Color(150, 150, 150));
        lblDonorName.setBounds(30, 110, 300, 20);
        formCard.add(lblDonorName);

        JSeparator sep = new JSeparator();
        sep.setBounds(30, 140, 400, 10);
        formCard.add(sep);

        JLabel lblQuestions = new JLabel("Health Metrics & Recent Activity");
        lblQuestions.setFont(UIUtils.FONT_SUBTITLE);
        lblQuestions.setForeground(UIUtils.TEXT_DARK);
        lblQuestions.setBounds(30, 160, 300, 30);
        formCard.add(lblQuestions);

        chkTattoo = new JCheckBox("Tattoo, acupuncture, or piercing in the last 6 months (180 Day Deferral)");
        chkTattoo.setBounds(30, 200, 450, 25);
        chkTattoo.setOpaque(false);
        chkTattoo.setFont(UIUtils.FONT_REGULAR);
        formCard.add(chkTattoo);

        chkTravel = new JCheckBox("Traveled to high-risk malaria zone recently (1 Year Deferral)");
        chkTravel.setBounds(30, 240, 450, 25);
        chkTravel.setOpaque(false);
        chkTravel.setFont(UIUtils.FONT_REGULAR);
        formCard.add(chkTravel);

        chkAntibiotics = new JCheckBox("Currently feeling unwell or taking antibiotics (14 Day Deferral)");
        chkAntibiotics.setBounds(30, 280, 450, 25);
        chkAntibiotics.setOpaque(false);
        chkAntibiotics.setFont(UIUtils.FONT_REGULAR);
        formCard.add(chkAntibiotics);

        chkPermanent = new JCheckBox("Tested positive for HIV, Hepatitis B or C (Permanent Deferral)");
        chkPermanent.setBounds(30, 320, 450, 25);
        chkPermanent.setOpaque(false);
        chkPermanent.setForeground(UIUtils.PRIMARY_COLOR);
        chkPermanent.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formCard.add(chkPermanent);

        btnEvaluate = new UIUtils.RoundedButton("Execute Medical Evaluation", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
        btnEvaluate.setBounds(30, 380, 400, 50);
        btnEvaluate.setEnabled(false);
        btnEvaluate.addActionListener(e -> evaluateDonor());
        formCard.add(btnEvaluate);

        centerContainer.add(formCard);

        // Right Panel - Results Visualizer
        resultPanel = new UIUtils.CardPanel();
        resultPanel.setLayout(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        lblResultText = new JLabel("<html><center>Input a Donor ID and complete the questionnaire to lock in evaluation results.</center></html>", SwingConstants.CENTER);
        lblResultText.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblResultText.setForeground(Color.GRAY);
        resultPanel.add(lblResultText, BorderLayout.CENTER);

        centerContainer.add(resultPanel);

        add(centerContainer, BorderLayout.CENTER);
    }

    private void searchDonor() {
        if(txtDonorId.getText().trim().isEmpty()) return;
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT name, blood_group, status FROM donors WHERE id=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, Integer.parseInt(txtDonorId.getText().trim()));
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                lblDonorName.setText("Target: " + rs.getString("name") + " (" + rs.getString("blood_group") + ")");
                lblDonorName.setForeground(new Color(39, 174, 96));
                btnEvaluate.setEnabled(true);
            } else {
                lblDonorName.setText("Donor not found in registry.");
                lblDonorName.setForeground(UIUtils.PRIMARY_COLOR);
                btnEvaluate.setEnabled(false);
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Valid Integer ID Required.");
        }
    }

    private void evaluateDonor() {
        int deferralDays = 0;
        String status = "Available";
        String message = "";
        Color bannerColor = new Color(39, 174, 96); 

        if (chkPermanent.isSelected()) {
            deferralDays = 36500; // ~100 years
            status = "Permanently Deferred";
            message = "CRITICAL: Donor is permanently deferred due to serious viral infection history. Profile locked.";
            bannerColor = UIUtils.PRIMARY_COLOR;
        } else if (chkTravel.isSelected()) {
            deferralDays = 365;
            status = "Temporarily Deferred";
            message = "WARNING: Donor has been temporarily deferred for 1 Year due to high-risk zone travel.";
            bannerColor = new Color(230, 126, 34); // Orange
        } else if (chkTattoo.isSelected()) {
            deferralDays = 180;
            status = "Temporarily Deferred";
            message = "NOTICE: Donor deferred for 6 Months due to recent bodily piercings/tattoos.";
            bannerColor = new Color(241, 196, 15); // Yellow
        } else if (chkAntibiotics.isSelected()) {
            deferralDays = 14;
            status = "Temporarily Deferred";
            message = "NOTICE: Short-term deferral assigned. Donor advised to return post-recovery in 14 days.";
            bannerColor = new Color(241, 196, 15);
        } else {
            status = "Available";
            message = "CLEARED: Donor meets all WHO health baseline parameters. Cleared for immediate extraction.";
            bannerColor = new Color(39, 174, 96);
        }

        try {
            Connection con = DBConnection.getConnection();
            String query;
            if (deferralDays > 0) {
                query = "UPDATE donors SET status=?, next_eligible=DATE_ADD(CURDATE(), INTERVAL " + deferralDays + " DAY) WHERE id=?";
            } else {
                query = "UPDATE donors SET status=?, next_eligible=CURDATE() WHERE id=?";
            }
            
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, status);
            ps.setInt(2, Integer.parseInt(txtDonorId.getText().trim()));
            ps.executeUpdate();

            // Update UI
            lblResultText.setText("<html><center><h2 style='color:" + toHex(bannerColor) + ";'>" + status.toUpperCase() + "</h2>" + message + "</center></html>");
            lblResultText.setForeground(Color.DARK_GRAY);

            // Pulse effect to show completion
            resultPanel.setBackground(new Color(bannerColor.getRed(), bannerColor.getGreen(), bannerColor.getBlue(), 30));
            Timer t = new Timer(500, evt -> resultPanel.setBackground(Color.WHITE));
            t.setRepeats(false);
            t.start();
            
        } catch (Exception ex) {
             JOptionPane.showMessageDialog(this, "Failed to update donor record.");
        }
    }

    private String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}

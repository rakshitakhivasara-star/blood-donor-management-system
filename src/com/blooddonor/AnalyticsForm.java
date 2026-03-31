package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

public class AnalyticsForm extends JPanel {

    private UIUtils.PieChartPanel bloodGroupChart;
    private UIUtils.PieChartPanel cityChart;

    public AnalyticsForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Central Analytics Hub");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        chartsPanel.setOpaque(false);

        // Chart 1
        UIUtils.CardPanel card1 = new UIUtils.CardPanel();
        card1.setLayout(new BorderLayout());
        card1.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bloodGroupChart = new UIUtils.PieChartPanel("Donors by Blood Group");
        card1.add(bloodGroupChart, BorderLayout.CENTER);
        chartsPanel.add(card1);

        // Chart 2
        UIUtils.CardPanel card2 = new UIUtils.CardPanel();
        card2.setLayout(new BorderLayout());
        card2.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        cityChart = new UIUtils.PieChartPanel("Donors by Demographics (Mock Engine)");
        card2.add(cityChart, BorderLayout.CENTER);
        chartsPanel.add(card2);

        add(chartsPanel, BorderLayout.CENTER);

        loadAnalyticsData();
    }

    private void loadAnalyticsData() {
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            
            // Query for blood group breakdown
            ResultSet rs1 = con.createStatement().executeQuery("SELECT blood_group, COUNT(*) as count FROM donors GROUP BY blood_group");
            Color[] palette = {
                UIUtils.PRIMARY_COLOR, UIUtils.SECONDARY_COLOR, new Color(39, 174, 96), 
                new Color(241, 196, 15), new Color(155, 89, 182), new Color(230, 126, 34),
                new Color(52, 73, 94), new Color(26, 188, 156)
            };
            int i = 0;
            boolean hasData = false;
            while(rs1.next()) {
                hasData = true;
                bloodGroupChart.addData(rs1.getString("blood_group"), rs1.getInt("count"), palette[i % palette.length]);
                i++;
            }
            if(!hasData) {
                // Mock data if empty
                bloodGroupChart.addData("O+", 35, palette[0]);
                bloodGroupChart.addData("A+", 25, palette[1]);
                bloodGroupChart.addData("B+", 20, palette[2]);
                bloodGroupChart.addData("AB+", 10, palette[3]);
                bloodGroupChart.addData("O-", 10, palette[4]);
            }

            // query for demographics
            ResultSet rs2 = con.createStatement().executeQuery("SELECT gender, COUNT(*) as count FROM donors GROUP BY gender");
            i = 0;
            hasData = false;
            while(rs2.next()){
                hasData = true;
                cityChart.addData(rs2.getString("gender"), rs2.getInt("count"), palette[(i+3) % palette.length]);
                i++;
            }
            if(!hasData) {
                // Mock data
                cityChart.addData("Male", 60, palette[3]);
                cityChart.addData("Female", 38, palette[4]);
                cityChart.addData("Other", 2, palette[5]);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

package com.blooddonor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

public class ViewCampsForm extends JPanel {

    JTable table;
    DefaultTableModel model;

    public ViewCampsForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Upcoming Blood Camps");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        headerPanel.add(title, BorderLayout.WEST);
        
        UIUtils.RoundedButton btnRefresh = new UIUtils.RoundedButton("Refresh Dates", UIUtils.SECONDARY_COLOR, new Color(31, 97, 141));
        btnRefresh.setPreferredSize(new Dimension(150, 40));
        btnRefresh.addActionListener(e -> loadData());
        headerPanel.add(btnRefresh, BorderLayout.EAST);
        
        card.add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] cols = {"Camp Name", "Organizer", "Location", "Date", "Status"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        
        JScrollPane sp = new JScrollPane(table);
        UIUtils.styleTable(table, sp);
        
        card.add(sp, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            Connection con = DBConnection.getConnection();
            con.createStatement().executeUpdate("UPDATE camps SET status = 'Completed' WHERE camp_date < CURRENT_DATE");
            con.createStatement().executeUpdate("UPDATE camps SET status = 'Active' WHERE camp_date = CURRENT_DATE");
            con.createStatement().executeUpdate("UPDATE camps SET status = 'Upcoming' WHERE camp_date > CURRENT_DATE");
            
            String query = "SELECT * FROM camps ORDER BY camp_date ASC";
            ResultSet rs = con.createStatement().executeQuery(query);

            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("camp_name"),
                        rs.getString("organizer"),
                        rs.getString("location"),
                        rs.getDate("camp_date"),
                        rs.getString("status")
                });
            }
        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading camps: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

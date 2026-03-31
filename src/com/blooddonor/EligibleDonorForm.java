package com.blooddonor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

public class EligibleDonorForm extends JPanel {

    JTable table;
    DefaultTableModel model;

    public EligibleDonorForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Currently Eligible Donors");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        headerPanel.add(title, BorderLayout.WEST);
        
        JLabel subtitle = new JLabel("Donors whose 90-day cooldown has elapsed.");
        subtitle.setFont(UIUtils.FONT_REGULAR);
        subtitle.setForeground(UIUtils.TEXT_LIGHT);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        UIUtils.RoundedButton btnRefresh = new UIUtils.RoundedButton("Find Eligible", new Color(39, 174, 96), new Color(30, 132, 73));
        btnRefresh.setPreferredSize(new Dimension(150, 40));
        btnRefresh.addActionListener(e -> loadData());
        headerPanel.add(btnRefresh, BorderLayout.EAST);
        
        card.add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Name", "Blood Grp", "City", "Eligible Since"};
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
            String query = "SELECT id, name, blood_group, city, next_eligible FROM donors WHERE next_eligible <= CURDATE() AND status='Available' ORDER BY next_eligible ASC";
            ResultSet rs = con.createStatement().executeQuery(query);

            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("blood_group"),
                        rs.getString("city"),
                        rs.getDate("next_eligible")
                });
            }

        } catch(Exception ex) {
            ex.printStackTrace();
        }
    }
}

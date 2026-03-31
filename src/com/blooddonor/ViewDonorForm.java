package com.blooddonor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

public class ViewDonorForm extends JPanel {

    JTable table;
    DefaultTableModel model;

    public ViewDonorForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("All Registered Donors");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        headerPanel.add(title, BorderLayout.WEST);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        UIUtils.RoundedButton btnExport = new UIUtils.RoundedButton("Export CSV", new Color(39, 174, 96), new Color(30, 132, 73));
        btnExport.setPreferredSize(new Dimension(150, 40));
        btnExport.addActionListener(e -> exportCSV());
        btnPanel.add(btnExport);

        UIUtils.RoundedButton btnRefresh = new UIUtils.RoundedButton("Refresh Data", UIUtils.SECONDARY_COLOR, new Color(31, 97, 141));
        btnRefresh.setPreferredSize(new Dimension(150, 40));
        btnRefresh.addActionListener(e -> loadData());
        btnPanel.add(btnRefresh);

        headerPanel.add(btnPanel, BorderLayout.EAST);
        
        card.add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Name", "Age", "Gender", "Blood Group", "Contact", "City", "Status", "Next Eligible"};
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
            String query = "SELECT * FROM donors ORDER BY id DESC";
            ResultSet rs = con.createStatement().executeQuery(query);

            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("blood_group"),
                        rs.getString("contact"),
                        rs.getString("city"),
                        rs.getString("status"),
                        rs.getDate("next_eligible")
                });
            }

        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading donors: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCSV() {
        try {
            java.io.File file = new java.io.File("AllDonors.csv");
            java.io.FileWriter writer = new java.io.FileWriter(file);
            for(int i = 0; i < model.getColumnCount(); i++) {
                writer.append(model.getColumnName(i));
                if(i < model.getColumnCount() - 1) writer.append(",");
            }
            writer.append("\n");
            for(int i = 0; i < model.getRowCount(); i++) {
                for(int j = 0; j < model.getColumnCount(); j++) {
                    Object val = model.getValueAt(i, j);
                    writer.append(val != null ? val.toString().replace(",", " ") : "");
                    if(j < model.getColumnCount() - 1) writer.append(",");
                }
                writer.append("\n");
            }
            writer.flush();
            writer.close();
            JOptionPane.showMessageDialog(this, "Exported successfully to " + file.getAbsolutePath(), "Export Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
        }
    }
}
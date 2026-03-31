package com.blooddonor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

public class ViewRequestsForm extends JPanel {

    JTable table;
    DefaultTableModel model;

    public ViewRequestsForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Blood Requests Archive");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        headerPanel.add(title, BorderLayout.WEST);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        UIUtils.RoundedButton btnMatch = new UIUtils.RoundedButton("Find Match", new Color(155, 89, 182), new Color(142, 68, 173));
        btnMatch.setPreferredSize(new Dimension(150, 40));
        btnMatch.addActionListener(e -> findMatch());
        btnPanel.add(btnMatch);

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
        String[] cols = {"Req ID", "Patient Name", "Blood Grp", "City", "Urgency", "Date", "Status"};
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
            String query = "SELECT * FROM blood_requests ORDER BY id DESC";
            ResultSet rs = con.createStatement().executeQuery(query);

            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("patient_name"),
                        rs.getString("blood_group"),
                        rs.getString("city"),
                        rs.getString("urgency"),
                        rs.getDate("request_date"),
                        rs.getString("status")
                });
            }

        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void findMatch() {
        int row = table.getSelectedRow();
        if(row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a request from the table first!", "Select Row", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String reqBlood = model.getValueAt(row, 2).toString();
        String reqCity = model.getValueAt(row, 3).toString();

        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT name, contact, status FROM donors WHERE blood_group=? AND city=? AND next_eligible <= CURDATE() AND status='Available'";
            java.sql.PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, reqBlood);
            ps.setString(2, reqCity);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder("Eligible Donors in " + reqCity + " (" + reqBlood + "):\n\n");
            boolean found = false;
            while(rs.next()) {
                found = true;
                sb.append("• ").append(rs.getString("name"))
                  .append("  |  Contact: ").append(rs.getString("contact")).append("\n");
            }
            if(!found) {
                sb.append("No active matches found currently.");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Match Results", JOptionPane.INFORMATION_MESSAGE);
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error finding match: " + e.getMessage());
        }
    }

    private void exportCSV() {
        try {
            java.io.File file = new java.io.File("BloodRequests.csv");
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
